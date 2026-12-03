package com.kingpixel.cobbleutils.mixins.events;

import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.events.CobbleUtilsEvents;
import com.kingpixel.cobbleutils.events.models.EventCureZombieVillager;
import net.minecraft.advancement.criterion.CuredZombieVillagerCriterion;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin for curing zombie villagers.
 */
@Mixin(CuredZombieVillagerCriterion.class)
public abstract class CureZombieVillagerMixin {

  @Inject(method = "trigger", at = @At("HEAD"))
  private void onCuredZombieVillager(ServerPlayerEntity player, ZombieEntity zombie, VillagerEntity villager, CallbackInfo ci) {
    try {
      if (CobbleUtilsEvents.CURE_ZOMBIE_VILLAGER_EVENT.isEmpty()) return;
      if (player == null || villager == null) return;

      CobbleUtilsEvents.CURE_ZOMBIE_VILLAGER_EVENT.emit(EventCureZombieVillager.builder()
        .player(player)
        .zombie(zombie)
        .villager(villager)
        .build());
    } catch (Throwable e) {
      CobbleUtils.LOGGER_RAW.error("Error in CureZombieVillagerMixin#onCuredZombieVillager", e);
    }
  }
}
