package com.hegocoreplay.care;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.*;
import android.view.View;
import android.webkit.*;
import android.widget.*;

public class BrowserActivity extends Activity {
    WebView web;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        LinearLayout bar = new LinearLayout(this);
        web = new WebView(this);
        tombol(bar, "Tutup", v -> finish());
        tombol(bar, "Kembali", v -> { if (web.canGoBack()) web.goBack(); });
        tombol(bar, "Chrome", v -> {
            String u = web.getUrl() != null ? web.getUrl() : getIntent().getDataString();
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u))); } catch (Exception ignored) { }
        });
        root.addView(bar);
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            // Hanya izinkan halaman web, tolak tautan iklan ke aplikasi lain
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String s = r.getUrl().getScheme();
                return !("http".equals(s) || "https".equals(s));
            }
        });
        web.setDownloadListener((url, agent, disposition, mime, size) -> unduh(url, agent, disposition, mime));
        if (Build.VERSION.SDK_INT < 29 && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
        web.loadUrl(getIntent().getDataString());
    }

    void tombol(LinearLayout bar, String teks, View.OnClickListener aksi) {
        Button t = new Button(this);
        t.setText(teks);
        t.setOnClickListener(aksi);
        bar.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
    }

    void unduh(String url, String agent, String disposition, String mime) {
        try {
            String nama = URLUtil.guessFileName(url, disposition, mime);
            DownloadManager.Request r = new DownloadManager.Request(Uri.parse(url));
            String cookie = CookieManager.getInstance().getCookie(url);
            if (cookie != null) r.addRequestHeader("Cookie", cookie);
            r.addRequestHeader("User-Agent", agent);
            r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, nama);
            ((DownloadManager) getSystemService(DOWNLOAD_SERVICE)).enqueue(r);
            Toast.makeText(this, "Mengunduh " + nama, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Gagal mengunduh. Coba tombol Chrome.", Toast.LENGTH_LONG).show();
        }
    }

    @Override public void onBackPressed() { if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }

    @Override protected void onDestroy() { web.destroy(); super.onDestroy(); }
}
