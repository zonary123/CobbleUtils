package com.kingpixel.cobbleutils.api;

import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.Model.ItemChance;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Read-only API for accessing globally configured {@link ItemChance} rewards from {@code CobbleUtils.rewardsConfig}.
 *
 * @author Carlos Varas Alonso - 02/09/2025 12:25
 */
public class RewardsApi {

  /**
   * Returns all configured reward entries keyed by their reward identifier.
   *
   * @return map of reward IDs to {@link ItemChance} definitions
   */
  public static Map<String, ItemChance> getAllRewards() {
    return CobbleUtils.rewardsConfig.getRewards();
  }

  /**
   * Looks up a single reward definition by its identifier.
   *
   * @param id the reward identifier
   * @return the matching {@link ItemChance}, or {@code null} if not found
   */
  public static @Nullable ItemChance getReward(String id) {
    ItemChance itemChance = CobbleUtils.rewardsConfig.getRewards().getOrDefault(id, null);
    if (itemChance == null) {
      CobbleUtils.LOGGER_RAW.error("Reward with id " + id + " not found!");
    } else return itemChance;
    return null;
  }
}
