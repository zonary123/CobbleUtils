package com.kingpixel.cobbleutils.api;

import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.cobbleutils.Model.conditions.util.ConditionFormatter;
import com.kingpixel.cobbleutils.Model.conditions.util.ConditionRequirement;
import com.kingpixel.cobbleutils.Model.conditions.util.ConditionUtils;
import com.kingpixel.cobbleutils.adapter.ConditionAdapter;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Registry and facade API for managing, checking, and describing gameplay conditions across mods.
 *
 * @author Carlos Varas Alonso
 */
public class ConditionApi {

  private ConditionApi() {
  }

  /**
   * Register a custom condition type.
   *
   * @param id    The unique identifier of the condition type.
   * @param clazz The class representing the custom condition.
   */
  public static void register(String id, Class<? extends Condition> clazz) {
    ConditionUtils.register(id, clazz);
  }

  /**
   * Register a custom condition type alongside its default localized message template.
   *
   * @param id              The unique identifier of the condition type.
   * @param clazz           The class representing the custom condition.
   * @param defaultTemplate Default message template (e.g. {@code "Quest '%quest%' must be completed first."}).
   */
  public static void register(String id, Class<? extends Condition> clazz, String defaultTemplate) {
    ConditionUtils.register(id, clazz);
    ConditionFormatter.registerMessage(id, defaultTemplate);
  }

  /**
   * Registers a default localized message template for a condition key (or variant sub-key).
   * Automatically merges missing keys into {@code CobbleUtils.language.getConditionMessages()}.
   *
   * @param key             the message key (typically the condition ID or a variant sub-key)
   * @param defaultTemplate the default message template
   */
  public static void registerMessage(String key, String defaultTemplate) {
    ConditionFormatter.registerMessage(key, defaultTemplate);
  }

  /**
   * Registers multiple default localized message templates at once.
   *
   * @param messages map of condition message keys to their default templates
   */
  public static void registerMessages(Map<String, String> messages) {
    ConditionFormatter.registerMessages(messages);
  }

  /**
   * Registers a custom {@link ConditionFormatter.ReasonExtractor} for a condition class.
   *
   * @param <T>       the condition type
   * @param clazz     the condition class to handle
   * @param extractor the extractor producing human-readable requirement descriptions
   */
  public static <T extends Condition> void registerExtractor(Class<T> clazz,
                                                             ConditionFormatter.ReasonExtractor<T> extractor) {
    ConditionFormatter.registerExtractor(clazz, extractor);
  }

  /**
   * Checks whether all conditions in the list are met by the player.
   * If a visualizable condition fails, it will render its visual feedback.
   *
   * @param conditions the conditions to evaluate
   * @param player     the player being checked
   * @return {@code true} if all conditions pass
   */
  public static boolean check(List<Condition> conditions, ServerPlayerEntity player) {
    return ConditionUtils.check(conditions, player);
  }

  /**
   * Checks whether a single condition is met by the player.
   *
   * @param condition the condition to evaluate, or {@code null} (treated as passing)
   * @param player    the player being checked
   * @return {@code true} if the condition is {@code null} or passes
   */
  public static boolean check(Condition condition, ServerPlayerEntity player) {
    if (condition == null) return true;
    return condition.check(player);
  }

  /**
   * Resolves the localized, human-readable requirement text for a single condition.
   *
   * @param condition the condition to describe
   * @param player    the player context, or {@code null} for generic text
   * @return the resolved requirement message
   */
  public static String getReason(Condition condition, @Nullable ServerPlayerEntity player) {
    return ConditionFormatter.resolveReason(condition, player);
  }

  /**
   * Resolves the localized requirement text for a single condition with optional per-mod message overrides.
   *
   * @param condition        the condition to describe
   * @param player           the player context, or {@code null} for generic text
   * @param messageOverrides optional map overriding default condition message templates
   * @return the resolved requirement message
   */
  public static String getReason(Condition condition, @Nullable ServerPlayerEntity player,
                                 @Nullable Map<String, String> messageOverrides) {
    return ConditionFormatter.resolveReason(condition, player, messageOverrides);
  }

  /**
   * Describes a list of conditions as structured {@link ConditionRequirement} items
   * (flattening {@code AND} groups and preserving {@code OR} sub-options).
   *
   * @param conditions the conditions to describe
   * @param player     the player context used to evaluate pass/fail state, or {@code null}
   * @return the list of structured condition requirements
   */
  public static List<ConditionRequirement> describe(List<Condition> conditions,
                                                    @Nullable ServerPlayerEntity player) {
    return ConditionFormatter.describe(conditions, player);
  }

  /**
   * Describes a list of conditions with optional per-mod message and line-format overrides.
   *
   * @param conditions        the conditions to describe
   * @param player            the player context used to evaluate pass/fail state, or {@code null}
   * @param messageOverrides  optional map overriding default condition message templates
   * @param customFormatMet   optional format string used for met requirements
   * @param customFormatUnmet optional format string used for unmet requirements
   * @return the list of structured condition requirements
   */
  public static List<ConditionRequirement> describe(List<Condition> conditions,
                                                    @Nullable ServerPlayerEntity player,
                                                    @Nullable Map<String, String> messageOverrides,
                                                    @Nullable String customFormatMet,
                                                    @Nullable String customFormatUnmet) {
    return ConditionFormatter.describe(conditions, player, messageOverrides, customFormatMet, customFormatUnmet);
  }

  /**
   * Formats a list of conditions into ready-to-display lore or chat lines with ✔/✘ indicators.
   *
   * @param conditions the conditions to format
   * @param player     the player context, or {@code null}
   * @return the formatted requirement lines
   */
  public static List<String> formatRequirements(List<Condition> conditions,
                                                @Nullable ServerPlayerEntity player) {
    return ConditionFormatter.formatRequirements(conditions, player);
  }

  /**
   * Formats a list of conditions into ready-to-display lines with optional per-mod message and line-format overrides.
   *
   * @param conditions        the conditions to format
   * @param player            the player context, or {@code null}
   * @param messageOverrides  optional map overriding default condition message templates
   * @param customFormatMet   optional format string used for met requirements
   * @param customFormatUnmet optional format string used for unmet requirements
   * @return the formatted requirement lines
   */
  public static List<String> formatRequirements(List<Condition> conditions,
                                                @Nullable ServerPlayerEntity player,
                                                @Nullable Map<String, String> messageOverrides,
                                                @Nullable String customFormatMet,
                                                @Nullable String customFormatUnmet) {
    return ConditionFormatter.formatRequirements(conditions, player, messageOverrides, customFormatMet, customFormatUnmet);
  }

  /**
   * Returns all currently registered condition type IDs and their corresponding classes.
   *
   * @return map of condition IDs to condition classes
   */
  public static Map<String, Class<? extends Condition>> getRegisteredTypes() {
    return ConditionAdapter.getRegisteredTypes();
  }

  /**
   * Creates default instances for all registered condition types that expose a public no-arg constructor.
   *
   * @return list of default condition instances
   */
  public static List<Condition> getDefaultConditions() {
    List<Condition> conditions = new ArrayList<>();
    for (Class<? extends Condition> clazz : ConditionAdapter.getRegisteredTypes().values()) {
      try {
        conditions.add(clazz.getDeclaredConstructor().newInstance());
      } catch (Exception e) {
        CobbleUtils.LOGGER_RAW.warn("[CobbleUtils] Could not instantiate default condition for '{}': {}. "
          + "Ensure the class provides a public parameterless constructor.", clazz.getName(), e.getMessage());
      }
    }
    return conditions;
  }
}
