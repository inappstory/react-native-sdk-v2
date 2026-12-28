/** Calculates card layout geometry. */

/** Default cover radius in pixels. */
const DEFAULT_COVER_RADIUS = 10;

/** Thumbnail gutter in pixels. */
const THUMBNAIL_GUTTER = 2;

export type CardBorderOptions = {
  width: number;
  gap: number;
};

export type CardGeometryInput = {
  /** Rendered card height. */
  size: number;
  /** Card width-to-height ratio. */
  aspectRatio: number;
  /** Whether the card is circular. */
  isCircle: boolean;
  border: CardBorderOptions;
};

export type CardGeometry = {
  width: number;
  height: number;
  /** Cover width. */
  mediaWidth: number;
  mediaHeight: number;
  coverRadius: number;
  /** Border radius. */
  borderRadius: number;
};

export function getCardGeometry({
  size,
  aspectRatio,
  isCircle,
  border,
}: CardGeometryInput): CardGeometry {
  const width = size * aspectRatio;
  const inset = border.gap * 2 + border.width;
  const coverRadius = isCircle ? size : DEFAULT_COVER_RADIUS;

  return {
    width,
    height: size,
    mediaWidth: width - inset,
    mediaHeight: size - inset,
    coverRadius,
    borderRadius: coverRadius + border.gap,
  };
}

export type CardSidePaddingInput = {
  /** Whether the card is a thumbnail. */
  isThumbnail: boolean;
  isFirstItem: boolean;
  isLastItem: boolean;
  sidePadding: number;
};

export function getCardSidePadding({
  isThumbnail,
  isFirstItem,
  isLastItem,
  sidePadding,
}: CardSidePaddingInput): { paddingLeft: number; paddingRight: number } {
  if (isThumbnail) {
    return { paddingLeft: THUMBNAIL_GUTTER, paddingRight: THUMBNAIL_GUTTER };
  }
  // Apply left inset for a single first and last card.
  if (isFirstItem) return { paddingLeft: sidePadding, paddingRight: 0 };
  if (isLastItem) return { paddingLeft: 0, paddingRight: sidePadding };
  return { paddingLeft: 0, paddingRight: 0 };
}
