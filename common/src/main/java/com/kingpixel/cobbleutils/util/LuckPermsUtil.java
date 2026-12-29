package com.kingpixel.cobbleutils.util;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.api.PermissionNodeInfo;
import dev.ftb.mods.ftbranks.api.FTBRanksAPI;
import lombok.Data;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.event.EventSubscription;
import net.luckperms.api.event.user.UserDataRecalculateEvent;
import net.luckperms.api.model.user.User;
import net.luckperms.api.model.user.UserManager;
import net.luckperms.api.node.Node;
import net.luckperms.api.node.NodeType;
import net.luckperms.api.node.types.MetaNode;
import net.luckperms.api.query.QueryOptions;
import net.luckperms.api.util.Tristate;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Data
public abstract class LuckPermsUtil {
  private static final Cache<UUID, ServerCommandSource> commandSourceCache = Caffeine.newBuilder()
    .maximumSize(1000)
    .expireAfterAccess(Duration.ofSeconds(15))
    .expireAfterWrite(Duration.ofSeconds(15))
    .build();

  private static final Cache<UUID, Collection<Node>> inheritedNodesCache = Caffeine.newBuilder()
    .maximumSize(1000)
    .expireAfterWrite(Duration.ofSeconds(30))
    .build();

  private static volatile Permission PERMISSION_TYPE;
  private static volatile LuckPerms luckPermsApi;
  private static volatile EventSubscription<UserDataRecalculateEvent> recalculateSubscription;


  private enum Permission {
    LUCKPERMS,
    BUKKIT_PERMISSION_API,
    FABRIC_PERMISSIONS_API,
    FTB_RANKS,
    NONE
  }

  private static void setup() {
    if (PERMISSION_TYPE != null) return;
    synchronized (LuckPermsUtil.class) {
      if (PERMISSION_TYPE != null) return;
      if (haveBukkitPermissionApi()) {
        PERMISSION_TYPE = Permission.BUKKIT_PERMISSION_API;
        CobbleUtils.LOGGER_RAW.info("Bukkit permissions detected");
        subscribeLuckPermsEvents();
      } else if (getLuckPermsApi() != null) {
        PERMISSION_TYPE = Permission.LUCKPERMS;
        CobbleUtils.LOGGER_RAW.info("LuckPerms detected");
        subscribeLuckPermsEvents();
      } else if (haveFabricPermissionsApi()) {
        PERMISSION_TYPE = Permission.FABRIC_PERMISSIONS_API;
        CobbleUtils.LOGGER_RAW.info("Fabric permissions detected");
      } else if (haveFTBRanksApi()) {
        PERMISSION_TYPE = Permission.FTB_RANKS;
        CobbleUtils.LOGGER_RAW.info("FTB Ranks detected");
      } else {
        CobbleUtils.LOGGER_RAW.error("No permission system detected");
        PERMISSION_TYPE = Permission.NONE;
      }
    }
  }

  private static void subscribeLuckPermsEvents() {
    if (luckPermsApi == null || recalculateSubscription != null) return;
    try {
      recalculateSubscription = luckPermsApi.getEventBus().subscribe(
        UserDataRecalculateEvent.class,
        event -> inheritedNodesCache.invalidate(event.getUser().getUniqueId())
      );
    } catch (Exception | NoClassDefFoundError e) {
      CobbleUtils.LOGGER_RAW.warn("Could not subscribe to LuckPerms UserDataRecalculateEvent", e);
    }
  }

  /**
   * Invalidates cached LuckPerms node snapshots for the given player UUID.
   *
   * @param playerUuid target player UUID
   */
  public static void invalidatePlayerCache(UUID playerUuid) {
    if (playerUuid == null) return;
    commandSourceCache.invalidate(playerUuid);
    inheritedNodesCache.invalidate(playerUuid);
  }

  private static boolean haveFTBRanksApi() {
    try {
      return FTBRanksAPI.getInstance() != null;
    } catch (IllegalStateException | NullPointerException | NoClassDefFoundError | NoSuchMethodError e) {
      CobbleUtils.LOGGER_RAW.error("Error while trying to get FTB Ranks class");
      return false;
    }
  }

