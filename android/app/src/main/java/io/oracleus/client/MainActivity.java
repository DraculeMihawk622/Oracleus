
package io.oracleus.client;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.CookieManager;
import android.widget.Toast;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;

import java.io.InputStream;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // FULLSCREEN MODE
        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        getWindow().addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );

        applyFullscreen();

        WebView webView = new WebView(this);

        // WEBVIEW CONFIGURATION
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setDatabaseEnabled(true);

        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        // DEVELOPER'S ORIGINAL INTERCEPTOR
        webView.setWebViewClient(new WebViewClient() {

            @Override
            public WebResourceResponse shouldInterceptRequest(
                    WebView view,
                    WebResourceRequest request) {

                String url = request.getUrl().toString();

                if (url.contains("/awp") && url.endsWith(".webp")) {
                    try {
                        InputStream stream = getAssets().open(
                            "swap/weapons/awp/awp.webp"
                        );

                        Log.i("Oracleus", "AWP SWAPPED: " + url);

                        runOnUiThread(() ->
                            Toast.makeText(
                                MainActivity.this,
                                "Oracleus: AWP swapped!",
                                Toast.LENGTH_SHORT
                            ).show()
                        );

                        return new WebResourceResponse(
                            "image/webp",
                            null,
                            stream
                        );

                    } catch (Exception e) {
                        Log.e("Oracleus", "Error loading AWP asset", e);
                    }
                }

                return super.shouldInterceptRequest(view, request);
            }
        });

        setContentView(webView);
        webView.loadUrl("https://deadshot.io");
    }

    private void applyFullscreen() {
        View decorView = getWindow().getDecorView();

        decorView.setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (hasFocus) {
            applyFullscreen();
        }
    }
}
