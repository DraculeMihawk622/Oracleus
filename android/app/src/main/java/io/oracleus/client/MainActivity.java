
package io.oracleus.client;

import android.app.Activity;
import android.os.Bundle;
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
import java.io.IOException;
import java.util.Locale;

public class MainActivity extends Activity {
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
                    WebView view, WebResourceRequest request) {
                return interceptResource(request.getUrl());
            }
        });

        webView.setWebChromeClient(new WebChromeClient());
        webView.loadUrl("https://deadshot.io");

        root.addView(webView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));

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

        String lower = path.toLowerCase(Locale.ROOT);

        if (!lower.startsWith("/weapons/")) return null;

        String filename = path.substring(path.lastIndexOf('/') + 1);

        if (!(filename.endsWith(".webp") ||
              filename.endsWith(".png") ||
              filename.endsWith(".jpg") ||
              filename.endsWith(".jpeg"))) {
            return null;
        }

        try {
            String localPath = findReplacement("swap", filename);

            if (localPath == null) return null;

            InputStream stream = getAssets().open(localPath);

            String mime = "image/webp";

            if (filename.endsWith(".png")) mime = "image/png";
            if (filename.endsWith(".jpg") ||
                filename.endsWith(".jpeg")) {
                mime = "image/jpeg";
            }

            return new WebResourceResponse(mime, null, stream);

        } catch (Exception ignored) {
            return null;
        }
    }

    private String findReplacement(String folder, String filename)
            throws IOException {

        String[] items = getAssets().list(folder);

        if (items == null) return null;

        for (String item : items) {
            String path = folder + "/" + item;
            String[] children = getAssets().list(path);

            if (children == null || children.length == 0) {
                if (item.equals(filename)) return path;
            } else {
                String found = findReplacement(path, filename);
                if (found != null) return found;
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
