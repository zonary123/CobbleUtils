package com.kingpixel.cobbleutils.api.ui;

import net.minecraft.item.ItemStack;

import java.util.UUID;

/**
 * Read-only view model representing an unclaimed reward stored in a player's storage inbox.
 */
public record StorageEntryView(
  UUID entryId,
  ItemStack displayStack,
  String displayName
) {
}
