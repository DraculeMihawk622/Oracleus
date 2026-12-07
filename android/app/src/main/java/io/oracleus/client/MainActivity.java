
package io.oracleus.client;

import android.app.Activity;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebChromeClient;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.Toast;
import android.graphics.Color;
import android.net.Uri;

import java.io.InputStream;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

public class MainActivity extends Activity {

    private static final String TAG = "OracleusSwap";

    private static final String REPLACEMENT =
        "swap/weapons/awp/awp.webp";

    private WebView webView;

    private final AtomicBoolean successShown =
        new AtomicBoolean(false);

    private final AtomicLong lastErrorTime =
        new AtomicLong(0);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        );

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(16, 17, 20));

        webView = new WebView(this);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setSupportZoom(false);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(
                    WebView view,
                    WebResourceRequest request) {

                return interceptResource(
                    request.getUrl().toString()
                );
            }
        });

        webView.setWebChromeClient(new WebChromeClient());

        root.addView(
            webView,
            new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        );

        setContentView(root);

        webView.loadUrl("https://deadshot.io");
    }

    private WebResourceResponse interceptResource(String url) {

        try {
            // Developer's original AWP detection logic.
            if (url.contains("/awp") && url.endsWith(".webp")) {

                Log.i(TAG, "AWP REQUEST: " + url);

                InputStream input =
                    getAssets().open(REPLACEMENT);

                if (successShown.compareAndSet(false, true)) {
                    Log.i(TAG, "AWP REPLACEMENT LOADED");
                    showStatus("Oracleus: AWP texture loaded");
                }

                return new WebResourceResponse(
                    "image/webp",
                    null,
                    input
                );
            }

        } catch (Exception e) {

            Log.e(TAG, "AWP SWAP ERROR", e);

            long now = SystemClock.elapsedRealtime();
            long previous = lastErrorTime.get();

            if (now - previous > 3000 &&
                lastErrorTime.compareAndSet(previous, now)) {

                showStatus(
                    "AWP swap error: " + e.getMessage()
                );
            }
        }

        return null;
    }

    private void showStatus(String message) {
        runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                Toast.makeText(
                    MainActivity.this,
                    message,
                    Toast.LENGTH_LONG
                ).show();
            }
        });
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
        if (webView != null) {
            webView.destroy();
            webView = null;
        }

        super.onDestroy();
    }
}
