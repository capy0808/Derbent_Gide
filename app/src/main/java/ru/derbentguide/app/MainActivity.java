package ru.derbentguide.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;

public class MainActivity extends Activity {
    private WebView webView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        webView = new WebView(this);
        webView.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);

        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                applyLayoutAndEagle(view);
            }
        });

        webView.loadUrl("file:///android_asset/index.html");
    }

    private void applyLayoutAndEagle(WebView view) {
        String script = "(function(){"
            + "if(document.getElementById('gorec-eagle-style'))return;"
            + "var style=document.createElement('style');style.id='gorec-eagle-style';"
            + "style.textContent='*{box-sizing:border-box}html,body{max-width:100%;overflow-x:hidden}';"
            + "document.head.appendChild(style);"
            + "var walker=document.createTreeWalker(document.body,NodeFilter.SHOW_TEXT);"
            + "var node;while(node=walker.nextNode()){"
            + "if(/достопримечательност/i.test(node.nodeValue)){"
            + "var p=node.parentElement;if(p){p.style.whiteSpace='normal';"
            + "p.style.overflowWrap='anywhere';p.style.wordBreak='break-word';"
            + "p.style.maxWidth='100%';p.style.boxSizing='border-box';"
            + "p.style.textAlign='center';}"
            + "var card=p;for(var i=0;i<4&&card&&card!==document.body;i++,card=card.parentElement){"
            + "if(card.getBoundingClientRect().width>100){card.style.minWidth='0';"
            + "card.style.overflow='hidden';break;}}"
            + "}}"
            + "var eagle=document.createElement('div');eagle.id='gorec-flying-eagle';"
            + "eagle.textContent='🦅';eagle.setAttribute('aria-hidden','true');"
            + "eagle.style.cssText='position:fixed;z-index:2147483647;top:5vh;right:5vw;"
            + "font-size:58px;line-height:1;pointer-events:none;filter:drop-shadow(0 5px 5px #0006);"
            + "transform:translate(-85vw,42vh) rotate(-18deg) scale(.65);"
            + "transition:transform 2.2s cubic-bezier(.18,.72,.28,1);';"
            + "document.body.appendChild(eagle);"
            + "requestAnimationFrame(function(){requestAnimationFrame(function(){"
            + "eagle.style.transform='translate(0,0) rotate(0deg) scale(1)';});});"
            + "setTimeout(function(){if(eagle.parentNode)eagle.parentNode.removeChild(eagle);},5200);"
            + "})();";
        view.evaluateJavascript(script, null);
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