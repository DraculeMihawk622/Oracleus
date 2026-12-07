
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
import android.net.Uri;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private static final String TAG = "OracleusSwap";
    private static final String REPLACEMENT =
            "swap/weapons/awp/awp.webp";

    private WebView webView;
    private TextView diagnosticText;
    private final List<String> matchedUrls = new ArrayList<>();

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

                return interceptResource(request.getUrl());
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
        diagnosticText.setText("Oracleus diagnostics\nWaiting for AWP requests...");
        diagnosticText.setGravity(Gravity.START);

        FrameLayout.LayoutParams diagnosticParams =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.BOTTOM
                );

        root.addView(diagnosticText, diagnosticParams);

        setContentView(root);

        webView.loadUrl("https://deadshot.io");
    }

    private WebResourceResponse interceptResource(Uri uri) {

        String url = uri.toString();

        // Developer's original AWP detection rule.
        if (url.contains("/awp") && url.endsWith(".webp")) {

            Log.i(TAG, "AWP REQUEST: " + url);
            showDiagnostic(url);

            try {
                InputStream input = getAssets().open(REPLACEMENT);

                Log.i(TAG, "REPLACEMENT ASSET OPENED: " + REPLACEMENT);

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

    private void showDiagnostic(String url) {
        runOnUiThread(() -> {
            matchedUrls.add(url);

            while (matchedUrls.size() > 3) {
                matchedUrls.remove(0);
            }

            StringBuilder message = new StringBuilder();
            message.append("ORACLEUS AWP REQUESTS\n");

            for (int i = 0; i < matchedUrls.size(); i++) {
                message.append("\n")
                        .append(i + 1)
                        .append(". ")
                        .append(matchedUrls.get(i));
                message.append("\n");
            }

            diagnosticText.setText(message.toString());
        });
    }

    private void showError(String error) {
        runOnUiThread(() -> {
            diagnosticText.setText(
                    "ORACLEUS SWAP ERROR\n" + error
            );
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
