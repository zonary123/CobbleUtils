package com.kingpixel.cobbleutils.Model.conditions;

import lombok.*;
import net.minecraft.server.network.ServerPlayerEntity;

@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@ToString(callSuper = true)
@Builder
@Data
public class HeightCondition extends Condition {
  public static final String TYPE = "HEIGHT";
  @Builder.Default
  private int minHeight = 0;
  @Builder.Default
  private int maxHeight = 256;

  @Override
  public String getType() {
    return TYPE;
  }

  @Override
  public boolean check(ServerPlayerEntity player) {
    int y = player.getBlockPos().getY();
    return y >= minHeight && y <= maxHeight;
  }


}
