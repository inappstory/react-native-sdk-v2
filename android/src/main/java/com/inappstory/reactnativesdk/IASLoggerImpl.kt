package com.inappstory.reactnativesdk

import com.inappstory.sdk.InAppStoryManager

/** Bridges SDK logs to JS. */
class IASLoggerImpl(
  private val onLog: (level: String, message: String?) -> Unit
) : InAppStoryManager.IASLogger {
  override fun showELog(tag: String?, message: String?) = onLog("error", message)

  override fun showDLog(tag: String?, message: String?) = onLog("debug", message)
}
