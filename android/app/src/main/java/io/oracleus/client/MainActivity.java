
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
import android.view.WindowManager;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.graphics.Color;

import java.io.InputStream;

public class MainActivity extends Activity {

    private static final String TAG = "OracleusSwap";
    private static final String REPLACEMENT =
            "swap/weapons/awp/awp.webp";

    private WebView webView;
    private TextView diagnosticText;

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

                String url = request.getUrl().toString();

                // Developer's original AWP detection condition.
                if (url.contains("/awp") && url.endsWith(".webp")) {

                    Log.i(TAG, "AWP REQUEST: " + url);

                    // Replace only the small image.
                    if (!url.endsWith("/newawpcompsmall.webp")) {
                        return null;
                    }

                    showDiagnostic(url);

                    try {
                        InputStream input =
                                getAssets().open(REPLACEMENT);

                        Log.i(TAG, "SMALL AWP REPLACEMENT LOADED");

                        return new WebResourceResponse(
                                "image/webp",
                                null,
                                input
                        );

                    } catch (Exception e) {
                        Log.e(TAG, "ASSET ERROR", e);
                        showError(e.getMessage());
                    }
                }

                return null;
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

        diagnosticText = new TextView(this);
        diagnosticText.setTextColor(Color.WHITE);
        diagnosticText.setBackgroundColor(Color.rgb(25, 25, 25));
        diagnosticText.setTextSize(11);
        diagnosticText.setPadding(12, 10, 12, 10);
        diagnosticText.setText(
                "Oracleus diagnostics\nWaiting for small AWP request..."
        );

        FrameLayout.LayoutParams params =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.BOTTOM
                );

        root.addView(diagnosticText, params);

        setContentView(root);
        webView.loadUrl("https://deadshot.io");
    }

    private void showDiagnostic(String url) {
        runOnUiThread(() ->
                diagnosticText.setText(
                        "SMALL AWP REPLACEMENT\n\n" + url
                )
        );
    }

    private void showError(String error) {
        runOnUiThread(() ->
                diagnosticText.setText("SWAP ERROR\n" + error)
        );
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
