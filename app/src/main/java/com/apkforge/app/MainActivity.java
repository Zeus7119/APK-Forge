package com.apkforge.app;
import android.app.*;import android.content.*;import android.net.Uri;import android.os.*;import android.provider.MediaStore;import android.util.Base64;import android.view.*;import android.webkit.*;import android.widget.Toast;
import androidx.webkit.WebViewAssetLoader;
import java.io.OutputStream;
public class MainActivity extends Activity {
  WebView wv;
  public class Bridge {
    @JavascriptInterface
    public void saveFile(String name, String b64) {
      try {
        byte[] data = Base64.decode(b64, Base64.DEFAULT);
        ContentValues v = new ContentValues();
        v.put(MediaStore.Downloads.DISPLAY_NAME, name);
        v.put(MediaStore.Downloads.MIME_TYPE, "application/zip");
        v.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
        Uri u = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
        OutputStream o = getContentResolver().openOutputStream(u);
        o.write(data); o.close();
        toast("تم الحفظ في مجلد التنزيلات: " + name);
      } catch (Exception e) { toast("فشل الحفظ: " + e.getMessage()); }
    }
  }
  void toast(final String m) { runOnUiThread(new Runnable() { public void run() { Toast.makeText(MainActivity.this, m, Toast.LENGTH_LONG).show(); } }); }
  protected void onCreate(Bundle b) {
    super.onCreate(b);
    wv = new WebView(this); setContentView(wv);
    WebSettings s = wv.getSettings();
    s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
    final WebViewAssetLoader loader = new WebViewAssetLoader.Builder().addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this)).build();
    wv.setWebViewClient(new WebViewClient() {
      public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) { return loader.shouldInterceptRequest(r.getUrl()); }
    });
    wv.setWebChromeClient(new WebChromeClient());
    wv.addJavascriptInterface(new Bridge(), "AndroidBridge");
    wv.loadUrl("https://appassets.androidplatform.net/assets/www/index.html");
  }
  public void onBackPressed() { if (wv.canGoBack()) wv.goBack(); else super.onBackPressed(); }
}
