package com.kingpixel.cobbleutils.api.ui;

/**
 * Service Provider Interface (SPI) for replacing CobbleUtils' pending rewards storage menu.
 */
@FunctionalInterface
public interface StorageMenuProvider {
  /**
   * Opens a custom storage inbox UI for the viewer described in {@code request}.
   *
   * @param request decoupled storage view models and context
   */
  void openStorage(StorageMenuRequest request);
}
