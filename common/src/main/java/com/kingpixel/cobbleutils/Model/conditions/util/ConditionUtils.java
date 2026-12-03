package com.kingpixel.cobbleutils.Model.conditions.util;

import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.cobbleutils.Model.conditions.VisualizableCondition;
import com.kingpixel.cobbleutils.adapter.ConditionAdapter;
import lombok.Data;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;

@Data
public final class ConditionUtils {

  private ConditionUtils() {
  }

  public static void register(String id, Class<? extends Condition> clazz) {
    ConditionAdapter.register(id, clazz);
  }

  public static boolean check(List<Condition> conditions, ServerPlayerEntity player) {
    if (conditions == null || conditions.isEmpty()) return true;

    for (Condition condition : conditions) {
      if (condition == null) continue;
      try {
        if (!condition.check(player)) {
          if (condition instanceof VisualizableCondition visual) visual.render(player);
          return false;
        }
      } catch (Exception e) {
        CobbleUtils.LOGGER_RAW.error("================================================================================");
        CobbleUtils.LOGGER_RAW.error("[CobbleUtils] Exception while evaluating condition [type={}] for player '{}': {}",
            condition.getType(), player != null ? player.getName().getString() : "unknown", e.getMessage(), e);
        CobbleUtils.LOGGER_RAW.error("  💡 Troubleshooting / Solution:");
        CobbleUtils.LOGGER_RAW.error("   - Verify condition fields and ensure required dependencies (party, world, inventory) are loaded.");
        CobbleUtils.LOGGER_RAW.error("   - Skipping this condition evaluation safely to prevent server crash.");
        CobbleUtils.LOGGER_RAW.error("================================================================================");
        return false;
      }
    }

    return true;
  }
}