package com.kingpixel.cobbleutils.api.ui;

import net.minecraft.item.ItemStack;

import java.util.UUID;

/**
 * Read-only view model representing an unclaimed reward stored in a player's storage inbox.
 *
 * @param entryId      unique identifier of this storage entry
 * @param displayStack icon {@link ItemStack} representing the stored reward
 * @param displayName  plain display name extracted from {@code displayStack}
 */
public record StorageEntryView(
  UUID entryId,
  ItemStack displayStack,
  String displayName
) {
}
