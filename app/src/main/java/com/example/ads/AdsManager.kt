package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.ArcadeOrange
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonNavyMid
import com.example.ui.theme.NeonNavyPanel
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback

/**
 * Full Google Mobile Ads (AdMob) lifecycle manager handling:
 * - App Open Ads
 * - Banner Ads
 * - Interstitial Ads (frequency-capped at natural breaks)
 * - Native Advanced Ads
 * - Rewarded Ads (revive, 2x coins, bonus coins)
 * - Rewarded Interstitial Ads
 */
class AdsManager(private val context: Context) {

    private var isInitialized = false
    private var personalizedAds = true

    private var appOpenAd: AppOpenAd? = null
    private var isShowingAppOpen = false
    private var lastAppOpenShownMs = 0L

    private var interstitialAd: InterstitialAd? = null
    private var lastInterstitialShownMs = 0L
    private var completedRunsSinceInterstitial = 0

    private var rewardedAd: RewardedAd? = null
    private var rewardedInterstitialAd: RewardedInterstitialAd? = null

    fun initialize(personalized: Boolean) {
        personalizedAds = personalized
        if (isInitialized) return
        isInitialized = true
        try {
            MobileAds.initialize(context) {
                preloadAll()
            }
        } catch (_: Exception) {
            // Keep app running smoothly even if Play Services is unavailable
        }
    }

    fun updateConsent(personalized: Boolean) {
        personalizedAds = personalized
    }

    fun buildAdRequest(): AdRequest {
        val builder = AdRequest.Builder()
        if (!personalizedAds) {
            val extras = Bundle().apply { putString("npa", "1") }
            builder.addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
        }
        return builder.build()
    }

    private fun preloadAll() {
        loadAppOpenAd()
        loadInterstitialAd()
        loadRewardedAd()
        loadRewardedInterstitialAd()
    }

    fun loadAppOpenAd() {
        try {
            AppOpenAd.load(
                context,
                AdConfig.appOpenAdId,
                buildAdRequest(),
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        appOpenAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        appOpenAd = null
                    }
                }
            )
        } catch (_: Exception) {
        }
    }

    fun showAppOpenIfReady(activity: Activity) {
        val now = System.currentTimeMillis()
        if (isShowingAppOpen || now - lastAppOpenShownMs < 180_000L) return
        val ad = appOpenAd ?: run {
            loadAppOpenAd()
            return
        }
        isShowingAppOpen = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowingAppOpen = false
                lastAppOpenShownMs = System.currentTimeMillis()
                appOpenAd = null
                loadAppOpenAd()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                isShowingAppOpen = false
                appOpenAd = null
                loadAppOpenAd()
            }
        }
        try {
            ad.show(activity)
        } catch (_: Exception) {
            isShowingAppOpen = false
        }
    }

    fun loadInterstitialAd() {
        try {
            InterstitialAd.load(
                context,
                AdConfig.interstitialAdId,
                buildAdRequest(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                    }
                }
            )
        } catch (_: Exception) {
        }
    }

    fun onNaturalBreak(activity: Activity?, onDone: () -> Unit) {
        completedRunsSinceInterstitial++
        val now = System.currentTimeMillis()
        val eligible = completedRunsSinceInterstitial >= AdConfig.INTERSTITIAL_EVERY_N_RUNS &&
            (now - lastInterstitialShownMs >= AdConfig.INTERSTITIAL_COOLDOWN_MS)
        val ad = interstitialAd
        if (activity == null || !eligible || ad == null) {
            if (ad == null) loadInterstitialAd()
            onDone()
            return
        }
        completedRunsSinceInterstitial = 0
        lastInterstitialShownMs = now
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                loadInterstitialAd()
                onDone()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                loadInterstitialAd()
                onDone()
            }
        }
        try {
            ad.show(activity)
        } catch (_: Exception) {
            onDone()
        }
    }

    fun loadRewardedAd() {
        try {
            RewardedAd.load(
                context,
                AdConfig.rewardedAdId,
                buildAdRequest(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                    }
                }
            )
        } catch (_: Exception) {
        }
    }

    fun isRewardedReady(): Boolean = rewardedAd != null

    fun showRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit
    ) {
        val ad = rewardedAd
        if (activity == null || ad == null) {
            loadRewardedAd()
            onUnavailable()
            return
        }
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                loadRewardedAd()
                if (earned) onRewardEarned()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                loadRewardedAd()
                onUnavailable()
            }
        }
        try {
            ad.show(activity) {
                earned = true
            }
        } catch (_: Exception) {
            onUnavailable()
        }
    }

    fun loadRewardedInterstitialAd() {
        try {
            RewardedInterstitialAd.load(
                context,
                AdConfig.rewardedInterstitialAdId,
                buildAdRequest(),
                object : RewardedInterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedInterstitialAd) {
                        rewardedInterstitialAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedInterstitialAd = null
                    }
                }
            )
        } catch (_: Exception) {
        }
    }

    fun showRewardedInterstitial(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit
    ) {
        val ad = rewardedInterstitialAd
        if (activity == null || ad == null) {
            loadRewardedInterstitialAd()
            showRewardedAd(activity, onRewardEarned, onUnavailable)
            return
        }
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedInterstitialAd = null
                loadRewardedInterstitialAd()
                if (earned) onRewardEarned()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedInterstitialAd = null
                loadRewardedInterstitialAd()
                onUnavailable()
            }
        }
        try {
            ad.show(activity) {
                earned = true
            }
        } catch (_: Exception) {
            onUnavailable()
        }
    }
}

