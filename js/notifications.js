export async function requestNotificationPermission() {
  if (!("Notification" in window)) {
    return "unsupported";
  }
  if (Notification.permission === "granted") {
    return "granted";
  }
  if (Notification.permission === "denied") {
    return "denied";
  }
  return Notification.requestPermission();
}

export async function syncRemindersToServiceWorker(reminders) {
  if (!navigator.serviceWorker?.controller) {
    return false;
  }

  navigator.serviceWorker.controller.postMessage({
    type: "SYNC_REMINDERS",
    reminders,
  });
  return true;
}

export function permissionLabel(state) {
  if (state === "granted") return "通知已开启";
  if (state === "denied") return "通知被拒绝，请在系统设置中开启";
  if (state === "unsupported") return "当前浏览器不支持通知";
  return "通知未授权，点击开启";
}
