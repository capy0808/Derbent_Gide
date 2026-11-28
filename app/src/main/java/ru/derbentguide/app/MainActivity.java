package ru.derbentguide.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;

public class MainActivity extends Activity {
    private WebView webView;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        showAnimatedSplash();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void showAnimatedSplash() {
        final FrameLayout splash = new FrameLayout(this);
        splash.setBackgroundColor(Color.rgb(244, 238, 219));
        final ImageView emblem = new ImageView(this);
        emblem.setImageResource(R.drawable.ic_launcher);
        emblem.setScaleType(ImageView.ScaleType.FIT_CENTER);
        splash.addView(emblem, new FrameLayout.LayoutParams(dp(236), dp(236), Gravity.CENTER));

        final TextView eagle = new TextView(this);
        eagle.setText("🦅");
        eagle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 58);
        eagle.setGravity(Gravity.CENTER);
        eagle.setShadowLayer(dp(4), 0, dp(3), 0x66000000);
        eagle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        splash.addView(eagle, new FrameLayout.LayoutParams(dp(82), dp(82), Gravity.CENTER));

        setContentView(splash);
        eagle.setTranslationX(-getResources().getDisplayMetrics().widthPixels * 0.62f);
        eagle.setTranslationY(getResources().getDisplayMetrics().heightPixels * 0.22f);
        eagle.setRotation(-24f);
        eagle.setScaleX(0.72f);
        eagle.setScaleY(0.72f);
        eagle.animate().translationX(0f).translationY(-dp(142))
                .rotation(0f).scaleX(1f).scaleY(1f).setDuration(2200)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(() -> handler.postDelayed(() -> openGuide(), 550)).start();
    }

    private void openGuide() {
        webView = new WebView(this);
        webView.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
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
                fixAttractionLabels(view);
            }
        });
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }

    private void fixAttractionLabels(WebView view) {
        String script = "(function(){"
            + "document.title='Gorec Guide';"
            + "var brandWalker=document.createTreeWalker(document.body,NodeFilter.SHOW_TEXT),brandNode;"
            + "while(brandNode=brandWalker.nextNode()){"
            + "brandNode.nodeValue=brandNode.nodeValue.replace(/Derbent\\s*Guide|Derbent\\s*Gide|DerbentGuide/gi,'Gorec Guide');}"
            + "if(document.getElementById('gorec-label-fix'))return;"
            + "var style=document.createElement('style');style.id='gorec-label-fix';"
            + "style.textContent='*{box-sizing:border-box}html,body{max-width:100%;overflow-x:hidden}';"
            + "document.head.appendChild(style);"
            + "var w=document.createTreeWalker(document.body,NodeFilter.SHOW_TEXT),n;"
            + "while(n=w.nextNode()){if(/достопримечательност/i.test(n.nodeValue)){"
            + "var p=n.parentElement;if(p){p.style.whiteSpace='normal';"
            + "p.style.overflowWrap='anywhere';p.style.wordBreak='break-word';"
            + "p.style.maxWidth='100%';p.style.minWidth='0';p.style.textAlign='center';}"
            + "var c=p;for(var i=0;i<4&&c&&c!==document.body;i++,c=c.parentElement){"
            + "if(c.getBoundingClientRect().width>100){c.style.minWidth='0';"
            + "c.style.overflow='hidden';break;}}}}})();";
        view.evaluateJavascript(script, null);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}