package com.kingpixel.cobbleutils.api.ui;

import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;
import java.util.UUID;

/**
 * GooeyLibs-free request passed to a custom {@link StorageMenuProvider}.
 *
 * @param viewer     the player currently viewing the storage inbox
 * @param targetUUID the UUID of the storage owner
 * @param owner      {@code true} if {@code viewer} owns this storage and may claim rewards
 * @param title      resolved menu title
 * @param entries    immutable list of pending reward entries
 */
public record StorageMenuRequest(
  ServerPlayerEntity viewer,
  UUID targetUUID,
  boolean owner,
  String title,
  List<StorageEntryView> entries
) {
  public StorageMenuRequest {
    entries = entries == null ? List.of() : List.copyOf(entries);
  }
}
