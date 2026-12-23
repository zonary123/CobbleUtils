package com.kingpixel.cobbleutils.api.ui;

import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;
import java.util.function.Consumer;

/**
 * GooeyLibs-free request passed to a custom {@link RewardsPreviewMenuProvider}.
 *
 * @param player       the player viewing the reward pool
 * @param rewardId     identifier of the reward template, if configured
 * @param title        resolved menu title
 * @param rewardAmount number of rewards granted per roll for this player
 * @param giveAll      {@code true} if every eligible entry is granted instead of rolling weights
 * @param entries      immutable list of pre-computed reward entries
 * @param onClose      callback invoked when the player closes the preview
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
