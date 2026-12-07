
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
import android.widget.FrameLayout;
import android.graphics.Color;
import android.net.Uri;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final String TAG = "OracleusSwap";
    private static final String REPLACEMENT =
        "swap/weapons/awp/newawpcomp.webp";

    private WebView webView;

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
        webView.loadUrl("https://deadshot.io");

        root.addView(
            webView,
            new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        );

        setContentView(root);
    }

    private WebResourceResponse interceptResource(Uri uri) {

        String host = uri.getHost();
        String path = uri.getPath();

        if (host == null || path == null) return null;

        if (!host.equals("deadshot.io") &&
            !host.endsWith(".deadshot.io")) {
            return null;
        }

        String filename = path.substring(
            path.lastIndexOf('/') + 1
        ).toLowerCase(Locale.ROOT);

        // Keep the original AWP detection rule.
        if (filename.contains("awp") &&
            filename.endsWith(".webp")) {

            Log.i(TAG, "AWP DETECTED: " + filename);

            try {
                // Read the complete replacement image.
                InputStream input = getAssets().open(REPLACEMENT);
                ByteArrayOutputStream output =
                    new ByteArrayOutputStream();

                byte[] buffer = new byte[8192];
                int count;

                while ((count = input.read(buffer)) != -1) {
                    output.write(buffer, 0, count);
                }

                input.close();

                byte[] imageData = output.toByteArray();

                if (imageData.length == 0) {
                    Log.e(TAG, "Replacement image is empty");
                    return null;
                }

                Log.i(TAG, "REPLACEMENT LOADED: "
                    + imageData.length + " bytes");

                return new WebResourceResponse(
                    "image/webp",
                    null,
                    new ByteArrayInputStream(imageData)
                );

            } catch (IOException e) {
                Log.e(TAG, "REPLACEMENT FILE ERROR", e);
                return null;
            }
        }

        return null;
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
