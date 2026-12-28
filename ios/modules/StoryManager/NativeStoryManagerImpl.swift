import Foundation
@_spi(QAApp) import InAppStorySDK
@_spi(IAS_API) import InAppStorySDK
import React

@objc(NativeStoryManagerImpl)
public class NativeStoryManagerImpl: NSObject {
  @objc var _userID: String = ""
  @objc var _userIdSign: String? = nil
  @objc var _lang: String = ""
  var _anonymous: Bool = false
  @objc private var goodsCache: [GoodObject] = []

  var storiesAPIs: [String: StoryListAPI] = [:]
  var favoriteStoriesAPI = StoryListAPI(isFavorite: true)
  var lastFavoriteIDs: Set<String>?
  var cancellationTokenMap: [String: CancellationToken] = [:]
  var iamContainerView: IAMContainerView?

  @objc public static let shared = NativeStoryManagerImpl()

  override init() {
    super.init()
  }

  @objc public func initWith(
    _ apiKey: String,
    userID: String,
    userIdSign: String?,
    sandbox: Bool,
    cacheSize: String?,
    anonymous: Bool,
    tags: [String],
    resolve: @escaping RCTPromiseResolveBlock,
    rejecter reject: @escaping RCTPromiseRejectBlock
  ) {
    DispatchQueue.main.async {
      // Apply the logging state.
      NativeSystemEventsImpl.shared.applyLogging()
      // Enable card gradients.
      InAppStory.shared.cellGradientEnabled = true
      // Set the unread card border color.
      InAppStory.shared.cellBorderColor = UIColor.blue
      // Apply panel settings.
      InAppStory.shared.panelSettings = NativeAppearanceManagerImpl.shared.panelSettings
      // Set the reader presentation style.
      InAppStory.shared.presentationStyle = .zoom

      InAppStoryAPI.shared.plaform = ExternalPlatforms.reactNative

      InAppStory.shared.sandBox = sandbox
      self._userID = userID
      self._userIdSign = userIdSign
      self._anonymous = anonymous
      InAppStory.shared.initWith(
        serviceKey: apiKey,
        settings: Settings(
          userID: userID,
          sign: userIdSign,
          anonymous: anonymous,
          tags: tags
        )
      )

      resolve(nil)
    }
  }
}
