package ru.derbentguide.app;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.view.View;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.LinearGradient;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;

public class MainActivity extends Activity {
    private WebView webView;
    private ValueAnimator splashAnimator;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        showAnimatedSplash();
    }

    private void showAnimatedSplash() {
        WebView splash = new WebView(this);
        splash.setBackgroundColor(Color.BLACK);
        splash.getSettings().setJavaScriptEnabled(false);
        splash.getSettings().setAllowFileAccess(true);
        setContentView(splash);
        splash.loadUrl("file:///android_asset/splash.html");
        splashAnimator = ValueAnimator.ofFloat(0f, 1f);
        splashAnimator.setDuration(5000L);
        splashAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        splashAnimator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                if (!isFinishing()) openGuide();
            }
        });
        splashAnimator.start();
    }

    private class CinematicSplashView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private float progress;
        private final Typeface serif = Typeface.create("serif", Typeface.BOLD);
        private final Typeface sans = Typeface.create("sans-serif-light", Typeface.NORMAL);

        CinematicSplashView() {
            super(MainActivity.this);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        void setProgress(float value) {
            progress = value;
            invalidate();
        }

        private int gold = Color.rgb(255, 207, 112);
        private void paint(int color) {
            p.setShader(null); p.setColor(color); p.setStyle(Paint.Style.FILL);
            p.setStrokeWidth(1f); p.setAlpha(255);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float sx = getWidth() / 1080f, sy = getHeight() / 1920f;
            canvas.save();
            canvas.scale(sx, sy);

            p.setShader(new LinearGradient(0, 0, 0, 1920,
                    new int[]{Color.rgb(13, 28, 57), Color.rgb(69, 76, 105),
                            Color.rgb(207, 119, 72), Color.rgb(21, 28, 42)},
                    new float[]{0f, .43f, .72f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, 1080, 1920, p);
            p.setShader(null);

            float sunY = 1030f + (1f - Math.min(1f, progress * 1.65f)) * 300f;
            p.setShader(new RadialGradient(790, sunY, 440,
                    new int[]{0x88FFE6A0, 0x33FFB65C, 0x00FF9B42},
                    null, Shader.TileMode.CLAMP));
            canvas.drawRect(250, 400, 1080, 1500, p);
            p.setShader(null);
            paint(0xFFFFD88A);
            canvas.drawCircle(790, sunY, 94, p);
            paint(0x55FFE2A0);
            canvas.drawCircle(790, sunY, 125, p);

            // Distant Caucasus ridges
            path.reset(); path.moveTo(0, 1120); path.lineTo(130, 930);
            path.lineTo(245, 1030); path.lineTo(420, 770); path.lineTo(570, 990);
            path.lineTo(730, 810); path.lineTo(900, 1020); path.lineTo(1080, 875);
            path.lineTo(1080, 1450); path.lineTo(0, 1450); path.close();
            paint(Color.rgb(43, 58, 78)); canvas.drawPath(path, p);
            path.reset(); path.moveTo(0, 1260); path.lineTo(190, 1070);
            path.lineTo(340, 1190); path.lineTo(520, 960); path.lineTo(690, 1180);
            path.lineTo(850, 1010); path.lineTo(1080, 1190);
            path.lineTo(1080, 1600); path.lineTo(0, 1600); path.close();
            paint(Color.rgb(28, 43, 57)); canvas.drawPath(path, p);

            // Sea and glowing horizon
            paint(Color.rgb(32, 52, 65)); canvas.drawRect(0, 1280, 1080, 1920, p);
            p.setShader(new LinearGradient(0, 1280, 0, 1720,
                    0x55FFC16F, 0x00202F43, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 1280, 1080, 1720, p); p.setShader(null);

            // Derbent fortress silhouette
            paint(Color.rgb(17, 26, 34));
            canvas.drawRect(65, 1085, 490, 1330, p);
            canvas.drawRect(95, 1010, 175, 1345, p);
            canvas.drawRect(380, 1035, 455, 1345, p);
            canvas.drawRect(70, 1070, 490, 1115, p);
            for (int x = 82; x < 490; x += 54) {
                canvas.drawRect(x, 1040, x + 24, 1085, p);
            }
            paint(0xFFB77A45);
            canvas.drawRect(110, 1155, 160, 1330, p);
            canvas.drawRect(400, 1170, 438, 1330, p);

            // Warm foreground
            path.reset(); path.moveTo(0, 1480); path.lineTo(220, 1380);
            path.lineTo(420, 1470); path.lineTo(650, 1400);
            path.lineTo(850, 1510); path.lineTo(1080, 1430);
            path.lineTo(1080, 1920); path.lineTo(0, 1920); path.close();
            paint(Color.rgb(18, 27, 35)); canvas.drawPath(path, p);

            // Flying eagle, gliding across the sky
            float eagleX = -180f + progress * 1500f;
            float eagleY = 440f - (float)Math.sin(progress * Math.PI) * 90f;
            canvas.save(); canvas.translate(eagleX, eagleY);
            p.setColor(0xFF171D25); p.setStyle(Paint.Style.FILL);
            path.reset(); path.moveTo(0, 0);
            path.cubicTo(-105, -75, -180, -115, -265, -92);
            path.cubicTo(-190, -45, -130, 15, -45, 28);
            path.cubicTo(-5, 65, 40, 65, 72, 22);
            path.cubicTo(160, 15, 220, -45, 275, -92);
            path.cubicTo(190, -120, 110, -72, 25, -5);
            path.close(); canvas.drawPath(path, p);
            paint(0xFFFFC56F);
            path.reset(); path.moveTo(62, -5); path.lineTo(112, 5);
            path.lineTo(78, 20); path.close(); canvas.drawPath(path, p);
            canvas.restore();

            // Brand emblem: sunrise arc and mountain peak
            float emblemAlpha = Math.max(0f, Math.min(1f, (progress - .22f) * 4.5f));
            p.setAlpha((int)(255 * emblemAlpha)); p.setColor(gold);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5f);
            canvas.drawArc(300, 555, 780, 1035, 200, 140, false, p);
            path.reset(); path.moveTo(390, 870); path.lineTo(500, 735);
            path.lineTo(560, 800); path.lineTo(655, 680); path.lineTo(755, 870);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(8f);
            canvas.drawPath(path, p);
            p.setStyle(Paint.Style.FILL); p.setAlpha(255);

            // App name fades and gently scales into view
            float titleAlpha = Math.max(0f, Math.min(1f, (progress - .38f) * 3.8f));
            p.setAlpha((int)(255 * titleAlpha));
            p.setTextAlign(Paint.Align.CENTER); p.setTypeface(serif);
            p.setTextSize(106); p.setShadowLayer(18, 0, 5, 0xAA000000);
            p.setColor(0xFFFFD58B);
            canvas.drawText("GOREC GUIDE", 540, 1110, p);
            p.clearShadowLayer(); p.setTypeface(sans); p.setTextSize(39);
            p.setColor(0xFFFFE6BF);
            canvas.drawText("ОТКРОЙ ДЕРБЕНТ", 540, 1185, p);
            p.setAlpha(255);

            // Thin golden divider and final tagline
            float taglineAlpha = Math.max(0f, Math.min(1f, (progress - .65f) * 4f));
            p.setAlpha((int)(255 * taglineAlpha)); p.setColor(gold);
            p.setStrokeWidth(2f);
            canvas.drawLine(260, 1240, 820, 1240, p);
            p.setTypeface(sans); p.setTextSize(29); p.setTextAlign(Paint.Align.CENTER);
            p.setColor(Color.WHITE);
            canvas.drawText("ПУТЕШЕСТВУЙ • УЗНАВАЙ • ОТКРЫВАЙ", 540, 1300, p);
            p.setAlpha(255);

            // Cinematic vignette
            p.setShader(new RadialGradient(540, 900, 1050,
                    new int[]{0x00000000, 0x55000000, 0xAA000000},
                    new float[]{.45f, .82f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, 1080, 1920, p); p.setShader(null);
            canvas.restore();
        }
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
                return handleExternalUrl(request.getUrl().toString());
            }
            @SuppressWarnings("deprecation")
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleExternalUrl(url);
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

    private boolean handleExternalUrl(String url) {
        Uri uri = Uri.parse(url);
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase();
        boolean external = scheme.equals("tel") || scheme.equals("mailto")
                || host.equals("wa.me") || host.endsWith("whatsapp.com")
                || host.equals("www.google.com") || host.equals("maps.google.com");
        if (!external) return false;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
        } catch (Exception e) {
            if (host.equals("wa.me") || host.endsWith("whatsapp.com")) {
                try {
                    Intent browser = new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://wa.me/79894414445"));
                    startActivity(browser);
                } catch (Exception ignored) {
                    android.widget.Toast.makeText(this,
                            "Не удалось открыть WhatsApp. Позвоните: +7 (989) 441-44-45",
                            android.widget.Toast.LENGTH_LONG).show();
                }
            } else {
                android.widget.Toast.makeText(this, "Не удалось открыть ссылку",
                        android.widget.Toast.LENGTH_SHORT).show();
            }
        }
        return true;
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
        view.evaluateJavascript("(function(){if(document.getElementById('gorec-tours-entry'))return;var b=document.createElement('button');b.id='gorec-tours-entry';b.textContent='⛰ Экскурсии Gorec Tour';b.setAttribute('aria-label','Открыть каталог экскурсий Gorec Tour');b.style.cssText='position:fixed;right:14px;bottom:calc(env(safe-area-inset-bottom,0px) + 82px);z-index:2147483647;border:0;border-radius:24px;padding:13px 17px;background:#183d31;color:#fff;font-size:14px;font-weight:700;box-shadow:0 4px 16px #0005;';b.onclick=function(){window.location.href='file:///android_asset/tours.html';};document.body.appendChild(b);})();", null);
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (splashAnimator != null) splashAnimator.cancel();
        if (webView != null) { webView.destroy(); webView = null; }
        super.onDestroy();
    }
}
