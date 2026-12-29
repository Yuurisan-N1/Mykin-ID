package com.yuurisan.kincatcher;

import android.app.Activity;
import android.graphics.Color;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.HttpAuthHandler;
import android.webkit.PermissionRequest;
import android.webkit.SslErrorHandler;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.io.ByteArrayInputStream;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

final class RepositoryPage extends FrameLayout {

    interface Host {
        AppStrings strings();

        HistoryStore history();

        ThemePalette palette();

        void toast(String message);
    }

    private static final String[] SECTIONS = new String[]{
            "repository", "releases", "source", "actions"};

    static String savedSection = "repository";

    private final Activity activity;
    private final Host host;
    private final ThemePalette palette;
    private final AppStrings strings;
    private final HistoryStore history;

    private final WebView webView;
    private final TextView address;
    private final TextView banner;
    private final ProgressBar progress;
    private View errorCard;
    private TextView errorText;
    private final Segmented segmented;

    private String currentUrl = RepoUrlPolicy.REPOSITORY_URL;
    private String lastHistoryPath = "";
    private String lastBlockedPath = "";
    private boolean pageFailed;

    RepositoryPage(Activity activity, Host host, String section) {
        super(activity);
        this.activity = activity;
        this.host = host;
        this.palette = host.palette();
        this.strings = host.strings();
        this.history = host.history();

        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        int side = Ui.dp(activity, 18);
        column.setPadding(side, Ui.dp(activity, 10), side, Ui.dp(activity, 12));
        addView(column, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        IconButton reload = Ui.iconButton(activity, palette, R.drawable.ic_refresh, strings.reload);
        reload.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                RepositoryPage.this.reload();
            }
        });

        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout titles = new LinearLayout(activity);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.addView(Ui.pageTitle(activity, strings.repository, palette));
        address = Ui.pageSub(activity, RepoUrlPolicy.displayPath(currentUrl), palette);
        LinearLayout.LayoutParams addressParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        addressParams.topMargin = Ui.dp(activity, 4);
        titles.addView(address, addressParams);
        bar.addView(titles, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams reloadParams = new LinearLayout.LayoutParams(
                Ui.dp(activity, 40), Ui.dp(activity, 40));
        reloadParams.leftMargin = Ui.dp(activity, 12);
        bar.addView(reload, reloadParams);
        column.addView(bar, Ui.matchWrap(activity, 0));

        String[] labels = new String[]{
                strings.repository, strings.releases, strings.source, strings.actions};
        segmented = new Segmented(activity, palette, labels, 0, new Segmented.Listener() {
            @Override
            public void onSelect(int index) {
                loadSection(SECTIONS[index]);
            }
        });
        column.addView(segmented, Ui.matchWrap(activity, 14));

        banner = Ui.text(activity, "", 12.5f, palette.label2, false);
        banner.setLineSpacing(Ui.dp(activity, 2), 1f);
        banner.setPadding(Ui.dp(activity, 12), Ui.dp(activity, 10),
                Ui.dp(activity, 12), Ui.dp(activity, 10));
        banner.setBackground(new GlassDrawable(
                Ui.density(activity), GlassDrawable.STYLE_DANGER, 12f, palette));
        banner.setVisibility(View.GONE);
        column.addView(banner, Ui.matchWrap(activity, 10));

        progress = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgress(0);
        progress.setProgressTintList(ColorStateList.valueOf(palette.accent));
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
        progress.setVisibility(View.INVISIBLE);
        column.addView(progress, Ui.matchHeight(activity, 3, 8));

        FrostedFrame card = new FrostedFrame(activity, palette, 18f, GlassDrawable.STYLE_PANEL, 8f);
        int inner = Ui.dp(activity, 2);
        card.setPadding(inner, inner, inner, inner);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        cardParams.topMargin = Ui.dp(activity, 8);
        column.addView(card, cardParams);

        webView = new WebView(activity);
        webView.setBackgroundColor(palette.browserSurface);
        card.addView(webView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        errorCard = buildErrorCard();
        errorCard.setVisibility(View.GONE);
        FrameLayout.LayoutParams errorParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        errorParams.leftMargin = Ui.dp(activity, 14);
        errorParams.rightMargin = Ui.dp(activity, 14);
        card.addView(errorCard, errorParams);

        configureWebView();
        loadSection(section == null ? "repository" : section);
    }

    private View buildErrorCard() {
        FrostedPanel card = new FrostedPanel(activity, palette, 16f, GlassDrawable.STYLE_RAISED, 12f);
        int pad = Ui.dp(activity, 18);
        card.setPadding(pad, pad, pad, pad);
        card.setClickable(true);

        TextView title = Ui.text(activity, strings.pageLoadFailed, 15f, palette.label, true);
        title.setGravity(Gravity.CENTER);
        card.addView(title);

        errorText = Ui.desc(activity, strings.lockedRepository, palette);
        errorText.setGravity(Gravity.CENTER);
        card.addView(errorText, Ui.matchWrap(activity, 8));

        GlassButton retry = Ui.button(activity, strings.retry, palette, GlassDrawable.STYLE_PRIMARY);
        retry.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                hideError();
                loadUrl(currentUrl);
            }
        });
        card.addView(retry, Ui.matchHeight(activity, 44, 14));
        return card;
    }

    void onShown() {
        if (webView != null) {
            webView.onResume();
        }
    }

    void onHidden() {
        if (webView != null) {
            webView.onPause();
        }
    }

    void onDestroy() {
        try {
            webView.stopLoading();
            webView.setWebChromeClient(null);
            webView.setWebViewClient(null);
            webView.removeAllViews();
            webView.destroy();
        } catch (Throwable ignored) {
        }
    }

    boolean canGoBack() {
        return webView != null && webView.canGoBack();
    }

    void goBack() {
        if (webView != null) {
            webView.goBack();
        }
    }

    void reload() {
        hideError();
        hideBanner();
        if (webView != null) {
            webView.reload();
        }
    }

    void loadSection(String section) {
        String target = section == null ? "repository" : section;
        savedSection = target;
        loadUrl(RepoUrlPolicy.sectionUrl(target));
    }

    private void loadUrl(String url) {
        if (!RepoUrlPolicy.isAllowed(url)) {
            blockNavigation(url);
            url = RepoUrlPolicy.REPOSITORY_URL;
        }
        currentUrl = url;
        pageFailed = false;
        hideError();
        hideBanner();
        updateChrome(url);
        if (webView != null) {
            webView.loadUrl(url);
        }
    }

    private void updateChrome(String url) {
        currentUrl = url;
        if (address != null) {
            address.setText(RepoUrlPolicy.displayPath(url));
        }
    }

    private void blockNavigation(String url) {
        String path = safeBlockedPath(url);
        showBanner(strings.blockedTitle + ". " + strings.blockedBody, true);
        if (!path.equals(lastBlockedPath)) {
            lastBlockedPath = path;
            history.add(HistoryStore.TYPE_BROWSER,
                    strings.browserBlocked, path, true);
        }
    }

    private String safeBlockedPath(String rawUrl) {
        try {
            Uri uri = Uri.parse(rawUrl == null ? "" : rawUrl);
            String host = uri.getHost();
            String path = uri.getPath();
            if (host == null) {
                return strings.externalBlocked;
            }
            return host + (path == null ? "" : path);
        } catch (Throwable ignored) {
            return strings.externalBlocked;
        }
    }

    private void showBanner(String text, boolean error) {
        if (banner == null) {
            return;
        }
        banner.setText(text);
        banner.setTextColor(error ? palette.dangerFg : palette.label2);
        banner.setBackground(new GlassDrawable(Ui.density(activity),
                error ? GlassDrawable.STYLE_DANGER : GlassDrawable.STYLE_QUIET, 12f, palette));
        banner.setVisibility(View.VISIBLE);
    }

    private void hideBanner() {
        if (banner != null) {
            banner.setVisibility(View.GONE);
        }
    }

    private void showError(String detail) {
        pageFailed = true;
        if (errorText != null) {
            errorText.setText(detail == null || detail.isEmpty()
                    ? strings.lockedRepository : detail);
        }
        if (errorCard != null) {
            errorCard.setVisibility(View.VISIBLE);
        }
        if (progress != null) {
            progress.setVisibility(View.INVISIBLE);
        }
    }

    private void hideError() {
        pageFailed = false;
        if (errorCard != null) {
            errorCard.setVisibility(View.GONE);
        }
    }

    private void configureWebView() {
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(false);
        webSettings.setAllowFileAccess(false);
        webSettings.setAllowContentAccess(false);
        webSettings.setAllowFileAccessFromFileURLs(false);
        webSettings.setAllowUniversalAccessFromFileURLs(false);
        webSettings.setSupportMultipleWindows(false);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(false);
        webSettings.setLoadsImagesAutomatically(true);
        webSettings.setBlockNetworkImage(false);
        webSettings.setBlockNetworkLoads(false);
        webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        webSettings.setMediaPlaybackRequiresUserGesture(true);
        webSettings.setSupportZoom(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setTextZoom(100);
        if (Build.VERSION.SDK_INT >= 26) {
            webSettings.setSafeBrowsingEnabled(true);
        }
        if (Build.VERSION.SDK_INT >= 29) {
            webSettings.setForceDark(palette.dark
                    ? WebSettings.FORCE_DARK_ON : WebSettings.FORCE_DARK_OFF);
        }
        String agent = webSettings.getUserAgentString();
        webSettings.setUserAgentString(agent + " MykinCatcher/2.18");

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(webView, false);

        webView.setWebViewClient(new LockedClient());
        webView.setWebChromeClient(new LockedChromeClient());
        webView.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url,
                                        String userAgent,
                                        String contentDisposition,
                                        String mimeType,
                                        long contentLength) {
                showBanner(strings.downloadBlocked, true);
                host.toast(strings.downloadBlocked);
                history.add(HistoryStore.TYPE_BROWSER,
                        strings.browserBlocked, strings.downloadBlocked, true);
            }
        });
    }

    private final class LockedClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            if (request == null || request.getUrl() == null) {
                return true;
            }
            String url = request.getUrl().toString();
            if ("about:blank".equals(url)) {
                return false;
            }
            if (RepoUrlPolicy.isAllowed(url)) {
                return false;
            }
            blockNavigation(url);
            return true;
        }

        @Override
        @SuppressWarnings("deprecation")
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            if ("about:blank".equals(url)) {
                return false;
            }
            if (RepoUrlPolicy.isAllowed(url)) {
                return false;
            }
            blockNavigation(url);
            return true;
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(
                WebView view, WebResourceRequest request) {
            if (request == null || request.getUrl() == null) {
                return blockedResource();
            }
            Uri uri = request.getUrl();
            if (request.isForMainFrame()) {
                return RepoUrlPolicy.isAllowed(uri.toString())
                        ? null : blockedResource();
            }
            return isAllowedResource(uri) ? null : blockedResource();
        }

        @Override
        public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
            if (!RepoUrlPolicy.isAllowed(url)) {
                view.stopLoading();
                blockNavigation(url);
                loadUrl(currentUrl);
                return;
            }
            pageFailed = false;
            hideError();
            updateChrome(url);
            if (progress != null) {
                progress.setVisibility(View.VISIBLE);
                progress.setProgress(8);
            }
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            if (progress != null) {
                progress.setProgress(100);
                progress.setVisibility(View.INVISIBLE);
            }
            if (!RepoUrlPolicy.isAllowed(url)) {
                blockNavigation(url);
                loadUrl(currentUrl);
                return;
            }
            updateChrome(url);
            String path = RepoUrlPolicy.historyPath(url);
            if (!pageFailed && !path.equals(lastHistoryPath)) {
                lastHistoryPath = path;
                history.add(HistoryStore.TYPE_BROWSER,
                        strings.browserOpened, path, false);
            }
        }

        @Override
        public void onReceivedError(WebView view,
                                    WebResourceRequest request,
                                    WebResourceError error) {
            if (request != null && request.isForMainFrame()) {
                String detail = error == null || error.getDescription() == null
                        ? strings.pageLoadFailed : error.getDescription().toString();
                showError(detail);
                history.add(HistoryStore.TYPE_BROWSER,
                        strings.pageLoadFailed,
                        RepoUrlPolicy.historyPath(currentUrl), true);
            }
        }

        @Override
        public void onReceivedHttpError(WebView view,
                                        WebResourceRequest request,
                                        WebResourceResponse response) {
            if (request != null && request.isForMainFrame()
                    && response != null && response.getStatusCode() >= 400) {
                showError(strings.pageLoadFailed + " HTTP " + response.getStatusCode());
            }
        }

        @Override
        public void onReceivedSslError(WebView view,
                                       SslErrorHandler handler,
                                       SslError error) {
            if (handler != null) {
                handler.cancel();
            }
            showError(strings.pageLoadFailed);
            history.add(HistoryStore.TYPE_BROWSER,
                    strings.pageLoadFailed, "TLS", true);
        }

        @Override
        public void onReceivedHttpAuthRequest(WebView view,
                                              HttpAuthHandler handler,
                                              String host,
                                              String realm) {
            if (handler != null) {
                handler.cancel();
            }
            showBanner(strings.externalBlocked, true);
        }
    }

    private final class LockedChromeClient extends WebChromeClient {
        @Override
        public void onProgressChanged(WebView view, int newProgress) {
            if (progress == null) {
                return;
            }
            progress.setProgress(Math.max(0, Math.min(100, newProgress)));
            progress.setVisibility(newProgress >= 100 ? View.INVISIBLE : View.VISIBLE);
        }

        @Override
        public boolean onCreateWindow(WebView view,
                                      boolean isDialog,
                                      boolean isUserGesture,
                                      android.os.Message resultMsg) {
            showBanner(strings.externalBlocked, true);
            return false;
        }

        @Override
        public boolean onShowFileChooser(WebView view,
                                         ValueCallback<Uri[]> callback,
                                         FileChooserParams params) {
            if (callback != null) {
                callback.onReceiveValue(null);
            }
            showBanner(strings.externalBlocked, true);
            return true;
        }

        @Override
        public void onPermissionRequest(PermissionRequest request) {
            if (request != null) {
                request.deny();
            }
            showBanner(strings.externalBlocked, true);
        }

        @Override
        public void onGeolocationPermissionsShowPrompt(
                String origin, android.webkit.GeolocationPermissions.Callback callback) {
            if (callback != null) {
                callback.invoke(origin, false, false);
            }
        }
    }

    private boolean isAllowedResource(Uri uri) {
        if (uri == null || !"https".equals(lower(uri.getScheme()))) {
            return false;
        }
        String host = lower(uri.getHost());
        Set<String> allowed = new HashSet<String>();
        allowed.add("github.com");
        allowed.add("api.github.com");
        allowed.add("github.githubassets.com");
        allowed.add("avatars.githubusercontent.com");
        allowed.add("raw.githubusercontent.com");
        allowed.add("camo.githubusercontent.com");
        allowed.add("media.githubusercontent.com");
        allowed.add("user-images.githubusercontent.com");
        allowed.add("private-user-images.githubusercontent.com");
        return allowed.contains(host);
    }

    private WebResourceResponse blockedResource() {
        return new WebResourceResponse(
                "text/plain",
                "UTF-8",
                403,
                "Blocked",
                null,
                new ByteArrayInputStream(new byte[0]));
    }

    private static String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
