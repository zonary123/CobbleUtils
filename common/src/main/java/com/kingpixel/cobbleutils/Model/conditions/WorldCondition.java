package com.kingpixel.cobbleutils.Model.conditions;

import lombok.*;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@ToString(callSuper = true)
@Builder
@Data
public class WorldCondition extends Condition {
  public static final String TYPE = "WORLD";
  @Builder.Default
  private Set<String> worlds = Set.of("minecraft:overworld");

  @Override
  public String getType() {
    return TYPE;
  }

  @Override
  public boolean check(ServerPlayerEntity player) {
    String world = player.getWorld().getRegistryKey().getValue().toString();
    return worlds.contains(world);
  }


}
