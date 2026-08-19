const DB_NAME = "my-reminder-db";
const DB_VERSION = 1;
const STORE = "reminders";

function openDb() {
  return new Promise((resolve, reject) => {
    const request = indexedDB.open(DB_NAME, DB_VERSION);

    request.onupgradeneeded = () => {
      const db = request.result;
      if (!db.objectStoreNames.contains(STORE)) {
        const store = db.createObjectStore(STORE, { keyPath: "id" });
        store.createIndex("datetime", "datetime");
        store.createIndex("enabled", "enabled");
      }
    };

    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error);
  });
}

function withStore(mode, fn) {
  return openDb().then(
    (db) =>
      new Promise((resolve, reject) => {
        const tx = db.transaction(STORE, mode);
        const store = tx.objectStore(STORE);
        const result = fn(store, tx);
        tx.oncomplete = () => resolve(result);
        tx.onerror = () => reject(tx.error);
      })
  );
}

export function getAllReminders() {
  return withStore("readonly", (store) => {
    return new Promise((resolve, reject) => {
      const req = store.getAll();
      req.onsuccess = () => resolve(req.result || []);
      req.onerror = () => reject(req.error);
    });
  });
}

export function saveReminder(reminder) {
  return withStore("readwrite", (store) => {
    store.put(reminder);
  });
}

export function deleteReminder(id) {
  return withStore("readwrite", (store) => {
    store.delete(id);
  });
}

export function createId() {
  return `r_${Date.now()}_${Math.random().toString(36).slice(2, 8)}`;
}

export function sortByDatetime(list) {
  return [...list].sort((a, b) => a.datetime.localeCompare(b.datetime));
}

export function formatTime(iso) {
  const d = new Date(iso);
  return d.toLocaleTimeString("zh-CN", { hour: "2-digit", minute: "2-digit" });
}

export function formatDate(iso) {
  const d = new Date(iso);
  return d.toLocaleDateString("zh-CN", {
    month: "short",
    day: "numeric",
    weekday: "short",
  });
}

export function isToday(iso) {
  const d = new Date(iso);
  const now = new Date();
  return (
    d.getFullYear() === now.getFullYear() &&
    d.getMonth() === now.getMonth() &&
    d.getDate() === now.getDate()
  );
}

export function repeatLabel(repeat) {
  if (repeat === "daily") return "每天";
  if (repeat === "weekly") return "每周";
  return "一次";
}

export function nextOccurrence(reminder) {
  const target = new Date(reminder.datetime);
  const now = new Date();

  if (reminder.repeat === "none") {
    return target.getTime() >= now.getTime() ? target : null;
  }

  const candidate = new Date(target);
  candidate.setFullYear(now.getFullYear(), now.getMonth(), now.getDate());

  if (candidate.getTime() < now.getTime()) {
    candidate.setDate(candidate.getDate() + 1);
  }

  if (reminder.repeat === "weekly") {
    while (candidate.getDay() !== target.getDay() || candidate.getTime() < now.getTime()) {
      candidate.setDate(candidate.getDate() + 1);
    }
  }

  return candidate;
}
