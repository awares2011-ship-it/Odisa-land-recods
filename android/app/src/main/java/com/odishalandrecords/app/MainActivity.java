package com.odishalandrecords.app;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.appopen.AppOpenAd;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

import android.widget.FrameLayout;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private WebView webView;
    private InterstitialAd interstitialAd;
    private RewardedAd rewardedAd;
    private boolean pendingNotificationNews = false;
    private int pendingNewsIndex = -1;
    private boolean webViewReady = false;
    private boolean adsInitialized = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private static final String INTERSTITIAL_ID = "ca-app-pub-1607968585289432/5753032196";
    private static final String REWARDED_ID = "ca-app-pub-1607968585289432/1155311631";
    private static final String APP_OPEN_ID = "ca-app-pub-1607968585289432/1187101228";
    private static final String BANNER_ID = "ca-app-pub-1607968585289432/5703709546";

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            if (granted) {
                scheduleNewsNotifications();
            }
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(android.graphics.Color.parseColor("#16a34a"));

        setContentView(R.layout.activity_main);

        MobileAds.initialize(this, initializationStatus -> {
            adsInitialized = true;
            loadInterstitial();
            loadRewarded();
            loadBannerAd();
            // Show app open ad only if NOT coming from notification
            if (!pendingNotificationNews) {
                loadAppOpenAd();
            }
        });

        setupWebView();
        requestNotificationPermission();
        handleNotificationIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && intent.getBooleanExtra("from_notification", false)) {
            pendingNotificationNews = true;
            pendingNewsIndex = intent.getIntExtra("news_index", -1);
            // App is already running, WebView is ready — show ad then news immediately
            if (webViewReady) {
                showAdThenNews();
            }
        }
    }

    private void handleNotificationIntent(Intent intent) {
        if (intent != null && intent.getBooleanExtra("from_notification", false)) {
            pendingNotificationNews = true;
            pendingNewsIndex = intent.getIntExtra("news_index", -1);
        }
    }

    private void showAdThenNews() {
        if (!pendingNotificationNews) return;
        pendingNotificationNews = false;
        final int newsIdx = pendingNewsIndex;

        runOnUiThread(() -> {
            if (interstitialAd != null) {
                interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        interstitialAd = null;
                        loadInterstitial();
                        navigateToNews(newsIdx);
                    }
                    @Override
                    public void onAdFailedToShowFullScreenContent(AdError error) {
                        interstitialAd = null;
                        loadInterstitial();
                        navigateToNews(newsIdx);
                    }
                });
                interstitialAd.show(MainActivity.this);
            } else {
                // Ad not ready — show web interstitial then navigate
                webView.evaluateJavascript(
                    "AdManager.showInterstitial(function(){ showSection('news'); });", null);
                // Also try loading a fresh ad for next time
                loadInterstitial();
            }
        });
    }

    private void navigateToNews(int newsIdx) {
        if (webView != null) {
            webView.evaluateJavascript(
                "window.onNotificationClick(" + newsIdx + ")", null);
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            } else {
                scheduleNewsNotifications();
            }
        } else {
            scheduleNewsNotifications();
        }
    }

    private void scheduleNewsNotifications() {
        // Fire one notification immediately on app launch
        OneTimeWorkRequest immediateWork = new OneTimeWorkRequest.Builder(
            NewsNotificationWorker.class)
            .build();
        WorkManager.getInstance(this).enqueue(immediateWork);

        // Schedule repeating every 30 minutes
        PeriodicWorkRequest newsWork = new PeriodicWorkRequest.Builder(
            NewsNotificationWorker.class, 30, TimeUnit.MINUTES)
            .setInitialDelay(30, TimeUnit.MINUTES)
            .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "odisha_news_notifications",
            ExistingPeriodicWorkPolicy.UPDATE,
            newsWork
        );
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        webView = findViewById(R.id.webview);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);

        webView.addJavascriptInterface(new WebAppInterface(), "Android");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                    return true;
                }
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                webViewReady = true;

                // If launched from notification (cold start), show ad then news
                if (pendingNotificationNews) {
                    // Wait a moment for ads to initialize
                    handler.postDelayed(() -> showAdThenNews(), 1500);
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient());
        webView.loadUrl("file:///android_asset/index.html");
    }

    private void loadInterstitial() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this, INTERSTITIAL_ID, adRequest,
            new InterstitialAdLoadCallback() {
                @Override
                public void onAdLoaded(InterstitialAd ad) {
                    interstitialAd = ad;
                }
                @Override
                public void onAdFailedToLoad(LoadAdError error) {
                    interstitialAd = null;
                    // Retry after 10 seconds
                    handler.postDelayed(() -> loadInterstitial(), 10000);
                }
            });
    }

    private void loadRewarded() {
        AdRequest adRequest = new AdRequest.Builder().build();
        RewardedAd.load(this, REWARDED_ID, adRequest,
            new RewardedAdLoadCallback() {
                @Override
                public void onAdLoaded(RewardedAd ad) {
                    rewardedAd = ad;
                    ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                        @Override
                        public void onAdDismissedFullScreenContent() {
                            rewardedAd = null;
                            loadRewarded();
                        }
                    });
                }
                @Override
                public void onAdFailedToLoad(LoadAdError error) {
                    rewardedAd = null;
                }
            });
    }

    private void loadAppOpenAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        AppOpenAd.load(this, APP_OPEN_ID, adRequest,
            new AppOpenAd.AppOpenAdLoadCallback() {
                @Override
                public void onAdLoaded(AppOpenAd ad) {
                    ad.show(MainActivity.this);
                }
                @Override
                public void onAdFailedToLoad(LoadAdError error) {}
            });
    }

    private void loadBannerAd() {
        FrameLayout bannerContainer = findViewById(R.id.banner_container);
        AdView adView = new AdView(this);
        adView.setAdUnitId(BANNER_ID);
        adView.setAdSize(AdSize.BANNER);
        bannerContainer.addView(adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    public class WebAppInterface {

        @JavascriptInterface
        public void showInterstitial() {
            runOnUiThread(() -> {
                if (interstitialAd != null) {
                    interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                        @Override
                        public void onAdDismissedFullScreenContent() {
                            interstitialAd = null;
                            loadInterstitial();
                        }
                        @Override
                        public void onAdFailedToShowFullScreenContent(AdError error) {
                            interstitialAd = null;
                            loadInterstitial();
                        }
                    });
                    interstitialAd.show(MainActivity.this);
                } else {
                    loadInterstitial();
                }
            });
        }

        @JavascriptInterface
        public void showInterstitial(String adUnitId) {
            showInterstitial();
        }

        @JavascriptInterface
        public void showRewarded() {
            runOnUiThread(() -> {
                if (rewardedAd != null) {
                    rewardedAd.show(MainActivity.this, rewardItem -> {
                        webView.evaluateJavascript("onRewardEarned()", null);
                    });
                }
            });
        }

        @JavascriptInterface
        public void showBanner(String containerId) {
            // Banners handled via native ad container in layout
        }

        @JavascriptInterface
        public void showAppOpenAd() {
            runOnUiThread(() -> loadAppOpenAd());
        }

        @JavascriptInterface
        public void openExternalLink(String url) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        }

        @JavascriptInterface
        public boolean isAdReady() {
            return interstitialAd != null;
        }
    }
}
