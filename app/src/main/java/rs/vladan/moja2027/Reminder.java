package rs.vladan.moja2027;

import android.app.*;
import android.content.*;
import android.os.Build;
import org.json.*;

public class Reminder extends BroadcastReceiver {
  static final String CH = "podsetnici";

  static PendingIntent pi(Context c, int code, String title, String text) {
    Intent i = new Intent(c, Reminder.class).putExtra("t", title).putExtra("x", text);
    return PendingIntent.getBroadcast(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
  }

  static void scheduleAll(Context c) {
    AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
    String old = Store.get(c, "codes");
    if (old != null) for (String s : old.split(",")) if (!s.isEmpty()) am.cancel(pi(c, Integer.parseInt(s), "", ""));
    StringBuilder codes = new StringBuilder();
    try {
      String raw = Store.get(c, "rems");
      JSONArray a = new JSONArray(raw == null ? "[]" : raw);
      long now = System.currentTimeMillis();
      for (int k = 0; k < a.length(); k++) {
        JSONObject r = a.getJSONObject(k);
        long at = r.getLong("at");
        if (at <= now) continue;
        int code = r.getString("id").hashCode();
        PendingIntent p = pi(c, code, r.getString("title"), r.optString("text"));
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
        else am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
        codes.append(code).append(',');
      }
    } catch (Exception e) { }
    Store.put(c, "codes", codes.toString());
  }

  @Override public void onReceive(Context c, Intent i) {
    NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
    Notification.Builder b;
    if (Build.VERSION.SDK_INT >= 26) {
      nm.createNotificationChannel(new NotificationChannel(CH, "Podsetnici", NotificationManager.IMPORTANCE_HIGH));
      b = new Notification.Builder(c, CH);
    } else b = new Notification.Builder(c);
    PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
    b.setSmallIcon(android.R.drawable.ic_popup_reminder).setContentTitle(i.getStringExtra("t"))
     .setContentText(i.getStringExtra("x")).setAutoCancel(true).setContentIntent(open);
    nm.notify((int) System.currentTimeMillis(), b.build());
  }
}
