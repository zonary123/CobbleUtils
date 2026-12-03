package com.kingpixel.cobbleutils.events.models;

import lombok.Builder;
import lombok.Data;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

@Data
@Builder
public class EventCureZombieVillager {
  private ServerPlayerEntity player;
  private ZombieEntity zombie;
  private VillagerEntity villager;
}
