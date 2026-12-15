package rs.vladan.moja2027;

import android.content.Context;

class Store {
  static String get(Context c, String k) { return c.getSharedPreferences("moja2027", 0).getString(k, null); }
  static void put(Context c, String k, String v) { c.getSharedPreferences("moja2027", 0).edit().putString(k, v).apply(); }
}
