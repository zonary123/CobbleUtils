package com.kingpixel.cobbleutils.mixins.events;

import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.events.CobbleUtilsEvents;
import com.kingpixel.cobbleutils.events.models.EventItemStack;
import net.minecraft.advancement.criterion.UsedTotemCriterion;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin for Totem of Undying activation.
 */
@Mixin(UsedTotemCriterion.class)
public abstract class TotemMixin {

  @Inject(method = "trigger", at = @At("HEAD"))
  private void onUsedTotem(ServerPlayerEntity player, ItemStack item, CallbackInfo ci) {
    try {
      if (CobbleUtilsEvents.TOTEM_USE_EVENT.isEmpty()) return;
      if (player == null || item.isEmpty()) return;

      CobbleUtilsEvents.TOTEM_USE_EVENT.emit(EventItemStack.builder()
        .player(player)
        .itemStack(item.copy())
        .build());
    } catch (Throwable e) {
      CobbleUtils.LOGGER_RAW.error("Error in TotemMixin#onUsedTotem", e);
    }
  }
}
