package com.kingpixel.cobbleutils.api.ui;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Thread-safe registry for CobbleUtils UI menu Service Provider Interfaces (SPIs).
 * Companion mods (e.g. Rotom Phone, custom graphical UIs, web panels) can register
 * custom providers independently. When no custom provider is registered for a given menu,
 * CobbleUtils transparently falls back to its built-in GooeyLibs implementation.
 */
public final class CobbleUtilsUIRegistry {

  private static final AtomicReference<PokemonSelectorMenuProvider> POKEMON_SELECTOR = new AtomicReference<>(null);
  private static final AtomicReference<ConfirmMenuProvider> CONFIRM_MENU = new AtomicReference<>(null);
  private static final AtomicReference<RewardsPreviewMenuProvider> REWARDS_PREVIEW = new AtomicReference<>(null);
  private static final AtomicReference<StorageMenuProvider> STORAGE_MENU = new AtomicReference<>(null);

  private CobbleUtilsUIRegistry() {
  }

  // --- Pokemon Selector (Party / PC) ---

  /**
   * Registers a custom Party/PC Pokémon selector provider. Passing {@code null} reverts to default.
   *
   * @param provider the custom provider, or {@code null} to clear
   */
  public static void registerPokemonSelector(PokemonSelectorMenuProvider provider) {
    POKEMON_SELECTOR.set(provider);
  }

  /**
   * Unregisters any custom Party/PC Pokémon selector provider, reverting to default GooeyLibs rendering.
   */
  public static void unregisterPokemonSelector() {
    POKEMON_SELECTOR.set(null);
  }

  /**
   * Checks whether a custom Party/PC Pokémon selector provider is currently registered.
   *
   * @return {@code true} if a custom provider is active
   */
  public static boolean hasCustomPokemonSelector() {
    return POKEMON_SELECTOR.get() != null;
  }

  /**
   * Returns the active custom Party/PC Pokémon selector provider, or {@code null} if using default.
   *
   * @return the registered provider, or {@code null}
   */
  public static PokemonSelectorMenuProvider getPokemonSelector() {
    return POKEMON_SELECTOR.get();
  }

  // --- Confirm Menu ---

  /**
   * Registers a custom confirmation dialog provider. Passing {@code null} reverts to default.
   *
   * @param provider the custom provider, or {@code null} to clear
   */
  public static void registerConfirmMenu(ConfirmMenuProvider provider) {
    CONFIRM_MENU.set(provider);
  }

  /**
   * Unregisters any custom confirmation dialog provider, reverting to default GooeyLibs rendering.
   */
  public static void unregisterConfirmMenu() {
    CONFIRM_MENU.set(null);
  }

  /**
   * Checks whether a custom confirmation dialog provider is currently registered.
   *
   * @return {@code true} if a custom provider is active
   */
  public static boolean hasCustomConfirmMenu() {
    return CONFIRM_MENU.get() != null;
  }

  /**
   * Returns the active custom confirmation dialog provider, or {@code null} if using default.
   *
   * @return the registered provider, or {@code null}
   */
  public static ConfirmMenuProvider getConfirmMenu() {
    return CONFIRM_MENU.get();
  }

  // --- Rewards Preview Menu ---

  /**
   * Registers a custom rewards/loot pool preview provider. Passing {@code null} reverts to default.
   *
   * @param provider the custom provider, or {@code null} to clear
   */
  public static void registerRewardsPreview(RewardsPreviewMenuProvider provider) {
    REWARDS_PREVIEW.set(provider);
  }

  /**
   * Unregisters any custom rewards/loot pool preview provider, reverting to default GooeyLibs rendering.
   */
  public static void unregisterRewardsPreview() {
    REWARDS_PREVIEW.set(null);
  }

  /**
   * Checks whether a custom rewards/loot pool preview provider is currently registered.
   *
   * @return {@code true} if a custom provider is active
   */
  public static boolean hasCustomRewardsPreview() {
    return REWARDS_PREVIEW.get() != null;
  }

  /**
   * Returns the active custom rewards/loot pool preview provider, or {@code null} if using default.
   *
   * @return the registered provider, or {@code null}
   */
  public static RewardsPreviewMenuProvider getRewardsPreview() {
    return REWARDS_PREVIEW.get();
  }

  // --- Storage Menu ---

  /**
   * Registers a custom pending-rewards storage menu provider. Passing {@code null} reverts to default.
   *
   * @param provider the custom provider, or {@code null} to clear
   */
  public static void registerStorageMenu(StorageMenuProvider provider) {
    STORAGE_MENU.set(provider);
  }

  /**
   * Unregisters any custom pending-rewards storage menu provider, reverting to default GooeyLibs rendering.
   */
  public static void unregisterStorageMenu() {
    STORAGE_MENU.set(null);
  }

  /**
   * Checks whether a custom pending-rewards storage menu provider is currently registered.
   *
   * @return {@code true} if a custom provider is active
   */
  public static boolean hasCustomStorageMenu() {
    return STORAGE_MENU.get() != null;
  }

  /**
   * Returns the active custom pending-rewards storage menu provider, or {@code null} if using default.
   *
   * @return the registered provider, or {@code null}
   */
  public static StorageMenuProvider getStorageMenu() {
    return STORAGE_MENU.get();
  }

  /**
   * Clears all registered custom menu providers, reverting every menu to default GooeyLibs rendering.
   */
  public static void clearAll() {
    POKEMON_SELECTOR.set(null);
    CONFIRM_MENU.set(null);
    REWARDS_PREVIEW.set(null);
    STORAGE_MENU.set(null);
  }
}
