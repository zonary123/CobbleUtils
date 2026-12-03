package com.kingpixel.cobbleutils.mixins.events;

import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.events.CobbleUtilsEvents;
import com.kingpixel.cobbleutils.events.models.EventBeacon;
import net.minecraft.advancement.criterion.ConstructBeaconCriterion;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin for constructing / activating beacons.
 */
@Mixin(ConstructBeaconCriterion.class)
public abstract class BeaconMixin {

  @Inject(method = "trigger", at = @At("HEAD"))
  private void onConstructBeacon(ServerPlayerEntity player, int level, CallbackInfo ci) {
    try {
      if (CobbleUtilsEvents.BEACON_EVENT.isEmpty()) return;
      if (player == null) return;

      CobbleUtilsEvents.BEACON_EVENT.emit(EventBeacon.builder()
        .player(player)
        .level(level)
        .build());
    } catch (Throwable e) {
      CobbleUtils.LOGGER_RAW.error("Error in BeaconMixin#onConstructBeacon", e);
    }
  }
}
