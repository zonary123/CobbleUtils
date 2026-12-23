package com.kingpixel.cobbleutils.api.ui;

/**
 * Service Provider Interface (SPI) for replacing CobbleUtils' Party / PC Pokémon selector menus.
 */
@FunctionalInterface
public interface PokemonSelectorMenuProvider {
  /**
   * Opens a custom Party/PC selector UI for the player described in {@code request}.
   *
   * @param request decoupled selector data and callbacks
   */
  void openSelector(PokemonSelectorRequest request);
}
