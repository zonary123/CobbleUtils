package com.kingpixel.cobbleutils.mixins.events;

import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.events.CobbleUtilsEvents;
import com.kingpixel.cobbleutils.events.models.EventTargetHit;
import net.minecraft.advancement.criterion.TargetHitCriterion;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin for projectile target hits.
 */
@Mixin(TargetHitCriterion.class)
public abstract class TargetHitMixin {

  @Inject(method = "trigger", at = @At("HEAD"))
  private void onTargetHit(ServerPlayerEntity player, Entity projectile, Vec3d hitPos, int signalStrength, CallbackInfo ci) {
    try {
      if (CobbleUtilsEvents.TARGET_HIT_EVENT.isEmpty()) return;
      if (player == null) return;

      CobbleUtilsEvents.TARGET_HIT_EVENT.emit(EventTargetHit.builder()
        .player(player)
        .projectile(projectile)
        .hitPos(hitPos)
        .signalStrength(signalStrength)
        .build());
    } catch (Throwable e) {
      CobbleUtils.LOGGER_RAW.error("Error in TargetHitMixin#onTargetHit", e);
    }
  }
}
