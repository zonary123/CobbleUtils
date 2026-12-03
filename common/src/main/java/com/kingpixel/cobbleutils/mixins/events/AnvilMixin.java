package com.kingpixel.cobbleutils.mixins.events;

import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.events.CobbleUtilsEvents;
import com.kingpixel.cobbleutils.events.models.EventItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin for Anvil output extraction (repair, rename, combine).
 */
@Mixin(AnvilScreenHandler.class)
public abstract class AnvilMixin {

  @Inject(method = "onTakeOutput", at = @At("HEAD"))
  private void onAnvilTakeOutput(PlayerEntity player, ItemStack stack, CallbackInfo ci) {
    try {
      if (CobbleUtilsEvents.ANVIL_EVENT.isEmpty()) return;
      if (!(player instanceof ServerPlayerEntity serverPlayer)) return;
      if (stack.isEmpty()) return;

      CobbleUtilsEvents.ANVIL_EVENT.emit(EventItemStack.builder()
        .player(serverPlayer)
        .itemStack(stack.copy())
        .build());
    } catch (Throwable e) {
      CobbleUtils.LOGGER_RAW.error("Error in AnvilMixin#onAnvilTakeOutput", e);
    }
  }
}
