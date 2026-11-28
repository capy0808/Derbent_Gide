package ru.derbentguide.app;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.view.Window;
import android.view.WindowManager;

public class MainActivity extends Activity {
    private WebView webView;
    private void applyAppName(WebView view) {
        String script = "(function(){"
            + "document.title='Gorec Gide';"
            + "function rename(){"
            + "var walker=document.createTreeWalker(document.body,NodeFilter.SHOW_TEXT,null,false);"
            + "var n; while(n=walker.nextNode()){"
            + "n.nodeValue=n.nodeValue.replace(/Derbent Guide/gi,'Gorec Gide').replace(/Derbent Guide/gi,'Gorec Gide');"
            + "}"
            + "document.querySelectorAll('[title],[aria-label]').forEach(function(e){"
            + "['title','aria-label'].forEach(function(a){var v=e.getAttribute(a);if(v)e.setAttribute(a,v.replace(/Derbent Guide/gi,'Gorec Gide'));});"
            + "});"
            + "}"
            + "rename(); new MutationObserver(rename).observe(document.documentElement,{subtree:true,childList:true,characterData:true});"
            + "})();";
        view.evaluateJavascript(script, null);
    }
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        webView = new WebView(this);
        setContentView(webView);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                applyAppName(view);
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) { return false; }
        });
        webView.loadUrl("file:///android_asset/index.html");
    }
    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack(); else super.onBackPressed();
    }
}