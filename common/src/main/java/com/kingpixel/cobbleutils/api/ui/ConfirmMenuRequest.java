package com.kingpixel.cobbleutils.api.ui;

import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.function.Consumer;

/**
 * GooeyLibs-free request passed to a custom {@link ConfirmMenuProvider}.
 *
 * @param player       the player viewing the confirmation prompt
 * @param title        resolved dialog title
 * @param displayStack preview {@link ItemStack} representing the action being confirmed
 * @param onConfirm    callback invoked when the player confirms
 * @param onCancel     callback invoked when the player cancels or closes the dialog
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
