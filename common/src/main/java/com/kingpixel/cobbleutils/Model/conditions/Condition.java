package com.kingpixel.cobbleutils.Model.conditions;

import com.kingpixel.cobbleutils.Model.conditions.util.ConditionFormatter;
import lombok.Data;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Map;

@Data
public abstract class Condition {
  @Nullable
  private String customReason;

  public abstract String getType();

  public abstract boolean check(ServerPlayerEntity player);

  /**
   * Message template key used to look up this condition's localized description
   * in {@code CobbleUtils.language.getConditionMessages()}.
   * Defaults to {@link #getType()}, and can be overridden for state-dependent variants.
   */
  public String getReasonKey(ServerPlayerEntity player) {
    return getType();
  }

  /**
   * Dynamic {@code %placeholder%} key-value pairs substituted into the resolved message template.
   */
  public Map<String, String> getPlaceholders(ServerPlayerEntity player) {
    return Collections.emptyMap();
  }

  /**
   * Resolves the human-readable requirement text for this condition.
   */
  public String getReason(ServerPlayerEntity player) {
    return ConditionFormatter.resolveReason(this, player);
  }
}
