import Foundation
@_spi(QAApp) import InAppStorySDK
@_spi(IAS_API) import InAppStorySDK
import React
import UIKit

@objc(NativeAppearanceManagerImpl)
public class NativeAppearanceManagerImpl: NSObject {

  @objc private var _hasLike: Bool = true
  @objc private var _hasDislike: Bool = true
  @objc private var _hasFavorites: Bool = true
  @objc private var _hasShare: Bool = true

  @objc public static let shared = NativeAppearanceManagerImpl()

  override init() {
    super.init()
  }

  private final class NativeLoadingPlaceholder: UIView, PlaceholderProtocol {
    private let indicator: UIActivityIndicatorView
    private var containerConstraints: [NSLayoutConstraint] = []

    var isAnimate: Bool { indicator.isAnimating }

    init(backgroundColor: UIColor, indicatorColor: UIColor?) {
      indicator = UIActivityIndicatorView(style: .large)
      super.init(frame: .zero)
      self.backgroundColor = backgroundColor
      if let indicatorColor {
        indicator.color = indicatorColor
      }
      indicator.translatesAutoresizingMaskIntoConstraints = false
      addSubview(indicator)
      NSLayoutConstraint.activate([
        indicator.centerXAnchor.constraint(equalTo: centerXAnchor),
        indicator.centerYAnchor.constraint(equalTo: centerYAnchor),
      ])
    }

    required init?(coder: NSCoder) {
      fatalError("init(coder:) has not been implemented")
    }

    override func didMoveToSuperview() {
      super.didMoveToSuperview()
      NSLayoutConstraint.deactivate(containerConstraints)
      containerConstraints = []
      guard let superview else { return }
      frame = superview.bounds
      translatesAutoresizingMaskIntoConstraints = false
      containerConstraints = [
        leadingAnchor.constraint(equalTo: superview.leadingAnchor),
        trailingAnchor.constraint(equalTo: superview.trailingAnchor),
        topAnchor.constraint(equalTo: superview.topAnchor),
        bottomAnchor.constraint(equalTo: superview.bottomAnchor),
      ]
      NSLayoutConstraint.activate(containerConstraints)
      setNeedsUpdateConstraints()
    }

    override func updateConstraints() {
      // Preserve placeholder constraints.
      NSLayoutConstraint.deactivate(constraints.filter {
        $0.firstItem === self && $0.secondItem == nil
          && ($0.firstAttribute == .width || $0.firstAttribute == .height)
      })
      super.updateConstraints()
    }

    func start() {
      indicator.startAnimating()
    }

    func stop() {
      indicator.stopAnimating()
    }
  }

  public var panelSettings: PanelSettings {
    PanelSettings(
      like: self._hasLike,
      favorites: self._hasFavorites,
      share: self._hasShare
    )
  }

  @objc public func setHasLike(_ value: Bool) {
    _hasLike = value
    InAppStory.shared.panelSettings = panelSettings
  }

  @objc public func setHasFavorites(_ value: Bool) {
    _hasFavorites = value
    InAppStory.shared.panelSettings = panelSettings
  }

  @objc public func setHasShare(_ value: Bool) {
    _hasShare = value
    InAppStory.shared.panelSettings = panelSettings
  }

  @objc public func setTimerGradientEnable(_ value: Bool) {
    DispatchQueue.main.async {
      InAppStory.shared.timerGradientEnable = value
    }
  }

  @objc public func setSwipeToClose(_ value: Bool) {
    DispatchQueue.main.async {
      InAppStory.shared.swipeToClose = value
    }
  }

  @objc public func setOverScrollToClose(_ value: Bool) {
    DispatchQueue.main.async {
      InAppStory.shared.overScrollToClose = value
    }
  }
  @objc public func setReaderBackgroundColor(_ value: String) {
    DispatchQueue.main.async {
      InAppStory.shared.readerBackgroundColor = UIColor(hex: value)!
    }
  }

  @objc public func setReaderCornerRadius(_ value: Double) {
    DispatchQueue.main.async {
      InAppStory.shared.readerCornerRadius = CGFloat(value)
    }
  }

  @objc public func setCoverQuality(_ value: String) {
    DispatchQueue.main.async {
      switch value {
      case "medium":
        InAppStory.shared.coverQuality = .medium
      case "high":
        InAppStory.shared.coverQuality = .high
      default:
        InAppStory.shared.coverQuality = .medium
      }
    }
  }

