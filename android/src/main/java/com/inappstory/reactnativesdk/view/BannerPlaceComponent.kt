package com.inappstory.reactnativesdk.view

import android.os.Looper
import android.util.TypedValue
import android.widget.LinearLayout
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.WritableMap
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.events.RCTEventEmitter
import com.inappstory.sdk.banners.BannerData

internal class BannerPlaceState {
    private var banners: LinkedHashMap<Int, BannerData> = linkedMapOf()
    private var placeId: String? = null

    @Synchronized
    fun update(next: List<BannerData>): BannerData? {
        if (next.any { it.bannerPlace() != placeId }) return null
        val previous = banners
        banners = next.associateByTo(linkedMapOf()) { it.id() }
        if (previous.size != next.size + 1) return null

        return previous.values.singleOrNull { it.id() !in banners }
    }

    @Synchronized
    fun remove(bannerData: BannerData?): Int? {
        val banner = bannerData ?: return null
        if (banner.bannerPlace() != placeId) return null
        banners.remove(banner.id()) ?: return null
        return banners.size
    }

    @Synchronized
    fun reset(placeId: String?) {
        this.placeId = placeId
        banners.clear()
    }
}

internal fun isBannerFromPlace(bannerData: BannerData?, placeId: String?): Boolean =
    bannerData != null && bannerData.bannerPlace() == placeId

abstract class BannerPlaceComponent(context: ThemedReactContext) : LinearLayout(context) {
    protected val rContext: ThemedReactContext = context
    protected val activityContext = checkNotNull(context.currentActivity) {
        "An Activity is required to create a banner view"
    }

    // Remeasure the native child after layout.
    private val measureAndLayout = Runnable {
        measure(
            MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY)
        )
        layout(left, top, right, bottom)
    }

    override fun requestLayout() {
        super.requestLayout()
        post(measureAndLayout)
    }

    protected fun emitPlaceLoaded(viewId: Int, size: Int, widgetHeightPx: Int) {
        val heightDp = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_PX,
            widgetHeightPx.toFloat(),
            resources.displayMetrics
        ) / resources.displayMetrics.density
        val payload = Arguments.createMap().apply {
            putInt("size", size)
            putDouble("widgetHeight", heightDp.toDouble())
        }
        emitEvent(viewId, "onPlaceLoaded", payload)
    }

    protected fun emitBannerHidden(viewId: Int, bannerData: BannerData?) {
        val payload = Arguments.createMap()
        if (bannerData == null) {
            payload.putNull("bannerData")
        } else {
            payload.putMap(
                "bannerData",
                Arguments.createMap().apply {
                    putInt("id", bannerData.id())
                    putString("bannerPlace", bannerData.bannerPlace())
                    putString("payload", bannerData.payload())
                    putMap(
                        "extraFields",
                        Arguments.createMap().apply {
                            bannerData.extraFields().forEach { (key, value) ->
                                putString(key, value)
                            }
                        }
                    )
                }
            )
        }
        emitEvent(viewId, "onBannerHide", payload)
    }

    protected fun emitEvent(viewId: Int, eventName: String, payload: WritableMap) {
        // Send SDK callbacks on the UI thread.
        val emit = Runnable {
            rContext.getJSModule(RCTEventEmitter::class.java)
                .receiveEvent(viewId, eventName, payload)
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            emit.run()
        } else {
            post(emit)
        }
    }

    abstract fun refresh()
}
