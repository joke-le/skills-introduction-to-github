import {
  createId,
  deleteReminder,
  formatDate,
  formatTime,
  getAllReminders,
  isToday,
  nextOccurrence,
  repeatLabel,
  saveReminder,
  sortByDatetime,
} from "./db.js";
import {
  permissionLabel,
  requestNotificationPermission,
  syncRemindersToServiceWorker,
} from "./notifications.js";

const state = {
  reminders: [],
  filter: "today",
  deferredInstall: null,
};

const els = {
  form: document.getElementById("reminder-form"),
  title: document.getElementById("title"),
  date: document.getElementById("date"),
  time: document.getElementById("time"),
  repeat: document.getElementById("repeat"),
  note: document.getElementById("note"),
  list: document.getElementById("reminder-list"),
  empty: document.getElementById("empty-state"),
  onlineChip: document.getElementById("online-chip"),
  notifyChip: document.getElementById("notify-chip"),
  installBanner: document.getElementById("install-banner"),
  installBtn: document.getElementById("install-btn"),
  enableNotifyBtn: document.getElementById("enable-notify-btn"),
  toast: document.getElementById("toast"),
};

function showToast(message) {
  els.toast.textContent = message;
  els.toast.classList.add("show");
  setTimeout(() => els.toast.classList.remove("show"), 2600);
}

function setDefaultDateTime() {
  const now = new Date();
  now.setMinutes(now.getMinutes() + 5);
  els.date.value = now.toISOString().slice(0, 10);
  els.time.value = now.toTimeString().slice(0, 5);
}

function updateStatusChips() {
  els.onlineChip.textContent = navigator.onLine ? "● 离线可用" : "● 当前无网络（仍可使用）";
  els.onlineChip.className = `chip ${navigator.onLine ? "online" : "offline"}`;
  els.notifyChip.textContent = permissionLabel(Notification.permission);
  els.notifyChip.className = `chip ${Notification.permission === "granted" ? "online" : Notification.permission === "denied" ? "warn" : "offline"}`;
}

function filteredReminders() {
  const enabled = state.reminders.filter((r) => r.enabled);
  if (state.filter === "today") {
    return sortByDatetime(enabled.filter((r) => isToday(nextOccurrence(r)?.toISOString() || r.datetime)));
  }
  if (state.filter === "upcoming") {
    const now = Date.now();
    return sortByDatetime(
      enabled.filter((r) => {
        const next = nextOccurrence(r);
        return next && next.getTime() >= now;
      })
    );
  }
  return sortByDatetime(enabled);
}

function renderList() {
  const items = filteredReminders();
  els.list.innerHTML = "";

  if (!items.length) {
    els.empty.style.display = "block";
    return;
  }

  els.empty.style.display = "none";

  for (const item of items) {
    const next = nextOccurrence(item);
    const when = next ? next.toISOString() : item.datetime;
    const li = document.createElement("article");
    li.className = `reminder-item${item.enabled ? "" : " disabled"}`;
    li.innerHTML = `
      <div class="reminder-time">${formatTime(when)}</div>
      <div class="reminder-body">
        <div class="reminder-title">${escapeHtml(item.title)}</div>
        <div class="reminder-meta">${formatDate(when)} · ${repeatLabel(item.repeat)}${item.note ? " · " + escapeHtml(item.note) : ""}</div>
      </div>
      <div class="reminder-actions">
        <button class="btn btn-secondary btn-sm" data-action="toggle" data-id="${item.id}">${item.enabled ? "暂停" : "启用"}</button>
        <button class="btn btn-danger btn-sm" data-action="delete" data-id="${item.id}">删除</button>
      </div>
    `;
    els.list.appendChild(li);
  }
}

function escapeHtml(text) {
  return text
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

async function refreshReminders() {
  state.reminders = await getAllReminders();
  renderList();
  await syncRemindersToServiceWorker(state.reminders.filter((r) => r.enabled));
}

async function onSubmit(event) {
  event.preventDefault();

  const title = els.title.value.trim();
  if (!title) {
    showToast("请填写提醒内容");
    return;
  }

  const datetime = new Date(`${els.date.value}T${els.time.value}:00`);
  if (Number.isNaN(datetime.getTime())) {
    showToast("时间格式不正确");
    return;
  }

  const reminder = {
    id: createId(),
    title,
    datetime: datetime.toISOString(),
    repeat: els.repeat.value,
    note: els.note.value.trim(),
    enabled: true,
    createdAt: new Date().toISOString(),
  };

  await saveReminder(reminder);
  els.title.value = "";
  els.note.value = "";
  setDefaultDateTime();
  showToast("提醒已保存");
  await refreshReminders();

  if (Notification.permission !== "granted") {
    showToast("建议开启通知，到点才会响铃提醒");
  }
}

async function onListClick(event) {
  const btn = event.target.closest("button[data-action]");
  if (!btn) return;

  const id = btn.dataset.id;
  const action = btn.dataset.action;
  const reminder = state.reminders.find((r) => r.id === id);
  if (!reminder) return;

  if (action === "delete") {
    await deleteReminder(id);
    showToast("已删除");
  }

  if (action === "toggle") {
    reminder.enabled = !reminder.enabled;
    await saveReminder(reminder);
    showToast(reminder.enabled ? "已启用" : "已暂停");
  }

  await refreshReminders();
}

function bindTabs() {
  document.querySelectorAll(".tab").forEach((tab) => {
    tab.addEventListener("click", () => {
      document.querySelectorAll(".tab").forEach((t) => t.classList.remove("active"));
      tab.classList.add("active");
      state.filter = tab.dataset.filter;
      renderList();
    });
  });
}

function bindInstallPrompt() {
  window.addEventListener("beforeinstallprompt", (event) => {
    event.preventDefault();
    state.deferredInstall = event;
    els.installBanner.classList.add("show");
  });

  els.installBtn?.addEventListener("click", async () => {
    if (!state.deferredInstall) {
      showToast("请用 Chrome 菜单 → 添加到主屏幕");
      return;
    }
    state.deferredInstall.prompt();
    await state.deferredInstall.userChoice;
    state.deferredInstall = null;
    els.installBanner.classList.remove("show");
  });
}

async function registerServiceWorker() {
  if (!("serviceWorker" in navigator)) return;
  try {
    await navigator.serviceWorker.register("./sw.js");
    await navigator.serviceWorker.ready;
  } catch (error) {
    console.error("Service Worker 注册失败", error);
  }
}

async function init() {
  setDefaultDateTime();
  bindTabs();
  bindInstallPrompt();
  updateStatusChips();

  window.addEventListener("online", updateStatusChips);
  window.addEventListener("offline", updateStatusChips);

  els.form.addEventListener("submit", onSubmit);
  els.list.addEventListener("click", onListClick);

  els.enableNotifyBtn.addEventListener("click", async () => {
    const result = await requestNotificationPermission();
    updateStatusChips();
    showToast(result === "granted" ? "通知已开启" : "请在系统设置中允许通知");
    await refreshReminders();
  });

  await registerServiceWorker();
  await refreshReminders();
}

init();
