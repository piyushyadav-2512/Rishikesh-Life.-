package com.rishikeshlife.game;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

public class MainActivity extends Activity {
    private static final String TEST_REWARDED = "ca-app-pub-3940256099942544/5224354917";
    private WebView webView;
    private RewardedAd rewardedAd;
    private boolean adsReady;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        webView = new WebView(this);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new AdsBridge(), "AndroidAds");
        setContentView(webView);
        MobileAds.initialize(this, status -> { adsReady = true; loadAd(); });
        webView.loadUrl("file:///android_asset/index.html");
    }
    private void loadAd() {
        if (!adsReady) return;
        RewardedAd.load(this, TEST_REWARDED, new AdRequest.Builder().build(), new RewardedAdLoadCallback() {
            @Override public void onAdLoaded(RewardedAd ad) { rewardedAd = ad; }
            @Override public void onAdFailedToLoad(LoadAdError error) { rewardedAd = null; }
        });
    }
    private class AdsBridge {
        @JavascriptInterface public void showRewarded() {
            runOnUiThread(() -> {
                if (rewardedAd == null) {
                    Toast.makeText(MainActivity.this, "Ad अभी तैयार नहीं है। थोड़ी देर बाद कोशिश करें।", Toast.LENGTH_SHORT).show();
                    loadAd(); return;
                }
                RewardedAd ad = rewardedAd; rewardedAd = null;
                ad.show(MainActivity.this, reward -> webView.evaluateJavascript("window.__rishikeshRewardCoins(100)", null));
                loadAd();
            });
        }
    }
    @Override public void onBackPressed() { if (webView != null && webView.canGoBack()) webView.goBack(); else super.onBackPressed(); }
    @Override protected void onDestroy() { if (webView != null) webView.destroy(); super.onDestroy(); }
}