  @objc public func setPresentationStyle(_ value: String) {
    DispatchQueue.main.async {
      switch value {
      case "zoom":
        InAppStory.shared.presentationStyle = .zoom
      case "modal":
        InAppStory.shared.presentationStyle = .modal
      case "fade":
        InAppStory.shared.presentationStyle = .crossDissolve
      default:
        NSLog("WARNING: unknown presentationStyle \(value)")
      }
    }
  }

  @objc public func setScrollStyle(_ value: String) {
    DispatchQueue.main.async {
      switch value {
      case "cover":
        InAppStory.shared.scrollStyle = .cover
      case "flat":
        InAppStory.shared.scrollStyle = .flat
      case "cube":
        InAppStory.shared.scrollStyle = .cube
      case "depth":
        InAppStory.shared.scrollStyle = .depth
      default:
        InAppStory.shared.scrollStyle = .cover
      }
    }
  }

  @objc public func setCloseButtonPosition(_ value: String) {
    DispatchQueue.main.async {
      switch value {
      case "bottomLeft":
        InAppStory.shared.closeButtonPosition = .leadingBottom
      case "bottomRight":
        InAppStory.shared.closeButtonPosition = .trailingBottom
      case "left":
        InAppStory.shared.closeButtonPosition = .leading
      case "right":
        InAppStory.shared.closeButtonPosition = .trailing
      default:
        InAppStory.shared.closeButtonPosition = .trailing
      }
    }
  }

   @objc public func setLikeImage(_ image: String, selected selectedImage: String) {
     InAppStory.shared.likeImage = UIImage(named: image)!
     InAppStory.shared.likeSelectedImage = UIImage(named: selectedImage)!
   }

   @objc public func setDislikeImage(_ image: String, selected selectedImage: String) {
     InAppStory.shared.dislikeImage = UIImage(named: image)!
     InAppStory.shared.dislikeSelectedImage = UIImage(named: selectedImage)!
   }

   @objc public func setFavoriteImage(_ image: String, selected selectedImage: String) {
     InAppStory.shared.favoriteImage = UIImage(named: image)!
     InAppStory.shared.favoriteSelectedImag = UIImage(named: selectedImage)!
   }

   @objc public func setShareImage(_ image: String, selected selectedImage: String) {
     InAppStory.shared.shareImage = UIImage(named: image)!
     InAppStory.shared.shareSelectedImage = UIImage(named: selectedImage)!
   }

   @objc public func setSoundImage(_ image: String, selected selectedImage: String) {
     InAppStory.shared.soundImage = UIImage(named: image)!
     InAppStory.shared.soundSelectedImage = UIImage(named: selectedImage)!
   }

   @objc public func setCloseReaderImage(_ image: String) {
     InAppStory.shared.closeReaderImage = UIImage(named: image)!
   }

   @objc public func setRefreshImage(_ image: String) {
     InAppStory.shared.refreshImage = UIImage(named: image)!
   }

   @objc public func setRefreshGoodsImage(_ image: String) {
     InAppStory.shared.refreshImage = UIImage(named: image)!
   }

   @objc public func setCloseGoodsImage(_ image: String) {
     InAppStory.shared.goodsCloseImage = UIImage(named: image)!
   }

   @objc public func setLoadingPlaceholders(_ options: NSDictionary) {
     DispatchQueue.main.async {
       InAppStory.shared.placeholderView = self.makeLoadingPlaceholder(options["storyReader"])
       InAppStory.shared.placeholderIAMView = self.makeLoadingPlaceholder(options["iam"])
       InAppStory.shared.placeholderBannerView = self.makeLoadingPlaceholder(options["banners"])
     }
   }

   private func makeLoadingPlaceholder(_ value: Any?) -> (any PlaceholderProtocol)? {
     guard let options = value as? NSDictionary else { return nil }
     return NativeLoadingPlaceholder(
       backgroundColor: placeholderColor(options["backgroundColor"]) ?? .clear,
       indicatorColor: placeholderColor(options["indicatorColor"])
     )
   }

   private func placeholderColor(_ value: Any?) -> UIColor? {
     guard let value = value as? String,
       value.range(of: "^#[\\da-fA-F]{6}$", options: .regularExpression) != nil
     else {
       return nil
     }
     let hex = String(value.dropFirst())
     guard let color = UInt32(hex, radix: 16) else { return nil }
     return UIColor(
       red: CGFloat((color >> 16) & 0xFF) / 255,
       green: CGFloat((color >> 8) & 0xFF) / 255,
       blue: CGFloat(color & 0xFF) / 255,
       alpha: 1
     )
   }

}