  private static LuckPerms getLuckPermsApi() {
    try {
      CobbleUtils.LOGGER_RAW.info("Trying to get LuckPerms provider");
      luckPermsApi = LuckPermsProvider.get();
      return luckPermsApi;
    } catch (IllegalStateException | NullPointerException | NoClassDefFoundError | NoSuchMethodError e) {
      CobbleUtils.LOGGER_RAW.error("Error while trying to get LuckPerms provider");
      return null;
    }
  }

  private static boolean haveFabricPermissionsApi() {
    try {
      CobbleUtils.LOGGER_RAW.info("Trying to get Permissions class from Fabric");
      return Permissions.class != null;
    } catch (IllegalStateException | NullPointerException | NoClassDefFoundError | NoSuchMethodError e) {
      CobbleUtils.LOGGER_RAW.error("Error while trying to get Permissions class from Fabric");
      return false;
    }
  }

  private static boolean haveBukkitPermissionApi() {
    try {
      CobbleUtils.LOGGER_RAW.info("Trying to get LuckPerms provider from Bukkit");
      RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
      if (provider != null) {
        luckPermsApi = provider.getProvider();
      }
      if (luckPermsApi == null) {
        CobbleUtils.LOGGER_RAW.error("Error while trying to get LuckPerms provider from Bukkit");
        return false;
      }
      return true;
    } catch (IllegalStateException | NullPointerException | NoClassDefFoundError | NoSuchMethodError e) {
      CobbleUtils.LOGGER_RAW.error("Error while trying to get LuckPerms provider from Bukkit");
      return false;
    }
  }


