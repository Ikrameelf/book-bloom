package com.bookbloom.widget;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.JavascriptInterface;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView webView;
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
        @JavascriptInterface public void updateRecentBooks(String first, String second, String third) {
            getSharedPreferences(BookBloomWidgetProvider.PREFS, MODE_PRIVATE).edit()
                .putString("recent1", first == null ? "" : first)
                .putString("recent2", second == null ? "" : second)
                .putString("recent3", third == null ? "" : third)
                .apply();
            runOnUiThread(() -> BookBloomRecentWidgetProvider.refresh(MainActivity.this));
        }
    }
    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
