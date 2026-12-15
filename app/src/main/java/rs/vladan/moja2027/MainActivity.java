package rs.vladan.moja2027;

import android.app.Activity;
import android.content.*;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.webkit.*;
import android.widget.Toast;
import org.json.JSONObject;
import java.util.ArrayList;

public class MainActivity extends Activity {
  WebView web;
  static final int VOICE = 7;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    web = new WebView(this);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    web.addJavascriptInterface(new Bridge(), "Android");
    web.setWebViewClient(new WebViewClient());
    setContentView(web);
    web.loadUrl("file:///android_asset/index.html");
  }

  class Bridge {
    @JavascriptInterface public String load() { return Store.get(MainActivity.this, "state"); }
    @JavascriptInterface public void save(String j) { Store.put(MainActivity.this, "state", j); }
    @JavascriptInterface public void schedule(String j) { Store.put(MainActivity.this, "rems", j); Reminder.scheduleAll(MainActivity.this); }
    @JavascriptInterface public boolean copy(String t) {
      ClipboardManager c = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
      c.setPrimaryClip(ClipData.newPlainText("Moja 2027", t)); return true;
    }
    @JavascriptInterface public void listen() {
      runOnUiThread(() -> {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "sr-RS");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Reci, npr. gorivo 2000");
        try { startActivityForResult(i, VOICE); }
        catch (Exception e) { Toast.makeText(MainActivity.this, "Glasovni unos nije dostupan na ovom telefonu", Toast.LENGTH_LONG).show(); }
      });
    }
  }

  @Override protected void onActivityResult(int req, int res, Intent data) {
    super.onActivityResult(req, res, data);
    if (req == VOICE && res == RESULT_OK && data != null) {
      ArrayList<String> r = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
      if (r != null && !r.isEmpty()) web.evaluateJavascript("window.onVoice(" + JSONObject.quote(r.get(0)) + ")", null);
    }
  }

  @Override public void onBackPressed() {
    web.evaluateJavascript("window.onBack&&window.onBack()", v -> { if (!"true".equals(v)) finish(); });
  }
}
