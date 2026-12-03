package com.kingpixel.cobbleutils.events.models;

import lombok.Builder;
import lombok.Data;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

@Data
@Builder
public class EventTargetHit {
  private ServerPlayerEntity player;
  private Entity projectile;
  private Vec3d hitPos;
  private int signalStrength;
}
