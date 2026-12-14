import type { StyleProp, ViewStyle } from 'react-native';

import type { AppearanceManager } from '../../core/AppearanceManager';
import type { CardBorderOptions } from './cardGeometry';
import type { CardTitleOptions } from './StoryCellTitle';

/** Theme for one card state. */
export type CardStateOptions = {
  border?: CardBorderOptions & { color?: string };
  opacity?: number;
  mask?: { color?: string };
};

export type CardOptions = CardStateOptions & {
  height: number;
  gap?: number;
  aspectRatio?: number;
  variant?: 'circle' | 'quad' | 'rectangle';
  title: CardTitleOptions;
  opened?: CardStateOptions;
};

export type StoriesListAppearance = {
  card: CardOptions;
  favoriteCard?: { customStyles?: StyleProp<ViewStyle> };
  sidePadding: number;
  topPadding?: number;
  bottomPadding?: number;
};

/** Default border options. */
export const NO_BORDER = { width: 0, gap: 0, color: 'transparent' } as const;

/** Returns normalized list appearance options. */
export const getListAppearance = (
  appearanceManager: AppearanceManager
): StoriesListAppearance =>
  appearanceManager.storiesListOptions as StoriesListAppearance;

/** Returns the card theme for the story state. */
export const getCardState = (
  card: CardOptions,
  isOpened: boolean
): CardStateOptions => (isOpened && card.opened) || card;
