package com.inappstory.reactnativesdk.view

import android.app.Activity
import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.facebook.react.bridge.BridgeReactContext
import com.facebook.react.uimanager.ThemedReactContext
import com.inappstory.sdk.banners.ui.carousel.BannerCarousel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith

internal fun bannerTestReactContext(context: Context): ThemedReactContext {
    val activity = object : Activity() {
        init {
            attachBaseContext(context)
        }
    }
    val bridge = BridgeReactContext(context)
    bridge.onHostResume(activity)
    return ThemedReactContext(bridge, activity, null, -1)
}

private class RecordingBannerCarousel(context: Context) : BannerCarousel(context) {
    val lifecycleCalls = mutableListOf<String>()

    override fun setPlaceId(placeId: String?) {
        lifecycleCalls.add("place:$placeId")
        super.setPlaceId(placeId)
    }

    override fun uniqueId(uniqueId: String) {
        lifecycleCalls.add("uniqueId")
        super.uniqueId(uniqueId)
    }
}

@RunWith(AndroidJUnit4::class)
class BannerActivityContextTest {
    @Test
    fun disposesCarouselWithoutCrashing() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val reactContext = bannerTestReactContext(context)
            val sdkCarousel = RecordingBannerCarousel(checkNotNull(reactContext.currentActivity))
            val carousel = BannerViewComponent(reactContext, sdkCarousel)

            carousel.placeId = "test-place"
            carousel.applyAppearanceAndLoad()
            val boundPlaceCalls = listOf("place:null", "uniqueId", "place:test-place")
            assertEquals(boundPlaceCalls, sdkCarousel.lifecycleCalls)

            carousel.dispose()
            assertEquals(boundPlaceCalls + listOf("place:null", "uniqueId"), sdkCarousel.lifecycleCalls)
            carousel.dispose()
            assertEquals(boundPlaceCalls + listOf("place:null", "uniqueId"), sdkCarousel.lifecycleCalls)
        }
    }

    @Test
    fun createsSdkWidgetsWithTheCurrentActivity() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val reactContext = bannerTestReactContext(context)
            val activity = checkNotNull(reactContext.currentActivity)

            val carousel = BannerViewComponent(reactContext)
            val list = BannerListViewComponent(reactContext)
            val grid = BannerGridViewComponent(reactContext)
            try {
                assertSame(reactContext, carousel.context)
                assertSame(activity, carousel.getChildAt(0).context)
                assertSame(activity, list.getChildAt(0).context)
                assertSame(activity, (grid.getChildAt(0) as BannerGridContentLayout).getChildAt(0).context)
            } finally {
                carousel.dispose()
                list.dispose()
                grid.dispose()
            }
        }
    }

    @Test
    fun rejectsBannerCreationWithoutAnActivity() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val reactContext = ThemedReactContext(BridgeReactContext(context), context, null, -1)
            val error = assertThrows(IllegalStateException::class.java) {
                BannerViewComponent(reactContext)
            }
            assertEquals("An Activity is required to create a banner view", error.message)
        }
    }
}
