package com.kingpixel.cobbleutils.api.ui;

import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * Read-only view model representing a single reward entry inside a loot pool preview.
 *
 * @param permission    permission node gating this reward tier
 * @param hasPermission {@code true} if the viewing player meets {@code permission}
 * @param weight        effective weight used in roll calculation ({@code 0.0} if locked)
 * @param percentage    calculated drop probability in the range {@code [0, 100]}
 * @param displayName   formatted reward display name
 * @param lore          immutable formatted lore lines describing the reward and chance
 * @param icon          display {@link ItemStack} for the reward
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
