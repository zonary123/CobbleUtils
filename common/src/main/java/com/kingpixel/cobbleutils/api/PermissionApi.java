package com.kingpixel.cobbleutils.api;

import com.kingpixel.cobbleutils.util.LuckPermsUtil;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Facade for checking permissions and reading LuckPerms metadata with vanilla op-level fallback.
 *
 * @author Carlos Varas Alonso - 06/11/2024 23:06
 */
public class PermissionApi {

  /**
   * Check if the player has the permission
   *
   * @param player     The player to check
   * @param permission The permission to check
   * @param level      The level of the permission
   *
   * @return True if the player has the permission
   */
  public static boolean hasPermission(ServerPlayerEntity player, String permission, int level) {
    if (player == null) return false;
    return LuckPermsUtil.checkPermission(player, level, permission);
  }

  /**
   * Check if the player has the permission
   *
   * @param player      The player to check
   * @param permissions The permissions to check
   * @param level       The level of the permission
   *
   * @return True if the player has the permission
   */
  public static boolean hasPermission(ServerPlayerEntity player, List<String> permissions, int level) {
    if (player == null) return false;
    return LuckPermsUtil.checkPermission(player, level, permissions);
  }

  /**
   * Checks whether an offline or online player UUID has the given permission node or op level.
   *
   * @param playerUUID the player's UUID
   * @param permission the permission node to check
   * @param level      the fallback vanilla permission level
   * @return {@code true} if the player has the permission
   */
  public static boolean hasPermission(UUID playerUUID, String permission, int level) {
    return LuckPermsUtil.checkPermission(playerUUID, level, permission);
  }

  /**
   * Check if the source has the permission
   *
   * @param source     The source to check
   * @param permission The permission to check
   * @param level      The level of the permission
   *
   * @return True if the source has the permission
   */
  public static boolean hasPermission(ServerCommandSource source, String permission, int level) {
    if (source == null) return false;
    return LuckPermsUtil.checkPermission(source, level, permission);
  }

  /**
   * Check if the source has the permission
   *
   * @param source      The source to check
   * @param permissions The permissions to check
   * @param level       The level of the permission
   *
   * @return True if the source has the permission
   */
  public static boolean hasPermission(ServerCommandSource source, List<String> permissions, int level) {
    if (source == null) return false;
    return LuckPermsUtil.checkPermission(source, level, permissions);
  }

  /**
   * Get the data of the player
   *
   * @param player     The player to get the data
   * @param permission The permission to get the data
   *
   * @return The data of the player
   */
  public static Object getMetaData(ServerPlayerEntity player, String permission) {
    return LuckPermsUtil.getMetaData(player, permission);
  }

  /**
   * Returns a string metadata value for the player, or {@code defaultValue} if missing.
   *
   * @param player       target player
   * @param key          metadata key
   * @param defaultValue fallback value
   * @return metadata value or {@code defaultValue}
   */
  public static String getMetaString(ServerPlayerEntity player, String key, String defaultValue) {
    return LuckPermsUtil.getMetaString(player, key, defaultValue);
  }

  /**
   * Returns a numeric metadata value for the player, or {@code defaultValue} if missing or non-numeric.
   *
   * @param player       target player
   * @param key          metadata key
   * @param defaultValue fallback value
   * @return parsed numeric value or {@code defaultValue}
   */
  public static double getMetaDouble(ServerPlayerEntity player, String key, double defaultValue) {
    return LuckPermsUtil.getMetaDouble(player, key, defaultValue);
  }

  /**
   * Returns a long metadata value for the player, or {@code defaultValue} if missing or non-numeric.
   *
   * @param player       target player
   * @param key          metadata key
   * @param defaultValue fallback value
   * @return parsed long value or {@code defaultValue}
   */
  public static long getMetaLong(ServerPlayerEntity player, String key, long defaultValue) {
    return LuckPermsUtil.getMetaLong(player, key, defaultValue);
  }

  /**
   * Returns the expiration timestamp (epoch millis) of an active permission node on the player,
   * {@code -1L} if permanent, or {@code 0L} if absent.
   *
   * @param player     target player
   * @param permission permission node key
   * @return expiry epoch millis, {@code -1L} for permanent, or {@code 0L} if absent
   */
  public static long getPermissionExpiryMillis(ServerPlayerEntity player, String permission) {
    return LuckPermsUtil.getPermissionExpiryMillis(player, permission);
  }

  /**
   * Returns the expiration timestamp (epoch millis) of an active metadata key on the player,
   * {@code -1L} if permanent, or {@code 0L} if absent.
   *
   * @param player  target player
   * @param metaKey metadata key
   * @return expiry epoch millis, {@code -1L} for permanent, or {@code 0L} if absent
   */
  public static long getMetaExpiryMillis(ServerPlayerEntity player, String metaKey) {
    return LuckPermsUtil.getMetaExpiryMillis(player, metaKey);
  }

  /**
   * Returns all active LuckPerms metadata entries whose key starts with {@code prefix},
   * preserving expiration timestamps from temporary nodes.
   *
   * @param player target player
   * @param prefix metadata key prefix
   * @return list of matching active {@link PermissionNodeInfo} entries
   */
  public static List<PermissionNodeInfo> getActiveMetaByPrefix(ServerPlayerEntity player, String prefix) {
    return LuckPermsUtil.getActiveMetaByPrefix(player, prefix);
  }

  /**
   * Returns the active numeric permission node starting with {@code prefix} that has the highest value,
   * preserving its expiration timestamp when temporary.
   *
   * @param player target player
   * @param prefix permission node prefix ending before the numeric suffix
   * @return strongest matching {@link PermissionNodeInfo} if present
   */
  public static Optional<PermissionNodeInfo> getHighestPermissionNumeric(ServerPlayerEntity player, String prefix) {
    return LuckPermsUtil.getHighestPermissionNumeric(player, prefix);
  }

  /**
   * Performs a single cached scan over all active LuckPerms permission nodes starting with {@code prefix}
   * formatted as {@code <prefix><id>.<number>} and returns the strongest entry per normalized ID.
   *
   * @param player target player
   * @param prefix base prefix ending with a dot before the logical ID segment
   * @return map of normalized IDs to their strongest active {@link PermissionNodeInfo}
   */
  public static Map<String, PermissionNodeInfo> getHighestPermissionsByPrefix(ServerPlayerEntity player, String prefix) {
    return LuckPermsUtil.getHighestPermissionsByPrefix(player, prefix);
  }

  /**
   * Scans active LuckPerms nodes starting with {@code prefix} once, merging metadata entries
   * ({@code <prefix><id> = <number>}) and numeric permission entries ({@code <prefix><id>.<number>})
   * into a single map of strongest active {@link PermissionNodeInfo} values per normalized ID.
   *
   * @param player target player
   * @param prefix base prefix ending with a dot before the logical ID segment
   * @return map of normalized IDs to their strongest active entry
   */
  public static Map<String, PermissionNodeInfo> getActiveBoostNodes(ServerPlayerEntity player, String prefix) {
    return LuckPermsUtil.getActiveBoostNodes(player, prefix);
  }

  /**
   * Invalidates cached permission/node snapshots for the given player UUID.
   *
   * @param playerUuid target player UUID
   */
  public static void invalidatePlayerCache(UUID playerUuid) {
    LuckPermsUtil.invalidatePlayerCache(playerUuid);
  }
}
