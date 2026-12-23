package com.kingpixel.cobbleutils.api.ui;

import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.function.Consumer;

/**
 * GooeyLibs-free request passed to a custom {@link ConfirmMenuProvider}.
 */
public record ConfirmMenuRequest(
  ServerPlayerEntity player,
  String title,
  ItemStack displayStack,
  Consumer<ServerPlayerEntity> onConfirm,
  Consumer<ServerPlayerEntity> onCancel
) {
  /**
   * Confirms the pending action for the player.
   */
  public void confirm() {
    if (onConfirm != null && player != null) {
      onConfirm.accept(player);
    }
  }

  /**
   * Cancels or closes the confirmation dialog for the player.
   */
  public void cancel() {
    if (onCancel != null && player != null) {
      onCancel.accept(player);
    }
  }
}
