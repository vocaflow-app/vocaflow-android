package com.vocaflow.widget;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final String BASE_URL = "https://vocaflow-app.github.io/vocaflow/";
    private static final String ALLOWED_HOST = "vocaflow-app.github.io";

    private WebView webView;
    private TextToSpeech tts;
    private boolean ttsReady = false;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.setStatusBarColor(Color.parseColor("#0F0B1F"));
        window.setNavigationBarColor(Color.parseColor("#0F0B1F"));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View decor = window.getDecorView();
            decor.setSystemUiVisibility(decor.getSystemUiVisibility() & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int res = tts.setLanguage(Locale.US);
                tts.setSpeechRate(0.88f);
                ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#0F0B1F"));
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);

        webView.addJavascriptInterface(new TtsBridge(), "VocaFlowAndroid");
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri != null && ALLOWED_HOST.equalsIgnoreCase(uri.getHost())) {
                    return false;
                }
                if (uri != null) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    } catch (Exception ignored) {}
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                String polyfill =
                    "(function(){" +
                    "if(!('speechSynthesis' in window) && window.VocaFlowAndroid){" +
                    "window.SpeechSynthesisUtterance=function(t){this.text=t||'';this.lang='en-US';this.rate=0.88;};" +
                    "window.speechSynthesis={speaking:false,pending:false," +
                    "speak:function(u){if(u&&u.text)window.VocaFlowAndroid.speak(String(u.text));}," +
                    "cancel:function(){window.VocaFlowAndroid.stop();}};" +
                    "}" +
                    "})();";
                view.evaluateJavascript(polyfill, null);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request != null && request.isForMainFrame()) {
                    String offlineHtml =
                        "<!doctype html><html lang='tr'><head><meta charset='utf-8'/>" +
                        "<meta name='viewport' content='width=device-width,initial-scale=1'/>" +
                        "<style>body{margin:0;background:#0F0B1F;color:#F3EFFF;font-family:sans-serif;" +
                        "display:flex;align-items:center;justify-content:center;min-height:100vh;text-align:center;padding:24px;}" +
                        ".card{background:#1B1435;border:1px solid #35295E;border-radius:18px;padding:24px;max-width:340px;}" +
                        "button{margin-top:16px;background:#7C5CFF;color:#fff;border:0;border-radius:12px;" +
                        "padding:12px 20px;font-size:15px;font-weight:bold;}</style></head>" +
                        "<body><div class='card'><h2>Bağlantı Kurulamadı</h2>" +
                        "<p>İnternet bağlantını kontrol edip tekrar dene.</p>" +
                        "<button onclick=\"location.href='" + BASE_URL + "'\">Tekrar Dene</button>" +
                        "</div></body></html>";
                    view.loadDataWithBaseURL(BASE_URL, offlineHtml, "text/html", "UTF-8", null);
                }
            }
        });

        setContentView(webView);
        loadFromIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        loadFromIntent(intent);
    }

    private void loadFromIntent(Intent intent) {
        String targetUrl = BASE_URL;
        if (intent != null) {
            Uri data = intent.getData();
            String word = intent.getStringExtra("word");
            if (data != null && ALLOWED_HOST.equalsIgnoreCase(data.getHost())) {
                targetUrl = data.toString();
            } else if (word != null && !word.trim().isEmpty()) {
                targetUrl = BASE_URL + "?word=" + Uri.encode(word.trim());
            }
        }
        webView.loadUrl(targetUrl);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }

    private class TtsBridge {
        @JavascriptInterface
        public void speak(String text) {
            if (tts != null && ttsReady && text != null && !text.trim().isEmpty()) {
                tts.speak(text.trim(), TextToSpeech.QUEUE_FLUSH, null, "vf-webview-tts");
            }
        }

        @JavascriptInterface
        public void stop() {
            if (tts != null) {
                tts.stop();
            }
        }
    }
}
