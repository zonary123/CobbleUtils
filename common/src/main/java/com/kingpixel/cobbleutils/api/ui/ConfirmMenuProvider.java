package com.kingpixel.cobbleutils.api.ui;

/**
 * Service Provider Interface (SPI) for replacing CobbleUtils' confirmation dialogs.
 */
@FunctionalInterface
public interface ConfirmMenuProvider {
  /**
   * Opens a custom confirmation dialog for the player described in {@code request}.
   *
   * @param request decoupled confirmation data and callbacks
   */
  void openConfirm(ConfirmMenuRequest request);
}
