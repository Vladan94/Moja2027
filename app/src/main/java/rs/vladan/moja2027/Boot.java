package rs.vladan.moja2027;

import android.content.*;

public class Boot extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i) { Reminder.scheduleAll(c); }
}
