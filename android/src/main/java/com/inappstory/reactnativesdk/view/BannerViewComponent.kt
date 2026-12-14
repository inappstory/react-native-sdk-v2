package com.inappstory.reactnativesdk.view


import com.inappstory.reactnativesdk.appearance.AppearanceManagerImpl
import com.inappstory.sdk.banners.BannerCarouselNavigationCallback
import com.inappstory.sdk.banners.BannerData
import com.inappstory.sdk.banners.BannerPlaceLoadCallback
import com.inappstory.sdk.banners.IBannerHideCallback
import com.inappstory.sdk.banners.ui.carousel.BannerCarousel
import android.annotation.SuppressLint
import com.facebook.react.bridge.Arguments
import com.facebook.react.uimanager.ThemedReactContext
import kotlin.math.roundToInt

@SuppressLint("ViewConstructor")
class BannerViewComponent(context: ThemedReactContext) : BannerPlaceComponent(context) {
    private val bannerCarousel: BannerCarousel = BannerCarousel(activityContext)

    // Store props until appearance is applied.
    var placeId: String? = null
    var shouldLoop: Boolean? = null
    var sideInset: Float? = null
    var leadingInset: Float? = null
    var trailingInset: Float? = null
    var interItemSpacing: Float? = null
    var cornerRadius: Float? = null
    private val placeState = BannerPlaceState()
    @Volatile private var generation = 0

    init {
        bannerCarousel.layoutParams = LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.WRAP_CONTENT
        )
        addView(bannerCarousel)
        registerCallbacks()
    }

    // Forward carousel callbacks to JS.
    private fun registerCallbacks() {
        bannerCarousel.navigationCallback(object : BannerCarouselNavigationCallback {
            override fun onPageScrolled(
                position: Int,
                total: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int, total: Int) {
                val payload = Arguments.createMap().apply { putInt("index", position) }
                emitEvent(id, "onScroll", payload)
            }
        })

    }

    private fun registerLoadCallback(currentGeneration: Int) {
        bannerCarousel.loadCallback(object : BannerPlaceLoadCallback() {
            override fun bannerPlaceLoaded(
                size: Int,
                bannerData: MutableList<BannerData>,
                widgetHeight: Int
            ) {
                val loadedBanners = bannerData.toList()
                post {
                    if (generation != currentGeneration) return@post
                    val count = if (size > 0 && loadedBanners.isNotEmpty()) size else 0
                    val hiddenBanner = placeState.update(loadedBanners)
                    emitPlaceLoaded(id, count, if (count == 0) 0 else widgetHeight)
                    hiddenBanner
                        ?.takeIf { isBannerFromPlace(it, placeId) }
                        ?.let { emitBannerHidden(id, it) }
                }
            }

            override fun loadError() {}

            override fun bannerLoaded(bannerId: Int, isFirst: Boolean) {}
            override fun bannerLoadError(bannerId: Int, isFirst: Boolean) {}
        })

        bannerCarousel.bannerHideCallback(object : IBannerHideCallback {
            override fun bannerIsHidden(bannerData: BannerData?, widgetHeight: Int) {
                post {
                    if (generation != currentGeneration) return@post
                    if (!isBannerFromPlace(bannerData, placeId)) return@post
                    val size = placeState.remove(bannerData) ?: return@post
                    emitPlaceLoaded(id, size, widgetHeight)
                    emitBannerHidden(id, bannerData)
                }
            }
        })
    }

    // Rebuild appearance and reload banners after props update.
    fun applyAppearanceAndLoad() {
        // Apply side spacing.
        val prevOffset = (leadingInset ?: sideInset)?.roundToInt()
        val nextOffset = (trailingInset ?: sideInset)?.roundToInt()

        val appearance = CustomBannerViewAppearance(
            prevBannerOffset = prevOffset,
            nextBannerOffset = nextOffset,
            bannersGap = interItemSpacing?.roundToInt(),
            cornerRadius = cornerRadius?.roundToInt(),
            loop = shouldLoop
        )

        val appearanceManager = AppearanceManagerImpl.getAppearanceManager()
        appearanceManager.csBannerCarouselInterface(appearance)
        bannerCarousel.setAppearanceManager(appearanceManager)

        generation++
        val currentGeneration = generation
        placeState.reset(placeId)
        registerLoadCallback(currentGeneration)
        bannerCarousel.setPlaceId(placeId)
        if (placeId != null) bannerCarousel.loadBanners()
    }

    override fun refresh() {
        generation++
        val currentGeneration = generation
        placeState.reset(placeId)
        registerLoadCallback(currentGeneration)
        bannerCarousel.loadBanners(true)
    }
    
    fun pause() {
        bannerCarousel.pauseAutoscroll()
    }

    fun resume() {
        bannerCarousel.resumeAutoscroll()
    }

    fun showNext() {
        bannerCarousel.showNext()
    }

    fun showPrevious() {
        bannerCarousel.showPrevious()
    }

    fun showBannerWith(index: Int) {
        bannerCarousel.showByIndex(index)
    }

    fun dispose() {
        generation++
        bannerCarousel.loadCallback(null)
        bannerCarousel.bannerHideCallback(null)
        placeState.reset(null)
    }
}