  public static boolean checkPermission(ServerCommandSource source, int level, List<String> permissions) {
    setup();
    return switch (PERMISSION_TYPE) {
      case LUCKPERMS, BUKKIT_PERMISSION_API -> checkLuckPermsPermission(source, permissions, level);
      case FABRIC_PERMISSIONS_API -> checkFabricPermissions(source, level, permissions);
      case FTB_RANKS -> {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) yield false;
        for (String permission : permissions) {
          if (permission == null || permission.isEmpty()) yield true;
          var value = FTBRanksAPI.getPermissionValue(player, permission);
          if (value.asBoolean().orElse(false)) yield true;

          Optional<Number> num = value.asNumber();
          if (num.isPresent() && num.get().doubleValue() > 0) yield true;
        }
        yield source.hasPermissionLevel(level == 4 ? 2 : level);
      }
      default -> source.hasPermissionLevel(level);
    };
  }

  private static boolean checkFabricPermissions(ServerCommandSource source, int level, List<String> permissions) {
    if (permissions == null || permissions.isEmpty()) return true;
    boolean hasPermission = false;
    for (String permission : permissions) {
      if (permission.isEmpty()) return true;
      if (Permissions.require(permission, level).test(source)) {
        hasPermission = true;
        break;
      }
    }
    return hasPermission;
  }


  public static boolean checkLuckPermsPermission(ServerCommandSource source, List<String> permissions, int level) {
    setup();
    if (luckPermsApi == null) {
      CobbleUtils.LOGGER_RAW.error("LuckPerms not found");
      return false;
    }
    UserManager userManager = luckPermsApi.getUserManager();
    ServerPlayerEntity player = source.getPlayer();
    if (player == null) return source.hasPermissionLevel(level);

    User user = userManager.getUser(player.getUuid());
    if (user == null) {
      if (CobbleUtils.server != null && CobbleUtils.server.isOnThread()) {
        return source.hasPermissionLevel(level == 4 ? 2 : level);
      }
      user = userManager.loadUser(player.getUuid()).join();
      if (user == null) {
        CobbleUtils.LOGGER_RAW.error("User not found in LuckPerms");
        return false;
      }
    }
    Tristate decision = evaluateLuckPermsPermissions(user, permissions);
    if (decision != Tristate.UNDEFINED) return decision.asBoolean();
    return source.hasPermissionLevel(level == 4 ? 2 : level);
  }

  private static Tristate evaluateLuckPermsPermissions(User user, List<String> permissions) {
    if (permissions == null || permissions.isEmpty()) return Tristate.TRUE;
    var permData = user.getCachedData().getPermissionData();
    boolean explicitlyDenied = false;
    for (String permission : permissions) {
      if (permission == null || permission.isEmpty()) return Tristate.TRUE;
      Tristate result = permData.checkPermission(permission);
      if (result == Tristate.TRUE) return Tristate.TRUE;
      if (result == Tristate.FALSE) explicitlyDenied = true;
    }
    return explicitlyDenied ? Tristate.FALSE : Tristate.UNDEFINED;
  }


  public static boolean checkPermission(ServerCommandSource source, int level, String permission) {
    if (permission == null || permission.isEmpty()) return true;
    return checkPermission(source, level, List.of(permission));
  }

  public static boolean checkPermission(ServerPlayerEntity player, String permission) {
    setup();
    if (player == null) return false;
    if (permission == null || permission.isEmpty()) return true;
    return switch (PERMISSION_TYPE) {
      case LUCKPERMS, BUKKIT_PERMISSION_API ->
        checkLuckPermsPermission(player.getCommandSource(), List.of(permission), 2);
      case FABRIC_PERMISSIONS_API -> Permissions.require(permission, 2).test(player.getCommandSource());
      case FTB_RANKS -> {
        var value = FTBRanksAPI.getPermissionValue(player, permission);
        if (value.asBoolean().orElse(false)) yield true;
        Optional<Number> num = value.asNumber();
        yield num.isPresent() && num.get().doubleValue() > 0;
      }
      default -> player.hasPermissionLevel(2);
    };
  }

  public static Object getMetaData(ServerPlayerEntity player, String permission) {
    setup();
    if (player == null || permission == null || permission.isEmpty()) return null;
    return switch (PERMISSION_TYPE) {
      case LUCKPERMS, BUKKIT_PERMISSION_API -> {
        User user = resolveLuckPermsUser(player.getUuid());
        if (user == null) yield null;
        String metaData = user.getCachedData().getMetaData().getMetaValue(permission);
        if (metaData == null) yield null;

        if (CobbleUtils.config.isDebug()) {
          CobbleUtils.LOGGER_RAW.info("MetaData for permission {} is {}", permission, metaData);
        }

        try {
          if (metaData.indexOf('.') >= 0) {
            yield Double.parseDouble(metaData);
          }
          yield Integer.parseInt(metaData);
        } catch (NumberFormatException e) {
          yield metaData;
        }
      }
      default -> null;
    };
  }

  public static boolean checkPermission(ServerPlayerEntity player, int level, String permission) {
    if (permission == null || permission.isEmpty()) return true;
    return checkPermission(player, level, List.of(permission));
  }

  public static boolean checkPermission(ServerPlayerEntity player, int level, List<String> permissions) {
    setup();
    return switch (PERMISSION_TYPE) {
      case LUCKPERMS, BUKKIT_PERMISSION_API -> {
        setup();
        if (luckPermsApi == null) {
          CobbleUtils.LOGGER_RAW.error("LuckPerms not found");
          yield false;
        }
        UserManager userManager = luckPermsApi.getUserManager();

        User user = userManager.getUser(player.getUuid());
        if (user == null) {
          if (CobbleUtils.server != null && CobbleUtils.server.isOnThread()) {
            yield player.hasPermissionLevel(level == 4 ? 2 : level);
          }
          user = userManager.loadUser(player.getUuid()).join();
          if (user == null) {
            CobbleUtils.LOGGER_RAW.error("User not found in LuckPerms");
            yield false;
          }
        }
        Tristate decision = evaluateLuckPermsPermissions(user, permissions);
        if (decision != Tristate.UNDEFINED) yield decision.asBoolean();
        yield player.hasPermissionLevel(level == 4 ? 2 : level);
      }
      case FABRIC_PERMISSIONS_API -> {
        if (permissions == null || permissions.isEmpty()) yield true;
        boolean hasPermission = false;
        for (String permission : permissions) {
          if (permission == null || permission.isEmpty()) yield true;
          if (Permissions.require(permission, level).test(commandSourceCache.get(player.getUuid(), uuid -> player.getCommandSource()))) {
            hasPermission = true;
            break;
          }
        }
        yield hasPermission;
      }
      case FTB_RANKS -> {
        if (player == null) yield false;
        for (String permission : permissions) {
          if (permission == null || permission.isEmpty()) yield true;
          var value = FTBRanksAPI.getPermissionValue(player, permission);
          if (value.asBoolean().orElse(false)) yield true;

          Optional<Number> num = value.asNumber();
          if (num.isPresent() && num.get().doubleValue() > 0) yield true;
        }
        yield player.hasPermissionLevel(level == 4 ? 2 : level);
      }
      default -> player.hasPermissionLevel(level);
    };
  }

  /**
   * Returns the raw string value for a metadata key, or {@code defaultValue} if missing.
   *
   * @param player       target player
   * @param key          metadata key
   * @param defaultValue fallback value
   * @return metadata value or {@code defaultValue}
   */
  public static String getMetaString(ServerPlayerEntity player, String key, String defaultValue) {
    Object raw = getMetaData(player, key);
    return raw != null ? String.valueOf(raw) : defaultValue;
  }

  /**
   * Returns the {@code double} value for a metadata key, or {@code defaultValue} if missing or non-numeric.
   *
   * @param player       target player
   * @param key          metadata key
   * @param defaultValue fallback value
   * @return parsed numeric value or {@code defaultValue}
   */
  public static double getMetaDouble(ServerPlayerEntity player, String key, double defaultValue) {
    Object raw = getMetaData(player, key);
    if (raw instanceof Number number) {
      double value = number.doubleValue();
      return Double.isFinite(value) ? value : defaultValue;
    }
    if (raw instanceof String str) {
      try {
        double value = Double.parseDouble(str.trim());
        return Double.isFinite(value) ? value : defaultValue;
      } catch (NumberFormatException ignored) {
        return defaultValue;
      }
    }
    return defaultValue;
  }

  /**
   * Returns the {@code long} value for a metadata key, or {@code defaultValue} if missing or non-numeric.
   *
   * @param player       target player
   * @param key          metadata key
   * @param defaultValue fallback value
   * @return parsed long value or {@code defaultValue}
   */
  public static long getMetaLong(ServerPlayerEntity player, String key, long defaultValue) {
    Object raw = getMetaData(player, key);
    if (raw instanceof Number number) return number.longValue();
    if (raw instanceof String str) {
      try {
        return Long.parseLong(str.trim());
      } catch (NumberFormatException ignored) {
        return defaultValue;
      }
    }
    return defaultValue;
  }

  /**
   * Resolves the expiration timestamp (epoch millis) of an active permission node on the player
   * (including inherited group nodes). Returns {@code -1L} if permanent and {@code 0L} if not present.
   *
   * @param player     target player
   * @param permission permission node key
   * @return expiry epoch millis, {@code -1L} for permanent, or {@code 0L} if absent
   */
  public static long getPermissionExpiryMillis(ServerPlayerEntity player, String permission) {
    if (player == null || permission == null || permission.isEmpty()) return 0L;
    Collection<Node> nodes = getCachedInheritedNodes(player.getUuid());
    if (nodes.isEmpty()) return 0L;
    long now = System.currentTimeMillis();
    Set<String> deniedKeys = collectDeniedKeys(nodes, now);
    if (deniedKeys.contains(permission.toLowerCase(Locale.ROOT))) return 0L;
    long bestExpiry = 0L;
    boolean found = false;
    for (Node node : nodes) {
      if (!node.getValue() || !permission.equalsIgnoreCase(node.getKey())) continue;
      long expiry = extractExpiryMillis(node, now);
      if (expiry == 0L) continue;
      if (expiry < 0L) return -1L;
      if (!found || expiry > bestExpiry) {
        bestExpiry = expiry;
        found = true;
      }
    }
    return found ? bestExpiry : 0L;
  }

  /**
   * Resolves the expiration timestamp (epoch millis) of an active metadata key on the player
   * (including inherited group metadata). Returns {@code -1L} if permanent and {@code 0L} if not present.
   *
   * @param player  target player
   * @param metaKey metadata key
   * @return expiry epoch millis, {@code -1L} for permanent, or {@code 0L} if absent
   */
  public static long getMetaExpiryMillis(ServerPlayerEntity player, String metaKey) {
    if (player == null || metaKey == null || metaKey.isEmpty()) return 0L;
    Collection<Node> nodes = getCachedInheritedNodes(player.getUuid());
    if (nodes.isEmpty()) return 0L;
    long now = System.currentTimeMillis();
    long bestExpiry = 0L;
    boolean found = false;
    for (Node node : nodes) {
      if (!node.getValue() || node.getType() != NodeType.META) continue;
      MetaNode metaNode = NodeType.META.cast(node);
      if (!metaKey.equalsIgnoreCase(metaNode.getMetaKey())) continue;
      long expiry = extractExpiryMillis(node, now);
      if (expiry == 0L) continue;
      if (expiry < 0L) return -1L;
      if (!found || expiry > bestExpiry) {
        bestExpiry = expiry;
        found = true;
      }
    }
    return found ? bestExpiry : 0L;
  }

  /**
   * Returns all active LuckPerms metadata entries whose key starts with {@code prefix},
   * keeping the highest numeric value (or latest entry) per key along with its expiration timestamp.
   *
   * @param player target player
   * @param prefix metadata key prefix (e.g. {@code "ultraboosters.boost."})
   * @return list of matching active {@link PermissionNodeInfo} entries
   */
  public static List<PermissionNodeInfo> getActiveMetaByPrefix(ServerPlayerEntity player, String prefix) {
    if (player == null || prefix == null || prefix.isEmpty()) return Collections.emptyList();
    Collection<Node> nodes = getCachedInheritedNodes(player.getUuid());
    if (nodes.isEmpty()) return Collections.emptyList();
    String lowerPrefix = prefix.toLowerCase(Locale.ROOT);
    long now = System.currentTimeMillis();
    Map<String, PermissionNodeInfo> bestByKey = new HashMap<>();
    for (Node node : nodes) {
      if (!node.getValue() || node.getType() != NodeType.META) continue;
      MetaNode metaNode = NodeType.META.cast(node);
      String key = metaNode.getMetaKey();
      if (key == null || !key.toLowerCase(Locale.ROOT).startsWith(lowerPrefix)) continue;
      long expiry = extractExpiryMillis(node, now);
      if (expiry == 0L) continue;
      PermissionNodeInfo candidate = new PermissionNodeInfo(key, metaNode.getMetaValue(), expiry);
      PermissionNodeInfo existing = bestByKey.get(key);
      if (existing == null || isBetterNumericEntry(candidate, existing)) {
        bestByKey.put(key, candidate);
      }
    }
    return bestByKey.isEmpty() ? Collections.emptyList() : new ArrayList<>(bestByKey.values());
  }

  /**
   * Scans active LuckPerms permission nodes starting with {@code prefix} (e.g. {@code "ultraboosters.boost.shiny."})
   * and returns the one with the highest numeric suffix plus its expiration timestamp.
   *
   * @param player target player
   * @param prefix permission node prefix ending before the numeric suffix
   * @return strongest matching entry if present
   */
  public static Optional<PermissionNodeInfo> getHighestPermissionNumeric(ServerPlayerEntity player, String prefix) {
    if (player == null || prefix == null || prefix.isEmpty()) return Optional.empty();
    Collection<Node> nodes = getCachedInheritedNodes(player.getUuid());
    if (nodes.isEmpty()) return Optional.empty();
    String lowerPrefix = prefix.toLowerCase(Locale.ROOT);
    long now = System.currentTimeMillis();
    Set<String> deniedKeys = collectDeniedKeys(nodes, now);
    PermissionNodeInfo best = null;
    for (Node node : nodes) {
      if (!node.getValue()) continue;
      String key = node.getKey();
      if (key == null || key.length() <= prefix.length() || !key.toLowerCase(Locale.ROOT).startsWith(lowerPrefix)) continue;
      if (deniedKeys.contains(key.toLowerCase(Locale.ROOT))) continue;
      String suffix = key.substring(prefix.length());
      double parsed = parseFiniteDouble(suffix);
      if (Double.isNaN(parsed)) continue;
      long expiry = extractExpiryMillis(node, now);
      if (expiry == 0L) continue;
      PermissionNodeInfo candidate = new PermissionNodeInfo(key, suffix, expiry);
      if (best == null || isBetterNumericEntry(candidate, best)) {
        best = candidate;
      }
    }
    return Optional.ofNullable(best);
  }

  /**
   * Performs a single cached scan over all active LuckPerms nodes starting with {@code prefix}
   * formatted as {@code <prefix><id>.<number>} (e.g. {@code "ultraboosters.boost.shiny.2.5"})
   * and returns the strongest entry per {@code id} along with its expiration timestamp.
   *
   * @param player target player
   * @param prefix base prefix ending with a dot before the logical ID segment
   * @return map of normalized IDs to their strongest active {@link PermissionNodeInfo}
   */
  public static Map<String, PermissionNodeInfo> getHighestPermissionsByPrefix(ServerPlayerEntity player, String prefix) {
    if (player == null || prefix == null || prefix.isEmpty()) return Collections.emptyMap();
    Collection<Node> nodes = getCachedInheritedNodes(player.getUuid());
    if (nodes.isEmpty()) return Collections.emptyMap();
    String lowerPrefix = prefix.toLowerCase(Locale.ROOT);
    long now = System.currentTimeMillis();
    Set<String> deniedKeys = collectDeniedKeys(nodes, now);
    Map<String, PermissionNodeInfo> bestById = new HashMap<>();
    int prefixLen = prefix.length();
    for (Node node : nodes) {
      if (!node.getValue()) continue;
      String key = node.getKey();
      if (key == null || key.length() <= prefixLen || !key.toLowerCase(Locale.ROOT).startsWith(lowerPrefix)) continue;
      if (deniedKeys.contains(key.toLowerCase(Locale.ROOT))) continue;
      String remainder = key.substring(prefixLen);
      int dotIndex = remainder.indexOf('.');
      if (dotIndex <= 0 || dotIndex >= remainder.length() - 1) continue;
      String id = remainder.substring(0, dotIndex).toLowerCase(Locale.ROOT);
      String suffix = remainder.substring(dotIndex + 1);
      if (Double.isNaN(parseFiniteDouble(suffix))) continue;
      long expiry = extractExpiryMillis(node, now);
      if (expiry == 0L) continue;
      PermissionNodeInfo candidate = new PermissionNodeInfo(key, suffix, expiry);
      PermissionNodeInfo existing = bestById.get(id);
      if (existing == null || isBetterNumericEntry(candidate, existing)) {
        bestById.put(id, candidate);
      }
    }
    return bestById.isEmpty() ? Collections.emptyMap() : bestById;
  }

  /**
   * Scans active LuckPerms nodes starting with {@code prefix} ONCE and merges both metadata entries
   * ({@code <prefix><id> = <number>}) and numeric permission entries ({@code <prefix><id>.<number>})
   * into a single map of strongest active {@link PermissionNodeInfo} values per normalized ID.
   *
   * @param player target player
   * @param prefix base prefix ending with a dot before the logical ID segment
   * @return map of normalized IDs to their strongest active entry
   */
  public static Map<String, PermissionNodeInfo> getActiveBoostNodes(ServerPlayerEntity player, String prefix) {
    if (player == null || prefix == null || prefix.isEmpty()) return Collections.emptyMap();
    Collection<Node> nodes = getCachedInheritedNodes(player.getUuid());
    if (nodes.isEmpty()) return Collections.emptyMap();
    String lowerPrefix = prefix.toLowerCase(Locale.ROOT);
    long now = System.currentTimeMillis();
    Set<String> deniedKeys = collectDeniedKeys(nodes, now);
    Map<String, PermissionNodeInfo> bestById = new HashMap<>();
    int prefixLen = prefix.length();
    for (Node node : nodes) {
      if (!node.getValue()) continue;
      String id;
      String rawKey;
      String rawValue;
      if (node.getType() == NodeType.META) {
        MetaNode metaNode = NodeType.META.cast(node);
        rawKey = metaNode.getMetaKey();
        if (rawKey == null || rawKey.length() <= prefixLen || !rawKey.toLowerCase(Locale.ROOT).startsWith(lowerPrefix)) continue;
        id = rawKey.substring(prefixLen).toLowerCase(Locale.ROOT);
        rawValue = metaNode.getMetaValue();
      } else {
        rawKey = node.getKey();
        if (rawKey == null || rawKey.length() <= prefixLen || !rawKey.toLowerCase(Locale.ROOT).startsWith(lowerPrefix)) continue;
        if (deniedKeys.contains(rawKey.toLowerCase(Locale.ROOT))) continue;
        String remainder = rawKey.substring(prefixLen);
        int dotIndex = remainder.indexOf('.');
        if (dotIndex <= 0 || dotIndex >= remainder.length() - 1) continue;
        id = remainder.substring(0, dotIndex).toLowerCase(Locale.ROOT);
        rawValue = remainder.substring(dotIndex + 1);
      }
      if (Double.isNaN(parseFiniteDouble(rawValue))) continue;
      long expiry = extractExpiryMillis(node, now);
      if (expiry == 0L) continue;
      PermissionNodeInfo candidate = new PermissionNodeInfo(rawKey, rawValue, expiry);
      PermissionNodeInfo existing = bestById.get(id);
      if (existing == null || isBetterNumericEntry(candidate, existing)) {
        bestById.put(id, candidate);
      }
    }
    return bestById.isEmpty() ? Collections.emptyMap() : bestById;
  }

  private static Set<String> collectDeniedKeys(Collection<Node> nodes, long nowMillis) {
    Set<String> denied = null;
    for (Node node : nodes) {
      if (node.getValue() || node.getType() == NodeType.META) continue;
      if (extractExpiryMillis(node, nowMillis) == 0L) continue;
      String key = node.getKey();
      if (key == null || key.isEmpty()) continue;
      if (denied == null) denied = new HashSet<>();
      denied.add(key.toLowerCase(Locale.ROOT));
    }
    return denied == null ? Collections.emptySet() : denied;
  }

  private static Collection<Node> getCachedInheritedNodes(UUID playerUuid) {
    setup();
    if (playerUuid == null) return Collections.emptyList();
    if (PERMISSION_TYPE != Permission.LUCKPERMS && PERMISSION_TYPE != Permission.BUKKIT_PERMISSION_API) {
      return Collections.emptyList();
    }
    Collection<Node> cached = inheritedNodesCache.getIfPresent(playerUuid);
    if (cached != null) return cached;
    User user = resolveLuckPermsUser(playerUuid);
    if (user == null) return Collections.emptyList();
    Collection<Node> resolved = Collections.unmodifiableList(
      new ArrayList<>(user.resolveInheritedNodes(resolveQueryOptions(user)))
    );
    inheritedNodesCache.put(playerUuid, resolved);
    return resolved;
  }

  private static QueryOptions resolveQueryOptions(User user) {
    if (luckPermsApi != null && user != null) {
      try {
        Optional<QueryOptions> active = luckPermsApi.getContextManager().getQueryOptions(user);
        if (active.isPresent()) return active.get();
      } catch (Exception | NoClassDefFoundError ignored) {
      }
    }
    return QueryOptions.defaultContextualOptions();
  }

  private static double parseFiniteDouble(String raw) {
    if (raw == null || raw.isBlank()) return Double.NaN;
    try {
      double value = Double.parseDouble(raw.trim());
      return Double.isFinite(value) ? value : Double.NaN;
    } catch (NumberFormatException ignored) {
      return Double.NaN;
    }
  }

  private static User resolveLuckPermsUser(UUID playerUuid) {
    setup();
    if (playerUuid == null) return null;
    if (PERMISSION_TYPE != Permission.LUCKPERMS && PERMISSION_TYPE != Permission.BUKKIT_PERMISSION_API) {
      return null;
    }
    if (luckPermsApi == null) return null;
    UserManager userManager = luckPermsApi.getUserManager();
    return userManager.getUser(playerUuid);
  }

  private static long extractExpiryMillis(Node node, long nowMillis) {
    if (!node.hasExpiry()) return -1L;
    Instant expiry = node.getExpiry();
    if (expiry == null) return -1L;
    long millis = expiry.toEpochMilli();
    return millis > nowMillis ? millis : 0L;
  }

  private static boolean isBetterNumericEntry(PermissionNodeInfo candidate, PermissionNodeInfo existing) {
    double candidateVal = candidate.asDouble(Double.NEGATIVE_INFINITY);
    double existingVal = existing.asDouble(Double.NEGATIVE_INFINITY);
    if (candidateVal != existingVal) return candidateVal > existingVal;
    if (candidate.isPermanent() != existing.isPermanent()) return candidate.isPermanent();
    return candidate.expiresAtMillis() > existing.expiresAtMillis();
  }

  public static boolean checkPermission(UUID playerUUID, int level, String permission) {
    setup();
    switch (PERMISSION_TYPE) {
      case LUCKPERMS, BUKKIT_PERMISSION_API -> {
        setup();
        if (luckPermsApi == null) {
          CobbleUtils.LOGGER_RAW.error("LuckPerms not found");
          return false;
        }
        UserManager userManager = luckPermsApi.getUserManager();

        User user = userManager.getUser(playerUUID);
        if (user == null) {
          user = userManager.loadUser(playerUUID).join();
          if (user == null) {
            CobbleUtils.LOGGER_RAW.error("User not found in LuckPerms");
            return false;
          }
        }
        if (permission == null || permission.isEmpty()) return true;
        return user.getCachedData().getPermissionData().checkPermission(permission).asBoolean();
        // No podemos comprobar el level sin un ServerPlayerEntity
      }
      default -> {
        // No podemos comprobar sin un ServerPlayerEntity
        return false;
      }
    }
  }
}
