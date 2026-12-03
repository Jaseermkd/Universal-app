package com.universal.mobileparts;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.unity3d.ads.UnityAds;
import com.unity3d.ads.UnityAdsError;
import com.unity3d.ads.InitializationConfiguration;
import com.unity3d.ads.InitializationListener;
import com.unity3d.ads.BannerAd;
import com.unity3d.ads.BannerSize;
import com.unity3d.ads.BannerLoadConfiguration;
import com.unity3d.ads.BannerShowListener;
import com.unity3d.ads.LoadConfiguration;
import com.unity3d.ads.InterstitialAd;
import com.unity3d.ads.InterstitialShowListener;
import com.unity3d.ads.RewardedAd;
import com.unity3d.ads.RewardedShowListener;
import com.unity3d.ads.ShowConfiguration;
import com.unity3d.ads.ShowFinishState;

public class MainActivity extends Activity {

    private static final String GAME_ID = "800484296";

    private static final String BANNER_ID =
            "BP_Banner_Android";

    private static final String INTERSTITIAL_ID =
            "BP_Interstitial_Android";

    private static final String REWARDED_ID =
            "BP_Rewarded_Android";

    // ആദ്യം ടെസ്റ്റ് പരസ്യങ്ങൾ മാത്രം
    private static final boolean TEST_MODE = true;

    private WebView webView;
    private FrameLayout bannerContainer;

