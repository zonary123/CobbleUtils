package com.kingpixel.cobbleutils.Model.conditions;

import com.kingpixel.cobbleutils.CobbleUtils;
import lombok.*;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@ToString(callSuper = true)
@Builder
@Data
public class ServerCondition extends Condition {
  public static final String TYPE = "SERVER";
  @Builder.Default
  private Set<String> servers = Set.of("lunarclient");

  @Override
  public String getType() {
    return TYPE;
  }

  @Override
  public boolean check(ServerPlayerEntity player) {
    return CobbleUtils.getServerName() != null && servers.contains(CobbleUtils.getServerName());
  }


}