@Composable
fun AdBannerFooter(
    adsManager: AdsManager,
    modifier: Modifier = Modifier
) {
    var adLoaded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .testTag("ad_banner_footer"),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (adLoaded) 54.dp else 0.dp),
            factory = { ctx ->
                AdView(ctx).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = AdConfig.bannerAdId
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            adLoaded = true
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            adLoaded = false
                        }
                    }
                    try {
                        loadAd(adsManager.buildAdRequest())
                    } catch (_: Exception) {
                        adLoaded = false
                    }
                }
            },
            onRelease = { adView ->
                try {
                    adView.destroy()
                } catch (_: Exception) {
                }
            }
        )
        if (!adLoaded) {
            Spacer(modifier = Modifier.height(0.dp))
        }
    }
}

@Composable
fun NativeAdvancedAdCard(
    adsManager: AdsManager,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(Unit) {
        val loader = try {
            AdLoader.Builder(context, AdConfig.nativeAdvancedAdId)
                .forNativeAd { ad ->
                    nativeAd?.destroy()
                    nativeAd = ad
                }
                .withNativeAdOptions(NativeAdOptions.Builder().build())
                .build()
        } catch (_: Exception) {
            null
        }
        try {
            loader?.loadAd(adsManager.buildAdRequest())
        } catch (_: Exception) {
        }
        onDispose {
            nativeAd?.destroy()
            nativeAd = null
        }
    }

    val ad = nativeAd ?: return
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NeonNavyPanel.copy(alpha = 0.94f))
            .border(1.2.dp, NeonCyan.copy(alpha = 0.45f), shape)
            .padding(10.dp)
            .testTag("native_ad_card")
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { ctx ->
                val nativeView = com.google.android.gms.ads.nativead.NativeAdView(ctx)
                val container = android.widget.LinearLayout(ctx).apply {
                    orientation = android.widget.LinearLayout.VERTICAL
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }
                val topRow = android.widget.LinearLayout(ctx).apply {
                    orientation = android.widget.LinearLayout.HORIZONTAL
                    gravity = android.view.Gravity.CENTER_VERTICAL
                }
                val badge = android.widget.TextView(ctx).apply {
                    text = "AD"
                    textSize = 10f
                    setTextColor(android.graphics.Color.BLACK)
                    setBackgroundColor(android.graphics.Color.parseColor("#FF9000"))
                    setPadding(12, 2, 12, 2)
                }
                val headline = android.widget.TextView(ctx).apply {
                    textSize = 15f
                    setTextColor(android.graphics.Color.WHITE)
                    setPadding(16, 0, 0, 0)
                }
                val body = android.widget.TextView(ctx).apply {
                    textSize = 12f
                    setTextColor(android.graphics.Color.parseColor("#9BB4E3"))
                    setPadding(0, 8, 0, 8)
                }
                val cta = android.widget.Button(ctx).apply {
                    textSize = 13f
                    setTextColor(android.graphics.Color.WHITE)
                    setBackgroundColor(android.graphics.Color.parseColor("#0D7BFF"))
                }
                topRow.addView(badge)
                topRow.addView(headline)
                container.addView(topRow)
                container.addView(body)
                container.addView(cta)
                nativeView.addView(container)
                nativeView.headlineView = headline
                nativeView.bodyView = body
                nativeView.callToActionView = cta
                nativeView
            },
            update = { nativeView ->
                (nativeView.headlineView as? android.widget.TextView)?.text = ad.headline ?: ""
                (nativeView.bodyView as? android.widget.TextView)?.text = ad.body ?: ""
                (nativeView.callToActionView as? android.widget.Button)?.text = ad.callToAction ?: "OPEN"
                nativeView.setNativeAd(ad)
            }
        )
    }
}