    private BannerAd bannerAd;
    private InterstitialAd interstitialAd;
    private RewardedAd rewardedAd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        webView = new WebView(this);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());

        webView.addJavascriptInterface(
                new AdsBridge(),
                "AndroidAds"
        );

        root.addView(
                webView,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        bannerContainer = new FrameLayout(this);

        root.addView(
                bannerContainer,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(50)
                )
        );

        setContentView(root);

        webView.loadUrl("file:///android_asset/index.html");

        initializeUnityAds();
    }

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
    }

    // Unity Ads ആരംഭിക്കുന്നു
    private void initializeUnityAds() {

        InitializationConfiguration config =
                new InitializationConfiguration.Builder(GAME_ID)
                        .withTestMode(TEST_MODE)
                        .build();

        UnityAds.initialize(config, error -> {

            if (error == null) {

                Log.d("UnityAds", "Initialization successful");

                loadBanner();
                loadInterstitial();
                loadRewarded();

            } else {

                Log.e("UnityAds",
                        "Initialization failed: " + error.getMessage());

            }
        });
    }

    // ---------------- BANNER AD ----------------

    private void loadBanner() {

        BannerShowListener listener =
                new BannerShowListener() {

            @Override
            public void onBannerShown(BannerAd ad) {
                Log.d("UnityAds", "Banner shown");
            }

            @Override
            public void onBannerClicked(BannerAd ad) {
                Log.d("UnityAds", "Banner clicked");
            }

            @Override
            public void onBannerFailedToShow(
                    BannerAd ad,
                    UnityAdsError error) {

                Log.e("UnityAds",
                        "Banner error: " + error.getMessage());
            }
        };

        BannerLoadConfiguration config =
                new BannerLoadConfiguration.Builder(
                        BANNER_ID,
                        new BannerSize(320, 50)
                )
                .withListener(listener)
                .build();

        BannerAd.load(config, (ad, error) -> {

            if (ad != null) {

                bannerAd = ad;

                View adView = ad.getView();

                runOnUiThread(() -> {

                    if (adView != null && !isFinishing()) {

                        bannerContainer.removeAllViews();

                        bannerContainer.addView(
                                adView,
                                new FrameLayout.LayoutParams(
                                        FrameLayout.LayoutParams.WRAP_CONTENT,
                                        FrameLayout.LayoutParams.WRAP_CONTENT,
                                        Gravity.CENTER
                                )
                        );
                    }
                });

            } else {

                Log.e("UnityAds",
                        "Banner load failed: " + error.getMessage());

            }
        });
    }

    // ---------------- INTERSTITIAL AD ----------------

    private void loadInterstitial() {

        LoadConfiguration config =
                new LoadConfiguration.Builder(INTERSTITIAL_ID)
                        .build();

        InterstitialAd.load(config, (ad, error) -> {

            if (ad != null) {

                interstitialAd = ad;

                ad.setOnAdExpired(expiredAd -> {

                    interstitialAd = null;
                    loadInterstitial();

                });

                Log.d("UnityAds", "Interstitial loaded");

            } else {

                Log.e("UnityAds",
                        "Interstitial load failed: " + error.getMessage());

            }
        });
    }

    private void showInterstitial() {

        if (interstitialAd == null) {

            Toast.makeText(
                    this,
                    "പരസ്യം തയ്യാറായിട്ടില്ല",
                    Toast.LENGTH_SHORT
            ).show();

            loadInterstitial();
            return;
        }

        InterstitialAd ad = interstitialAd;
        interstitialAd = null;

        ad.show(
                new ShowConfiguration.Builder().build(),

                new InterstitialShowListener() {

            @Override
            public void onStarted(InterstitialAd ad) {
                Log.d("UnityAds", "Interstitial started");
            }

            @Override
            public void onClicked(InterstitialAd ad) {
                Log.d("UnityAds", "Interstitial clicked");
            }

            @Override
            public void onCompleted(
                    InterstitialAd ad,
                    ShowFinishState state) {

                loadInterstitial();
            }

            @Override
            public void onFailed(
                    InterstitialAd ad,
                    UnityAdsError error) {

                Log.e("UnityAds",
                        "Interstitial show failed: " + error.getMessage());

                loadInterstitial();
            }
        });
    }

    // ---------------- REWARDED AD ----------------

    private void loadRewarded() {

        LoadConfiguration config =
                new LoadConfiguration.Builder(REWARDED_ID)
                        .build();

        RewardedAd.load(config, (ad, error) -> {

            if (ad != null) {

                rewardedAd = ad;

                ad.setOnAdExpired(expiredAd -> {

                    rewardedAd = null;
                    loadRewarded();

                });

                Log.d("UnityAds", "Rewarded loaded");

            } else {

                Log.e("UnityAds",
                        "Rewarded load failed: " + error.getMessage());

            }
        });
    }

    private void showRewarded() {

        if (rewardedAd == null) {

            Toast.makeText(
                    this,
                    "Rewarded പരസ്യം തയ്യാറായിട്ടില്ല",
                    Toast.LENGTH_SHORT
            ).show();

            loadRewarded();
            return;
        }

        RewardedAd ad = rewardedAd;
        rewardedAd = null;

        ad.show(
                new ShowConfiguration.Builder().build(),

                new RewardedShowListener() {

            @Override
            public void onStarted(RewardedAd ad) {
                Log.d("UnityAds", "Rewarded started");
            }

            @Override
            public void onClicked(RewardedAd ad) {
                Log.d("UnityAds", "Rewarded clicked");
            }

            @Override
            public void onCompleted(
                    RewardedAd ad,
                    ShowFinishState state) {

                loadRewarded();
            }

            @Override
            public void onFailed(
                    RewardedAd ad,
                    UnityAdsError error) {

                Log.e("UnityAds",
                        "Rewarded show failed: " + error.getMessage());

                loadRewarded();
            }

            @Override
            public void onRewarded(RewardedAd ad) {

                runOnUiThread(() -> {

                    if (webView != null) {

                        webView.evaluateJavascript(
                                "window.onUnityRewardEarned && window.onUnityRewardEarned()",
                                null
                        );
                    }
                });
            }
        });
    }

    // HTML-ൽ നിന്ന് പരസ്യം വിളിക്കാൻ
    private class AdsBridge {

        @JavascriptInterface
        public void showInterstitial() {

            runOnUiThread(() -> showInterstitial());
        }

        @JavascriptInterface
        public void showRewarded() {

            runOnUiThread(() -> showRewarded());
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

    @Override
    public void onBackPressed() {

        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
