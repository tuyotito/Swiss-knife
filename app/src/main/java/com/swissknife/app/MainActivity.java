package com.swissknife.app;
import android.app.Activity;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.webkit.*;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.*;

public class MainActivity extends Activity {
  WebView wv; ValueCallback<Uri[]> cb; Uri pending;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().setStatusBarColor(0xFF16181C);
    wv = new WebView(this); setContentView(wv);
    WebSettings s = wv.getSettings();
    s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(true);
    wv.addJavascriptInterface(new Object() {
      @JavascriptInterface public String intentFile() { return read(pending); }
      @JavascriptInterface public void save(String name, String data) { saveFile(name, data); }
    }, "Android");
    wv.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> c, FileChooserParams p) {
        if (cb != null) cb.onReceiveValue(null);
        cb = c;
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("*/*");
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(i, 1);
        return true;
      }
    });
    take(getIntent());
    wv.loadUrl("file:///android_asset/index.html");
  }

  void take(Intent i) {
    if (i == null) return;
    if (Intent.ACTION_VIEW.equals(i.getAction()) || Intent.ACTION_EDIT.equals(i.getAction())) pending = i.getData();
    else if (Intent.ACTION_SEND.equals(i.getAction())) pending = i.getParcelableExtra(Intent.EXTRA_STREAM);
  }

  @Override protected void onNewIntent(Intent i) {
    super.onNewIntent(i); take(i); wv.evaluateJavascript("openIntent()", null);
  }

  String read(Uri u) {
    if (u == null) return null;
    try {
      String n = u.getLastPathSegment();
      Cursor c = getContentResolver().query(u, null, null, null, null);
      if (c != null) { if (c.moveToFirst()) { int k = c.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (k >= 0) n = c.getString(k); } c.close(); }
      InputStream in = getContentResolver().openInputStream(u);
      ByteArrayOutputStream bo = new ByteArrayOutputStream();
      byte[] buf = new byte[65536]; int r;
      while ((r = in.read(buf)) > 0) bo.write(buf, 0, r);
      in.close();
      JSONObject j = new JSONObject();
      j.put("name", n); j.put("data", Base64.encodeToString(bo.toByteArray(), Base64.NO_WRAP));
      pending = null;
      return j.toString();
    } catch (Exception e) { return null; }
  }

  void saveFile(String name, String data) {
    try {
      ContentValues v = new ContentValues();
      v.put(MediaStore.Downloads.DISPLAY_NAME, name);
      Uri u = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
      OutputStream o = getContentResolver().openOutputStream(u);
      o.write(Base64.decode(data, Base64.DEFAULT)); o.close();
      toast("Enregistré dans Téléchargements : " + name);
    } catch (Exception e) { toast("Erreur : " + e.getMessage()); }
  }

  void toast(String m) { runOnUiThread(() -> Toast.makeText(this, m, Toast.LENGTH_LONG).show()); }

  @Override protected void onActivityResult(int rq, int rs, Intent d) {
    Uri[] r = null;
    if (rs == RESULT_OK && d != null) {
      if (d.getClipData() != null) { int n = d.getClipData().getItemCount(); r = new Uri[n]; for (int i = 0; i < n; i++) r[i] = d.getClipData().getItemAt(i).getUri(); }
      else if (d.getData() != null) r = new Uri[]{ d.getData() };
    }
    if (cb != null) { cb.onReceiveValue(r); cb = null; }
  }
}
