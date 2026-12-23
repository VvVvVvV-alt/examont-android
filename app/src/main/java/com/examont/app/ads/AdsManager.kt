package com.examont.app.ads

import android.app.Activity
import android.content.Context
import com.examont.app.BuildConfig
import com.yandex.mobile.ads.common.AdError
import com.yandex.mobile.ads.common.AdRequest
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData
import com.yandex.mobile.ads.common.YandexAds
import com.yandex.mobile.ads.rewarded.Reward
import com.yandex.mobile.ads.rewarded.RewardedAd
import com.yandex.mobile.ads.rewarded.RewardedAdEventListener
import com.yandex.mobile.ads.rewarded.RewardedAdLoadListener
import com.yandex.mobile.ads.rewarded.RewardedAdLoader
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Реальная rewarded-реклама через Yandex Mobile Ads SDK (Рекламная сеть Яндекса, РСЯ).
 *
 * ID рекламного блока можно положить в `local.properties` (не коммитится):
 *   examont.yanRewardedUnitId=R-M-0000000-0
 * Если он не задан, используется официальный демо-блок Яндекса `demo-rewarded-yandex` —
 * такие ролики безопасно показывать при разработке (за них не начисляются деньги).
 *
 * Награда начисляется только в [RewardedAdEventListener.onRewarded] — то есть после того,
 * как пользователь реально досмотрел ролик. Если ролик не загрузился (нет сети, модерация
 * ещё не пройдена, инвентарь пуст), вызывается `onUnavailable`, и экран показывает
 * честно помеченный демо-макет, чтобы пользователь не остался без награды.
 */
@Singleton
class AdsManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var rewardedAdLoader: RewardedAdLoader? = null
    private var rewardedAd: RewardedAd? = null
    private var loading = false
    private var initialized = false

    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    /** Инициализация SDK и предзагрузка первого ролика. Вызывается из Application. */
    fun init() {
        if (initialized) return
        initialized = true
        runCatching {
            rewardedAdLoader = RewardedAdLoader(context)
            YandexAds.initialize(context) { load() }
        }.onFailure {
            _ready.value = false
        }
    }

    /** Загружает rewarded-ролик, если его ещё нет. */
    fun load() {
        if (rewardedAd != null || loading) return
        val loader = rewardedAdLoader ?: RewardedAdLoader(context).also { rewardedAdLoader = it }
        loading = true
        runCatching {
            val request = AdRequest.Builder(BuildConfig.YAN_REWARDED_UNIT_ID).build()
            loader.loadAd(request, object : RewardedAdLoadListener {
                override fun onAdLoaded(ad: RewardedAd) {
                    loading = false
                    rewardedAd = ad
                    _ready.value = true
                }

                override fun onAdFailedToLoad(error: AdRequestError) {
                    loading = false
                    rewardedAd = null
                    _ready.value = false
                }
            })
        }.onFailure {
            loading = false
            rewardedAd = null
            _ready.value = false
        }
    }

    /**
     * Показывает загруженный rewarded-ролик.
     * [onReward] вызывается только когда пользователь действительно досмотрел ролик
     * (SDK прислал onRewarded). В продакшене награду дополнительно подтверждает сервер.
     */
    fun show(
        activity: Activity,
        onReward: () -> Unit,
        onDismiss: () -> Unit,
        onUnavailable: () -> Unit
    ) {
        val ad = rewardedAd
        if (ad == null) {
            onUnavailable()
            load()
            return
        }
        rewardedAd = null
        _ready.value = false
        ad.setAdEventListener(object : RewardedAdEventListener {
            override fun onAdShown() = Unit

            override fun onAdFailedToShow(adError: AdError) {
                ad.setAdEventListener(null)
                load()
                onUnavailable()
            }

            override fun onAdDismissed() {
                ad.setAdEventListener(null)
                load()
                onDismiss()
            }

            override fun onAdClicked() = Unit

            override fun onAdImpression(impressionData: ImpressionData?) = Unit

            override fun onRewarded(reward: Reward) {
                onReward()
            }
        })
        runCatching {
            ad.show(activity)
        }.onFailure {
            ad.setAdEventListener(null)
            load()
            onUnavailable()
        }
    }
}
