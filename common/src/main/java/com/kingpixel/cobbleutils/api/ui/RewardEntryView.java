package com.kingpixel.cobbleutils.api.ui;

import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * Read-only view model representing a single reward entry inside a loot pool preview.
 */
public record RewardEntryView(
  String permission,
  boolean hasPermission,
  double weight,
  double percentage,
  String displayName,
  List<String> lore,
  ItemStack icon
) {
  public RewardEntryView {
    lore = lore == null ? List.of() : List.copyOf(lore);
  }
}
