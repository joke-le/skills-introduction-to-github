const CACHE = "my-reminder-v1";
const ASSETS = ["./", "./index.html", "./css/style.css", "./js/app.js", "./js/db.js", "./js/notifications.js", "./manifest.webmanifest", "./icons/icon-192.png", "./icons/icon-512.png"];

self.addEventListener("install", (event) => {
  event.waitUntil(caches.open(CACHE).then((cache) => cache.addAll(ASSETS)));
  self.skipWaiting();
});

self.addEventListener("activate", (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((key) => key !== CACHE).map((key) => caches.delete(key)))
    )
  );
  self.clients.claim();
});

self.addEventListener("fetch", (event) => {
  event.respondWith(
    caches.match(event.request).then((cached) => {
      const network = fetch(event.request).catch(() => cached);
      return cached || network;
    })
  );
});

let scheduledTimers = new Map();

function clearAllTimers() {
  for (const timer of scheduledTimers.values()) {
    clearTimeout(timer);
  }
  scheduledTimers.clear();
}

function scheduleReminder(reminder) {
  const when = getNextTriggerTime(reminder);
  if (!when) return;

  const delay = when - Date.now();
  if (delay <= 0 || delay > 7 * 24 * 60 * 60 * 1000) return;

  if (scheduledTimers.has(reminder.id)) {
    clearTimeout(scheduledTimers.get(reminder.id));
  }

  const timer = setTimeout(async () => {
    await showReminderNotification(reminder);
    if (reminder.repeat !== "none") {
      scheduleReminder(reminder);
    } else {
      scheduledTimers.delete(reminder.id);
    }
  }, delay);

  scheduledTimers.set(reminder.id, timer);
}

function getNextTriggerTime(reminder) {
  const base = new Date(reminder.datetime);
  const now = new Date();

  if (reminder.repeat === "none") {
    return base.getTime() >= now.getTime() ? base.getTime() : null;
  }

  const candidate = new Date(base);
  candidate.setFullYear(now.getFullYear(), now.getMonth(), now.getDate());

  if (candidate.getTime() < now.getTime()) {
    candidate.setDate(candidate.getDate() + 1);
  }

  if (reminder.repeat === "weekly") {
    while (candidate.getDay() !== base.getDay() || candidate.getTime() < now.getTime()) {
      candidate.setDate(candidate.getDate() + 1);
    }
  }

  return candidate.getTime();
}

async function showReminderNotification(reminder) {
  const title = "⏰ 到点啦";
  const body = reminder.note ? `${reminder.title}（${reminder.note}）` : reminder.title;

  await self.registration.showNotification(title, {
    body,
    icon: "./icons/icon-192.png",
    badge: "./icons/icon-192.png",
    tag: reminder.id,
    renotify: true,
    vibrate: [180, 80, 180],
    data: { id: reminder.id },
  });
}

function rescheduleAll(reminders) {
  clearAllTimers();
  for (const reminder of reminders) {
    if (reminder.enabled !== false) {
      scheduleReminder(reminder);
    }
  }
}

self.addEventListener("message", (event) => {
  if (event.data?.type === "SYNC_REMINDERS") {
    rescheduleAll(event.data.reminders || []);
  }
});

self.addEventListener("notificationclick", (event) => {
  event.notification.close();
  event.waitUntil(
    self.clients.matchAll({ type: "window", includeUncontrolled: true }).then((clients) => {
      if (clients.length) {
        return clients[0].focus();
      }
      return self.clients.openWindow("./");
    })
  );
});
