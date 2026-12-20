package com.bookbloom.widget;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.JavascriptInterface;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Bitmap.CompressFormat;

public class MainActivity extends Activity {
    private WebView webView;
    private final ExecutorService coverExecutor = Executors.newSingleThreadExecutor();
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        webView = new WebView(this);
        setContentView(webView);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        webView.addJavascriptInterface(new WidgetBridge(), "BookBloomWidget");
        webView.setWebChromeClient(new WebChromeClient());
        webView.loadUrl("https://book-bloom-cyan.vercel.app");
    }
    public class WidgetBridge {
        @JavascriptInterface public void updateReading(String title, int progress, String pageInfo) {
            getSharedPreferences(BookBloomWidgetProvider.PREFS, MODE_PRIVATE).edit()
                .putString("title", title == null ? "Aucune lecture en cours" : title)
                .putInt("progress", Math.max(0, Math.min(100, progress)))
                .putString("pageInfo", pageInfo == null ? "" : pageInfo)
                .apply();
            runOnUiThread(() -> BookBloomWidgetProvider.refresh(MainActivity.this));
        }
        @JavascriptInterface public void updateRecentBooks(String first, String second, String third,
                                                            String cover1, String cover2, String cover3) {
            getSharedPreferences(BookBloomWidgetProvider.PREFS, MODE_PRIVATE).edit()
                .putString("recent1", safe(first)).putString("recent2", safe(second))
                .putString("recent3", safe(third)).apply();
            final String[] urls = {safe(cover1), safe(cover2), safe(cover3)};
            final String[] keys = {"recentCover1", "recentCover2", "recentCover3"};
            coverExecutor.execute(() -> {
                for (int i = 0; i < urls.length; i++) downloadCover(urls[i], keys[i]);
                runOnUiThread(() -> BookBloomRecentWidgetProvider.refresh(MainActivity.this));
            });
            runOnUiThread(() -> BookBloomRecentWidgetProvider.refresh(MainActivity.this));
        }
        private String safe(String value) { return value == null ? "" : value; }
        private void downloadCover(String address, String key) {
            if (!address.startsWith("https://") && !address.startsWith("http://")) return;
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(address).openConnection();
                connection.setConnectTimeout(7000);
                connection.setReadTimeout(7000);
                connection.setInstanceFollowRedirects(true);
                connection.setRequestProperty("User-Agent", "BookBloomAndroid/1.0");
                if (connection.getResponseCode() != 200) return;
                try (InputStream input = connection.getInputStream()) {
                    Bitmap bitmap = BitmapFactory.decodeStream(input);
                    if (bitmap == null) return;
                    File target = new File(getFilesDir(), key + ".jpg");
                    try (FileOutputStream output = new FileOutputStream(target)) {
                        bitmap.compress(CompressFormat.JPEG, 88, output);
                    }
                    getSharedPreferences(BookBloomWidgetProvider.PREFS, MODE_PRIVATE).edit()
                        .putString(key, target.getAbsolutePath()).apply();
                    bitmap.recycle();
                }
            } catch (Exception error) {
                android.util.Log.w("BookBloomWidget", "Téléchargement de couverture impossible", error);
            } finally {
                if (connection != null) connection.disconnect();
            }
        }
    }
    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}