package com.hegocoreplay.care;

import android.app.*;
import android.content.*;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.webkit.*;
import android.widget.FrameLayout;
import java.io.*;
import java.net.*;
import org.json.JSONObject;

public class MainActivity extends Activity {
    static final String HOME = "https://appassets.androidplatform.net/";
    WebView web; View full; WebChromeClient.CustomViewCallback done;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        setContentView(web);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (r.getUrl().toString().equals(HOME + "pilih")) {
                    Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("video/*");
                    try { startActivityForResult(i, 7); } catch (Exception ignored) { }
                    return true;
                }
                if (!r.isForMainFrame() || r.getUrl().toString().startsWith(HOME)) return false;
                startActivity(new Intent(MainActivity.this, BrowserActivity.class).setData(r.getUrl()));
                return true;
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                String u = r.getUrl().toString();
                if (!u.startsWith(HOME)) return null;
                String p = u.substring(HOME.length());
                if (p.isEmpty()) p = "index.html";
                String type = p.endsWith(".jpg") ? "image/jpeg" : p.endsWith(".png") ? "image/png" : p.endsWith(".json") ? "application/json" : "text/html";
                try { return new WebResourceResponse(type, "UTF-8", getAssets().open(p)); }
                catch (IOException e) { return null; }
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onShowCustomView(View v, CustomViewCallback c) {
                full = v; done = c;
                ((FrameLayout) getWindow().getDecorView()).addView(v);
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
                getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            }
            @Override public void onHideCustomView() { leaveFull(); }
        });
        web.addJavascriptInterface(new Object() {
            @JavascriptInterface public int versi() { return BuildConfig.VERSION_CODE; }
            @JavascriptInterface public void cekUpdate() { runOnUiThread(() -> { manual = true; checkUpdate(); }); }
        }, "App");
        web.loadUrl(HOME);
        checkUpdate();
    }

    @Override protected void onActivityResult(int kode, int hasil, Intent data) {
        if (kode == 7 && hasil == RESULT_OK && data != null)
            startActivity(new Intent(this, PlayerActivity.class).setData(data.getData()));
    }

    void leaveFull() {
        if (full == null) return;
        ((FrameLayout) getWindow().getDecorView()).removeView(full);
        full = null;
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        getWindow().getDecorView().setSystemUiVisibility(0);
        done.onCustomViewHidden();
    }

    @Override public void onBackPressed() {
        if (full != null) { leaveFull(); return; }
        web.evaluateJavascript("window.tutupTonton ? tutupTonton() : false", r -> { if (!"true".equals(r)) finish(); });
    }

    boolean manual;

    void checkUpdate() {
        final String base = "https://github.com/" + BuildConfig.REPO + "/releases/latest/download/";
        new Thread(() -> {
            try (InputStream in = new URL(base + "version.json").openStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[1024]; int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                if (new JSONObject(out.toString()).getInt("versionCode") <= BuildConfig.VERSION_CODE) {
                    if (manual) runOnUiThread(() -> android.widget.Toast.makeText(this, "Sudah versi terbaru", android.widget.Toast.LENGTH_SHORT).show());
                    return;
                }
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    new AlertDialog.Builder(this).setTitle("Update tersedia").setMessage("Versi baru NontonYuk sudah ada.")
                        .setPositiveButton("Unduh", (d, w) -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(base + "nontonyuk.apk"))))
                        .setNegativeButton("Nanti", null).show();
                });
            } catch (Exception ignored) { }
        }).start();
    }
}
