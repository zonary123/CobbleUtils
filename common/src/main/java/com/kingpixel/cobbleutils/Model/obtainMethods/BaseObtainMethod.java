package com.kingpixel.cobbleutils.Model.obtainMethods;

import com.cobblemon.mod.common.api.tms.ObtainMethod;
import com.cobblemon.mod.common.util.adapters.TMObtainMethodAdapter;
import com.google.gson.JsonElement;
import com.kingpixel.cobbleutils.CobbleUtils;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Base class for CobbleUtils custom {@link ObtainMethod} implementations.
 * Centralizes passive state, network serialization safeguards, adapter registration,
 * and unified error diagnostics and troubleshooting logging.
 *
 * @author Carlos Varas Alonso
 */
@Getter
@Setter
public abstract class BaseObtainMethod implements ObtainMethod {

  /**
   * Whether this obtain method is passive.
   * If {@code true}, the TM is treated as unlocked automatically when conditions are satisfied.
   */
  protected boolean passive = false;

  /**
   * Default constructor for GSON deserialization.
   */
  public BaseObtainMethod() {
  }

  /**
   * Constructs a new base obtain method with specified passive flag.
   *
   * @param passive whether this obtain method is passive
   */
  public BaseObtainMethod(boolean passive) {
    this.passive = passive;
  }

  @Override
  public boolean getPassive() {
    return passive;
  }

  /**
   * Serializes this obtain method into the network buffer during TM synchronization packets.
   * Always writes Cobblemon's recognized {@code "cobblemon:impossible"} fallback identifier so
   * unmodified clients never disconnect and never falsely mark conditional passive TMs as
   * universally unlocked ({@code "cobblemon:default"}). Actual visibility is controlled
   * server-side through the player's synchronized TM list.
   *
   * @param registryByteBuf the network buffer to write to
   */
  @Override
  public void writeToBuffer(@NotNull RegistryByteBuf registryByteBuf) {
    registryByteBuf.writeString("cobblemon:impossible");
  }

  /**
   * Safely registers an obtain method with Cobblemon's {@link TMObtainMethodAdapter}.
   *
   * @param clazz       the obtain method class to register
   * @param identifiers one or more identifiers to map to this method
   */
  public static void register(@NotNull Class<? extends ObtainMethod> clazz, @NotNull Identifier... identifiers) {
    try {
      KClass<? extends ObtainMethod> kClass = Reflection.getOrCreateKotlinClass(clazz);
      for (Identifier id : identifiers) {
        TMObtainMethodAdapter.INSTANCE.register(kClass, id);
      }
    } catch (Throwable t) {
      logRegistrationError(clazz.getSimpleName(), t);
    }
  }

  /**
   * Logs a standardized error banner when an obtain method fails to register with Cobblemon.
   *
   * @param methodName the name of the obtain method
   * @param t          the caught exception or error
   */
  public static void logRegistrationError(@NotNull String methodName, @Nullable Throwable t) {
    String msg = t != null ? t.getMessage() : "Unknown error";
    CobbleUtils.LOGGER_RAW.error("================================================================================");
    CobbleUtils.LOGGER_RAW.error("[CobbleUtils] Failed to register {} in Cobblemon TM pipeline!", methodName);
    CobbleUtils.LOGGER_RAW.error("  Cause: {}", msg, t);
    CobbleUtils.LOGGER_RAW.error("  💡 Troubleshooting / Solution:");
    CobbleUtils.LOGGER_RAW.error("   - Ensure Cobblemon 1.5+ for Minecraft 1.21.1 is installed and running.");
    CobbleUtils.LOGGER_RAW.error("   - Check if another mod is conflicting with Cobblemon's TMObtainMethodAdapter.");
    CobbleUtils.LOGGER_RAW.error("================================================================================");
  }

  /**
   * Logs a standardized error banner when checking/evaluating conditions fails for a player.
   *
   * @param methodName the name of the obtain method
   * @param playerName the name of the player being checked
   * @param t          the caught exception
   * @param context    contextual description of the evaluation
   * @param tips       troubleshooting instructions for administrators
   */
  public static void logEvaluationError(
      @NotNull String methodName,
      @NotNull String playerName,
      @Nullable Throwable t,
      @Nullable String context,
      @NotNull String... tips
  ) {
    String msg = t != null ? t.getMessage() : "Unknown error";
    CobbleUtils.LOGGER_RAW.error("================================================================================");
    CobbleUtils.LOGGER_RAW.error("[CobbleUtils] Error evaluating {} for player '{}'!", methodName, playerName);
    if (context != null && !context.isBlank()) {
      CobbleUtils.LOGGER_RAW.error("  Context: {}", context);
    }
    CobbleUtils.LOGGER_RAW.error("  Cause: {}", msg, t);
    CobbleUtils.LOGGER_RAW.error("  💡 Troubleshooting / Solution:");
    if (tips.length > 0) {
      for (String tip : tips) {
        CobbleUtils.LOGGER_RAW.error("   - {}", tip);
      }
    } else {
      CobbleUtils.LOGGER_RAW.error("   - Verify TM condition/permission settings in your datapack.");
    }
    CobbleUtils.LOGGER_RAW.error("   - Returning false safely to prevent server crashes.");
    CobbleUtils.LOGGER_RAW.error("================================================================================");
  }

  /**
   * Logs a standardized error banner when JSON parsing of an obtain method fails.
   *
   * @param methodName the name of the obtain method
   * @param t          the caught exception
   * @param json       the raw JSON element that caused the error
   * @param tips       troubleshooting tips
   */
  public static void logParseError(
      @NotNull String methodName,
      @Nullable Throwable t,
      @Nullable JsonElement json,
      @NotNull String... tips
  ) {
    String msg = t != null ? t.getMessage() : "Unknown error";
    CobbleUtils.LOGGER_RAW.error("================================================================================");
    CobbleUtils.LOGGER_RAW.error("[CobbleUtils] Failed to parse {} in TM datapack!", methodName);
    CobbleUtils.LOGGER_RAW.error("  Cause: {}", msg, t);
    CobbleUtils.LOGGER_RAW.error("  Offending JSON: {}", json);
    CobbleUtils.LOGGER_RAW.error("  💡 Troubleshooting / Solution:");
    for (String tip : tips) {
      CobbleUtils.LOGGER_RAW.error("   - {}", tip);
    }
    CobbleUtils.LOGGER_RAW.error("================================================================================");
  }

  /**
   * Logs a standardized error banner when JSON structure is unexpected (e.g. primitive instead of object/array).
   *
   * @param methodName the name of the obtain method
   * @param json       the unexpected JSON element
   * @param expected   description of the expected structure
   * @param tips       troubleshooting tips
   */
  public static void logStructureError(
      @NotNull String methodName,
      @Nullable JsonElement json,
      @NotNull String expected,
      @NotNull String... tips
  ) {
    CobbleUtils.LOGGER_RAW.error("================================================================================");
    CobbleUtils.LOGGER_RAW.error("[CobbleUtils] Invalid JSON structure for {} in TM datapack!", methodName);
    CobbleUtils.LOGGER_RAW.error("  Expected: {}", expected);
    CobbleUtils.LOGGER_RAW.error("  Found: {}", json);
    CobbleUtils.LOGGER_RAW.error("  💡 Troubleshooting / Solution:");
    for (String tip : tips) {
      CobbleUtils.LOGGER_RAW.error("   - {}", tip);
    }
    CobbleUtils.LOGGER_RAW.error("================================================================================");
  }
}
