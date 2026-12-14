package com.inappstory.reactnativesdk.view

import com.inappstory.sdk.banners.BannerData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class BannerPlaceStateTest {
    @Test
    fun reportsOneBannerRemovedFromAnExistingPlace() {
        val state = BannerPlaceState()
        val first = BannerData(1, "place", "first")
        val second = BannerData(2, "place", "second")
        state.reset("place")

        assertNull(state.update(listOf(first, second)))
        assertSame(first, state.update(listOf(second)))
    }

    @Test
    fun ignoresContentReplacementAndReloads() {
        val state = BannerPlaceState()
        val first = BannerData(1, "place", "first")
        val second = BannerData(2, "place", "second")
        state.reset("place")
        state.update(listOf(first))

        assertNull(state.update(listOf(second)))

        state.reset("place")
        assertNull(state.update(listOf(second)))
    }

    @Test
    fun removesKnownBannerExactlyOnce() {
        val state = BannerPlaceState()
        val first = BannerData(1, "place", "first")
        val second = BannerData(2, "place", "second")
        state.reset("place")
        state.update(listOf(first, second))

        assertEquals(1, state.remove(first))
        assertNull(state.remove(first))
    }

    @Test
    fun ignoresHideCallbackAfterListUpdateObservedRemoval() {
        val state = BannerPlaceState()
        val first = BannerData(1, "place", "first")
        val second = BannerData(2, "place", "second")
        state.reset("place")
        state.update(listOf(first, second))

        assertSame(first, state.update(listOf(second)))
        assertNull(state.remove(first))
    }

    @Test
    fun doesNotReportOldBannerAfterPlaceChanges() {
        val state = BannerPlaceState()
        val first = BannerData(1, "old-place", "first")
        state.reset("old-place")
        state.update(listOf(first))

        state.reset("new-place")

        assertNull(state.update(listOf(first)))
        assertNull(state.update(emptyList()))
        assertNull(state.remove(first))
    }

    @Test
    fun matchesOnlyKnownPlaceData() {
        val banner = BannerData(1, "place", "payload")

        assertTrue(isBannerFromPlace(banner, "place"))
        assertFalse(isBannerFromPlace(banner, "other"))
        assertFalse(isBannerFromPlace(null, "place"))
    }
}
