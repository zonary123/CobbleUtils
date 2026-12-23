package com.kingpixel.cobbleutils.api.ui;

import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * Read-only view model representing a single Pokémon slot in a selector menu.
 * Pre-computed so external UI mods do not need to re-implement blacklist or lore formatting logic.
 *
 * @param slotIndex    zero-based index in the party or filtered PC list
 * @param pokemon      the underlying Cobblemon {@link Pokemon}, or {@code null} if empty
 * @param allowed      {@code true} if the player is permitted to select this Pokémon
 * @param displayStack pre-built icon {@link ItemStack} representing this slot
 * @param displayName  formatted display name for the slot
 * @param lore         immutable formatted lore lines for the slot
 */
public record PokemonSelectorSlot(
  int slotIndex,
  Pokemon pokemon,
  boolean allowed,
  ItemStack displayStack,
  String displayName,
  List<String> lore
) {
  public PokemonSelectorSlot {
    lore = lore == null ? List.of() : List.copyOf(lore);
  }
}
