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
import java.lang.ref.WeakReference
import java.util.UUID
import kotlin.math.roundToInt

@SuppressLint("ViewConstructor")
class BannerViewComponent internal constructor(
    context: ThemedReactContext,
    private val bannerCarousel: BannerCarousel =
        BannerCarousel(checkNotNull(context.currentActivity) {
            "An Activity is required to create a banner view"
        })
) : BannerPlaceComponent(context) {

    // Store props until appearance is applied.
    var placeId: String? = null
    var shouldLoop: Boolean? = null
    var sideInset: Float? = null
    var leadingInset: Float? = null
    var trailingInset: Float? = null
    var interItemSpacing: Float? = null
    var cornerRadius: Float? = null
    private var boundPlaceId: String? = null
    private val placeState = BannerPlaceState()
    @Volatile private var disposed = false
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
        val owner = WeakReference(this)
        bannerCarousel.navigationCallback(object : BannerCarouselNavigationCallback {
            override fun onPageScrolled(
                position: Int,
                total: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int, total: Int) {
                val host = owner.get() ?: return
                if (host.disposed) return
                val payload = Arguments.createMap().apply { putInt("index", position) }
                host.emitEvent(host.id, "onScroll", payload)
            }
        })

    }

    private fun registerLoadCallback(currentGeneration: Int) {
        val owner = WeakReference(this)
        bannerCarousel.loadCallback(object : BannerPlaceLoadCallback() {
            override fun bannerPlaceLoaded(
                size: Int,
                bannerData: MutableList<BannerData>,
                widgetHeight: Int
            ) {
                val host = owner.get() ?: return
                if (host.disposed) return
                val loadedBanners = bannerData.toList()
                host.post {
                    if (host.disposed || host.generation != currentGeneration) return@post
                    val count = if (size > 0 && loadedBanners.isNotEmpty()) size else 0
                    val hiddenBanner = host.placeState.update(loadedBanners)
                    host.emitPlaceLoaded(host.id, count, if (count == 0) 0 else widgetHeight)
                    hiddenBanner
                        ?.takeIf { isBannerFromPlace(it, host.placeId) }
                        ?.let { host.emitBannerHidden(host.id, it) }
                }
            }

            override fun loadError() {}

            override fun bannerLoaded(bannerId: Int, isFirst: Boolean) {}
            override fun bannerLoadError(bannerId: Int, isFirst: Boolean) {}
        })

        bannerCarousel.bannerHideCallback(object : IBannerHideCallback {
            override fun bannerIsHidden(bannerData: BannerData?, widgetHeight: Int) {
                val host = owner.get() ?: return
                if (host.disposed) return
                host.post {
                    if (host.disposed || host.generation != currentGeneration) return@post
                    if (!isBannerFromPlace(bannerData, host.placeId)) return@post
                    val size = host.placeState.remove(bannerData) ?: return@post
                    host.emitPlaceLoaded(host.id, size, widgetHeight)
                    host.emitBannerHidden(host.id, bannerData)
                }
            }
        })
    }

    // Rebuild appearance and reload banners after props update.
    fun applyAppearanceAndLoad() {
        if (disposed) return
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
        if (boundPlaceId != placeId) unbindPlace()
        bannerCarousel.setPlaceId(placeId)
        boundPlaceId = placeId
        if (placeId != null) bannerCarousel.loadBanners()
    }

    override fun refresh() {
        if (disposed) return
        generation++
        val currentGeneration = generation
        placeState.reset(placeId)
        registerLoadCallback(currentGeneration)
        bannerCarousel.loadBanners(true)
    }

    fun pause() {
        if (!disposed) bannerCarousel.pauseAutoscroll()
    }

    fun resume() {
        if (!disposed) bannerCarousel.resumeAutoscroll()
    }

    fun showNext() {
        if (!disposed) bannerCarousel.showNext()
    }

    fun showPrevious() {
        if (!disposed) bannerCarousel.showPrevious()
    }

    fun showBannerWith(index: Int) {
        if (!disposed) bannerCarousel.showByIndex(index)
    }

    private fun unbindPlace() {
        bannerCarousel.setPlaceId(null)
        bannerCarousel.uniqueId(UUID.randomUUID().toString())
        boundPlaceId = null
    }

    fun dispose() {
        if (disposed) return
        disposed = true
        generation++
        bannerCarousel.pauseAutoscroll()
        bannerCarousel.navigationCallback(null)
        bannerCarousel.bannerHideCallback(null)
        placeState.reset(null)
        unbindPlace()
    }
}
