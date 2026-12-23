package com.kingpixel.cobbleutils.api.ui;

/**
 * Service Provider Interface (SPI) for replacing CobbleUtils' loot/reward pool preview menus.
 */
@FunctionalInterface
public interface RewardsPreviewMenuProvider {
  /**
   * Opens a custom loot preview UI for the player described in {@code request}.
   *
   * @param request decoupled loot pool view models and close callback
   */
  void openRewardsPreview(RewardsPreviewRequest request);
}
