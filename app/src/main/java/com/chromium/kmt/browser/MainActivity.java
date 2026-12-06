package com.chromium.kmt.browser;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private WebView webView;
    private EditText address;
    private ProgressBar progress;
    private TextView status;
    private ImageButton back, forward;
    private boolean rendererGone;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        webView = findViewById(R.id.web_view);
        address = findViewById(R.id.address);
        progress = findViewById(R.id.progress);
        status = findViewById(R.id.status);
        back = findViewById(R.id.back);
        forward = findViewById(R.id.forward);
        back.setOnClickListener(v -> { if (!rendererGone && webView.canGoBack()) webView.goBack(); });
        forward.setOnClickListener(v -> { if (!rendererGone && webView.canGoForward()) webView.goForward(); });
        findViewById(R.id.home).setOnClickListener(v -> navigate(Navigation.HOME));
        findViewById(R.id.reload).setOnClickListener(v -> retry());
        status.setOnClickListener(v -> retry());
        address.setOnEditorActionListener((v, action, event) -> {
            if (action == EditorInfo.IME_ACTION_GO || (event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN)) {
                String target = Navigation.resolve(address.getText().toString());
                if (target == null) {
                    Toast.makeText(this, "請輸入有效的 HTTP 或 HTTPS 網址", Toast.LENGTH_SHORT).show();
                } else {
                    navigate(target);
                    ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE))
                            .hideSoftInputFromWindow(address.getWindowToken(), 0);
                    address.clearFocus();
                    if (!rendererGone) webView.requestFocus();
                }
                return true;
            }
            return false;
        });
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true); // Bundled offline home; navigation is filtered below.
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        webView.setWebViewClient(new WebViewClient() {
            private boolean block(String url) {
                boolean blocked = !Navigation.HOME.equals(url) && !Navigation.isWebUrl(url);
                if (blocked) Toast.makeText(MainActivity.this, "此連結類型暫不支援", Toast.LENGTH_SHORT).show();
                return blocked;
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return block(url); // Android 6 callback
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return block(request.getUrl().toString());
            }
            @Override public void onPageStarted(WebView view, String url, Bitmap icon) {
                status.setVisibility(View.GONE);
                progress.setProgress(0);
                progress.setVisibility(View.VISIBLE);
                syncControls();
            }
            @Override public void onPageFinished(WebView view, String url) {
                progress.setVisibility(View.INVISIBLE);
                syncControls();
            }
            @Override public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    status.setText("無法載入網頁，請檢查連線。點此重試。");
                    status.setVisibility(View.VISIBLE);
                    progress.setVisibility(View.INVISIBLE);
                }
            }
            @Override public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                rendererGone = true;
                ((ViewGroup) view.getParent()).removeView(view);
                view.destroy();
                back.setEnabled(false);
                forward.setEnabled(false);
                progress.setVisibility(View.INVISIBLE);
                status.setText("網頁程序已停止，點此重新開啟瀏覽器。");
                status.setVisibility(View.VISIBLE);
                return true;
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int value) { progress.setProgress(value); }
        });
        if (state == null || webView.restoreState(state) == null) navigate(Navigation.HOME);
        syncControls();
    }
    private void retry() { if (rendererGone) recreate(); else webView.reload(); }
    private void navigate(String target) {
        if (rendererGone) { recreate(); return; }
        webView.loadUrl(target);
    }
    private void syncControls() {
        if (rendererGone) return;
        back.setEnabled(webView.canGoBack());
        forward.setEnabled(webView.canGoForward());
        back.setAlpha(back.isEnabled() ? 1f : .38f);
        forward.setAlpha(forward.isEnabled() ? 1f : .38f);
        if (!address.hasFocus()) {
            String url = webView.getUrl();
            address.setText(url == null || Navigation.HOME.equals(url) ? "" : url);
        }
    }
    @Override protected void onSaveInstanceState(Bundle out) {
        if (!rendererGone) webView.saveState(out);
        super.onSaveInstanceState(out);
    }
    @Override protected void onPause() {
        if (!rendererGone) { webView.onPause(); webView.pauseTimers(); }
        super.onPause();
    }
    @Override protected void onResume() {
        super.onResume();
        if (webView != null && !rendererGone) { webView.resumeTimers(); webView.onResume(); }
    }
    @Override protected void onDestroy() {
        if (webView != null && !rendererGone) {
            webView.stopLoading();
            ((ViewGroup) webView.getParent()).removeView(webView);
            webView.destroy();
        }
        super.onDestroy();
    }
    @Override public void onBackPressed() {
        if (!rendererGone && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
