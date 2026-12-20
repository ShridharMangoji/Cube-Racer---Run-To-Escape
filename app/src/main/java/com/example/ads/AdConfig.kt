package com.example.ads

import com.example.BuildConfig

/**
 * Centralized Google Mobile Ads (AdMob) configuration.
 * Contains all production App ID and Ad Unit IDs provided for Cube Racer - Run To Escape.
 * Automatically uses official Google test IDs during debug builds to prevent invalid-traffic policy violations.
 */
object AdConfig {
    // Production IDs (verbatim from project configuration)
    const val PROD_APP_ID = "ca-app-pub-6160291948538914~7414096872"
    const val PROD_APP_OPEN_AD_ID = "ca-app-pub-6160291948538914/2608641872"
    const val PROD_BANNER_AD_ID = "ca-app-pub-6160291948538914/9848688525"
    const val PROD_INTERSTITIAL_AD_ID = "ca-app-pub-6160291948538914/7222525180"
    const val PROD_NATIVE_ADVANCED_AD_ID = "ca-app-pub-6160291948538914/9692924972"
    const val PROD_REWARDED_AD_ID = "ca-app-pub-6160291948538914/7860968558"
    const val PROD_REWARDED_INTERSTITIAL_AD_ID = "ca-app-pub-6160291948538914/2604451640"

    // Official Google AdMob test unit IDs for safe debug testing
    private const val TEST_APP_OPEN_AD_ID = "ca-app-pub-3940256099942544/9257395921"
    private const val TEST_BANNER_AD_ID = "ca-app-pub-3940256099942544/6300978111"
    private const val TEST_INTERSTITIAL_AD_ID = "ca-app-pub-3940256099942544/1033173712"
    private const val TEST_NATIVE_AD_ID = "ca-app-pub-3940256099942544/2247696110"
    private const val TEST_REWARDED_AD_ID = "ca-app-pub-3940256099942544/5224354917"
    private const val TEST_REWARDED_INTERSTITIAL_AD_ID = "ca-app-pub-3940256099942544/5354046379"

    private val useTestIds: Boolean
        get() = BuildConfig.DEBUG

    val appOpenAdId: String
        get() = if (useTestIds) TEST_APP_OPEN_AD_ID else PROD_APP_OPEN_AD_ID

    val bannerAdId: String
        get() = if (useTestIds) TEST_BANNER_AD_ID else PROD_BANNER_AD_ID

    val interstitialAdId: String
        get() = if (useTestIds) TEST_INTERSTITIAL_AD_ID else PROD_INTERSTITIAL_AD_ID

    val nativeAdvancedAdId: String
        get() = if (useTestIds) TEST_NATIVE_AD_ID else PROD_NATIVE_ADVANCED_AD_ID

    val rewardedAdId: String
        get() = if (useTestIds) TEST_REWARDED_AD_ID else PROD_REWARDED_AD_ID

    val rewardedInterstitialAdId: String
        get() = if (useTestIds) TEST_REWARDED_INTERSTITIAL_AD_ID else PROD_REWARDED_INTERSTITIAL_AD_ID

    // Interstitial frequency cap (minimum natural breaks between ads)
    const val INTERSTITIAL_COOLDOWN_MS = 60_000L
    const val INTERSTITIAL_EVERY_N_RUNS = 2
}
