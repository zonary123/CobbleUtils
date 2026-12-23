package com.kingpixel.cobbleutils.api;

import com.kingpixel.cobbleutils.util.placeholders.PlaceholdersUtils;
import com.kingpixel.cobbleutils.util.placeholders.RelationalPlaceholderHandler;
import com.kingpixel.cobbleutils.util.placeholders.SimpleGlobalPlaceholder;
import com.kingpixel.cobbleutils.util.placeholders.SimplePlayerPlaceholder;
import com.kingpixel.cobbleutils.util.placeholders.UnifiedPlaceholderHandler;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;

/**
 * Public high-level API to register and resolve placeholders seamlessly across
 * PlaceholderAPI (eu.pb4), MiniPlaceholders, and CobbleUtils internal engines.
 */
public class PlaceholderApi {

  private PlaceholderApi() {
  }

  /**
   * Registers a unified placeholder with full mutual context.
   *
   * @param namespace The mod or plugin namespace (e.g., "cobbleutils")
   * @param key       The placeholder key (e.g., "rank", "balance")
   * @param handler   The handler returning a Component, Text, String, Number, Boolean, or Object
   */
  public static void register(
    @NotNull String namespace,
    @NotNull String key,
    @NotNull UnifiedPlaceholderHandler handler
  ) {
    PlaceholdersUtils.register(namespace, key, handler);
  }

  /**
   * Registers a unified placeholder with explicit audience and relational options.
   *
   * @param namespace    the mod or plugin namespace
   * @param key          the placeholder key
   * @param handler      the handler returning a Component, Text, String, Number, Boolean, or Object
   * @param isAudience   whether the placeholder supports Adventure {@link Audience} context
   * @param isRelational whether the placeholder compares two players
   */
  public static void register(
    @NotNull String namespace,
    @NotNull String key,
    @NotNull UnifiedPlaceholderHandler handler,
    boolean isAudience,
    boolean isRelational
  ) {
    PlaceholdersUtils.register(namespace, key, handler, isAudience, isRelational);
  }

  /**
   * Registers a simple player-scoped placeholder: {@code (player, argument) -> value}.
   *
   * @param namespace the mod or plugin namespace
   * @param key       the placeholder key
   * @param handler   the handler receiving the player and optional argument string
   */
  public static void registerPlayer(
    @NotNull String namespace,
    @NotNull String key,
    @NotNull SimplePlayerPlaceholder handler
  ) {
    PlaceholdersUtils.registerPlayer(namespace, key, handler);
  }

  /**
   * Registers a simple global placeholder: {@code (argument) -> value}.
   *
   * @param namespace the mod or plugin namespace
   * @param key       the placeholder key
   * @param handler   the handler receiving the optional argument string
   */
  public static void registerGlobal(
    @NotNull String namespace,
    @NotNull String key,
    @NotNull SimpleGlobalPlaceholder handler
  ) {
    PlaceholdersUtils.registerGlobal(namespace, key, handler);
  }

  /**
   * Registers a relational placeholder comparing two players: {@code (player1, player2, argument) -> value}.
   *
   * @param namespace the mod or plugin namespace
   * @param key       the placeholder key
   * @param handler   the relational handler receiving both players and an optional argument
   */
  public static void registerRelational(
    @NotNull String namespace,
    @NotNull String key,
    @NotNull RelationalPlaceholderHandler handler
  ) {
    PlaceholdersUtils.registerRelational(namespace, key, handler);
  }

  /**
   * Registers a placeholder for a specific context object (e.g. Pokemon, ItemStack, Party).
   *
   * @param <T>         the context object type
   * @param namespace   the namespace
   * @param key         the placeholder key
   * @param targetClass the class type of the target object
   * @param handler     the handler receiving the target instance and argument string
   */
  public static <T> void registerObject(
    @NotNull String namespace,
    @NotNull String key,
    @NotNull Class<T> targetClass,
    @NotNull BiFunction<T, String, Object> handler
  ) {
    PlaceholdersUtils.registerObject(namespace, key, targetClass, handler);
  }

  /**
   * Unregisters a placeholder across all active engines.
   *
   * @param namespace the namespace
   * @param key       the placeholder key
   */
  public static void unregister(@NotNull String namespace, @NotNull String key) {
    PlaceholdersUtils.unregister(namespace, key);
  }

  /**
   * Unregisters all placeholders under a namespace across all active engines.
   *
   * @param namespace the namespace to clear
   */
  public static void unregisterNamespace(@NotNull String namespace) {
    PlaceholdersUtils.unregisterNamespace(namespace);
  }

  /**
   * Evaluates placeholders within a plain {@link String}.
   *
   * @param message the input string, or {@code null}
   * @param player  the player context, or {@code null} for global placeholders only
   * @return the resolved string
   */
  public static String parseString(@Nullable String message, @Nullable ServerPlayerEntity player) {
    return PlaceholdersUtils.parseString(message, player);
  }

  /**
   * Evaluates placeholders within a native Minecraft {@link Text} object.
   *
   * @param text   the input text component
   * @param player the player context, or {@code null}
   * @return the resolved {@link Text}
   */
  public static Text parseText(@NotNull Text text, @Nullable ServerPlayerEntity player) {
    return PlaceholdersUtils.parseText(text, player);
  }

  /**
   * Parses MiniMessage text with MiniPlaceholders support for a player.
   *
   * @param miniMessageText the MiniMessage formatted string
   * @param player          the player context, or {@code null}
   * @return the parsed Adventure {@link Component}
   */
  public static Component parseMiniMessage(@NotNull String miniMessageText, @Nullable ServerPlayerEntity player) {
    return PlaceholdersUtils.parseMiniMessage(miniMessageText, player);
  }

  /**
   * Parses MiniMessage text with MiniPlaceholders support for an {@link Audience}.
   *
   * @param miniMessageText the MiniMessage formatted string
   * @param audience        the audience context, or {@code null}
   * @return the parsed Adventure {@link Component}
   */
  public static Component parseMiniMessage(@NotNull String miniMessageText, @Nullable Audience audience) {
    return PlaceholdersUtils.parseMiniMessage(miniMessageText, audience);
  }

  /**
   * Checks whether PB4 PlaceholderAPI is loaded and active.
   *
   * @return {@code true} if PB4 PlaceholderAPI is available
   */
  public static boolean isPB4Available() {
    return PlaceholdersUtils.isPB4Available();
  }

  /**
   * Checks whether MiniPlaceholders is loaded and active.
   *
   * @return {@code true} if MiniPlaceholders is available
   */
  public static boolean isMiniPlaceholdersAvailable() {
    return PlaceholdersUtils.isMiniPlaceholdersAvailable();
  }
}
