package com.kingpixel.cobbleutils.api.ui;

import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;
import java.util.UUID;

/**
 * GooeyLibs-free request passed to a custom {@link StorageMenuProvider}.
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
