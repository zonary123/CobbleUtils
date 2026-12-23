package com.kingpixel.cobbleutils.api.ui;

import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;
import java.util.function.Consumer;

/**
 * GooeyLibs-free request passed to a custom {@link RewardsPreviewMenuProvider}.
 */
public record RewardsPreviewRequest(
  ServerPlayerEntity player,
  String rewardId,
  String title,
  int rewardAmount,
  boolean giveAll,
  List<RewardEntryView> entries,
  Consumer<ServerPlayerEntity> onClose
) {
  public RewardsPreviewRequest {
    entries = entries == null ? List.of() : List.copyOf(entries);
  }

  /**
   * Notifies the caller that the player closed the preview menu.
   */
  public void close() {
    if (onClose != null && player != null) {
      onClose.accept(player);
    }
  }
}
