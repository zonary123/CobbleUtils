package com.kingpixel.cobbleutils.api.ui;

import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * Read-only view model representing a single Pokémon slot in a selector menu.
 * Pre-computed so external UI mods do not need to re-implement blacklist or lore formatting logic.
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
