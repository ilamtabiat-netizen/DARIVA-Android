
package com.dariva.app;

import android.app.Activity;
import android.os.Bundle;
import android.net.Uri;
import android.content.Intent;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;

import java.util.Locale;

public class MainActivity extends Activity {

    private static final String USER_PANEL_URL = "https://dariva.ir/";
    private static final String MAIN_HOST = "dariva.ir";

    private WebView webView;

    private boolean isAdminPage(Uri uri) {
        String host = uri.getHost();
        String path = uri.getPath();

        if (host == null || path == null) {
            return false;
        }

        return host.equalsIgnoreCase(MAIN_HOST)
            && (path.equalsIgnoreCase("/admin")
            || path.toLowerCase(Locale.ROOT).startsWith("/admin/"));
    }

    private boolean handleNavigation(Uri uri) {

        if (isAdminPage(uri)) {
            Toast.makeText(
                this,
                "پنل مدیریت در اپلیکیشن قابل دسترسی نیست.",
                Toast.LENGTH_LONG
            ).show();

            return true;
        }

        String host = uri.getHost();

        if (host != null && host.equalsIgnoreCase(MAIN_HOST)) {
            return false;
        }

        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
        } catch (Exception ignored) {
        }

        return true;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(15, 17, 35));

        TextView header = new TextView(this);
        header.setText("DARIVA");
        header.setTextColor(Color.WHITE);
        header.setTextSize(22);
        header.setGravity(Gravity.CENTER);
        header.setPadding(16, 18, 16, 18);
        header.setBackgroundColor(Color.rgb(35, 29, 72));

        root.addView(header, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.WHITE);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);

        CookieManager.getInstance().setAcceptCookie(true);

        webView.setWebChromeClient(new WebChromeClient());

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view,
                WebResourceRequest request
            ) {
                return handleNavigation(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view,
                String url
            ) {
                return handleNavigation(Uri.parse(url));
            }
        });

        root.addView(webView, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1
        ));

        setContentView(root);

        webView.loadUrl(USER_PANEL_URL);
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
