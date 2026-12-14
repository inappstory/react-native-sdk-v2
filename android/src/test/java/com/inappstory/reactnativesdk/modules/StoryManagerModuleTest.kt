package com.inappstory.reactnativesdk.modules

import org.junit.Assert.assertEquals
import org.junit.Test

class StoryManagerModuleTest {
  @Test
  fun keepsIamAliasInOpenSettings() {
    val settings =
      buildInAppMessageOpenSettingsById("welcome_offer", onlyPreloaded = true)

    assertEquals("welcome_offer", settings.id())
  }
}
