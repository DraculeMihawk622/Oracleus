package io.oracleus.client;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebChromeClient;
import android.webkit.CookieManager;
import android.view.View;
import android.view.WindowManager;
import android.net.Uri;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {

    private static final String TAG = "OracleusSwap";
    private static final String BASE = "swap/weapons/awp/";
    private static final String FALLBACK = BASE + "awp.webp";

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        applyFullscreen();

        webView = new WebView(this);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setSupportZoom(false);

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(
                    WebView view, WebResourceRequest request) {
                WebResourceResponse r = interceptResource(request.getUrl());
                return r != null ? r : super.shouldInterceptRequest(view, request);
            }
        });
        webView.setWebChromeClient(new WebChromeClient());

        setContentView(webView);
        webView.loadUrl("https://deadshot.io");
    }

    private WebResourceResponse interceptResource(Uri uri) {
        String path = uri.getPath();
        if (path == null || !path.contains("/weapons/awp/") || !path.endsWith(".webp")) {
            return null;
        }

        String fileName = path.substring(path.lastIndexOf('/') + 1);
        Log.i(TAG, "AWP REQUEST: " + uri);

        // Only swap the files we know about: newawpcomp, newawpcompsmall, newawpcompmobile
        if (!fileName.startsWith("newawpcomp")) {
            return null;
        }

        InputStream input = null;
        try {
            // Try a per-file asset first (e.g. newawpcompmobile.webp)
            input = getAssets().open(BASE + fileName);
            Log.i(TAG, "USING: " + BASE + fileName);
        } catch (Exception e) {
            try {
                input = getAssets().open(FALLBACK);
                Log.i(TAG, "USING FALLBACK: " + FALLBACK);
            } catch (Exception e2) {
                Log.e(TAG, "ASSET ERROR", e2);
                return null;
            }
        }

        Map<String, String> headers = new HashMap<>();
        headers.put("Access-Control-Allow-Origin", "*");
        headers.put("Cache-Control", "no-cache");

        return new WebResourceResponse("image/webp", null, 200, "OK", headers, input);
    }

    private void applyFullscreen() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) applyFullscreen();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
