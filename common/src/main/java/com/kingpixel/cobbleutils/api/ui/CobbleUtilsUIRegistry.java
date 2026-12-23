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

  public static void registerPokemonSelector(PokemonSelectorMenuProvider provider) {
    POKEMON_SELECTOR.set(provider);
  }

  public static void unregisterPokemonSelector() {
    POKEMON_SELECTOR.set(null);
  }

  public static boolean hasCustomPokemonSelector() {
    return POKEMON_SELECTOR.get() != null;
  }

  public static PokemonSelectorMenuProvider getPokemonSelector() {
    return POKEMON_SELECTOR.get();
  }

  // --- Confirm Menu ---

  public static void registerConfirmMenu(ConfirmMenuProvider provider) {
    CONFIRM_MENU.set(provider);
  }

  public static void unregisterConfirmMenu() {
    CONFIRM_MENU.set(null);
  }

  public static boolean hasCustomConfirmMenu() {
    return CONFIRM_MENU.get() != null;
  }

  public static ConfirmMenuProvider getConfirmMenu() {
    return CONFIRM_MENU.get();
  }

  // --- Rewards Preview Menu ---

  public static void registerRewardsPreview(RewardsPreviewMenuProvider provider) {
    REWARDS_PREVIEW.set(provider);
  }

  public static void unregisterRewardsPreview() {
    REWARDS_PREVIEW.set(null);
  }

  public static boolean hasCustomRewardsPreview() {
    return REWARDS_PREVIEW.get() != null;
  }

  public static RewardsPreviewMenuProvider getRewardsPreview() {
    return REWARDS_PREVIEW.get();
  }

  // --- Storage Menu ---

  public static void registerStorageMenu(StorageMenuProvider provider) {
    STORAGE_MENU.set(provider);
  }

  public static void unregisterStorageMenu() {
    STORAGE_MENU.set(null);
  }

  public static boolean hasCustomStorageMenu() {
    return STORAGE_MENU.get() != null;
  }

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
