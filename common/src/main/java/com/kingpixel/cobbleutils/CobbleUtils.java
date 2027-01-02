package com.kingpixel.cobbleutils;

import com.cobblemon.mod.common.api.properties.CustomPokemonProperty;
import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import com.google.gson.JsonObject;
import com.kingpixel.cobbleutils.Model.Animations.core.AnimationQueue;
import com.kingpixel.cobbleutils.Model.DataBaseConfig;
import com.kingpixel.cobbleutils.Model.DataBaseType;
import com.kingpixel.cobbleutils.Model.Location;
import com.kingpixel.cobbleutils.Model.properties.*;
import com.kingpixel.cobbleutils.command.CommandTree;
import com.kingpixel.cobbleutils.command.suggests.CobbleUtilsSuggests;
import com.kingpixel.cobbleutils.config.AdvancedRewardsConfig;
import com.kingpixel.cobbleutils.config.Config;
import com.kingpixel.cobbleutils.config.Lang;
import com.kingpixel.cobbleutils.config.RewardsConfig;
import com.kingpixel.cobbleutils.database.DataBaseFactory;
import com.kingpixel.cobbleutils.database.blocks.ChunkBlockStorageManager;
import com.kingpixel.cobbleutils.database.users.DataBaseUsers;
import com.kingpixel.cobbleutils.database.users.UserModel;
import com.kingpixel.cobbleutils.events.CobbleUtilsEvents;
import com.kingpixel.cobbleutils.events.ItemRightClickEvents;
import com.kingpixel.cobbleutils.tasks.RegistryTasks;
import com.kingpixel.cobbleutils.util.*;
import com.kingpixel.cobbleutils.util.async.AsyncContext;
import com.kingpixel.cobbleutils.util.async.UtilsAsync;
import com.kingpixel.cobbleutils.util.mongodb.MongoDBService;
import com.kingpixel.cobbleutils.util.redis.RedisManager;
import com.kingpixel.cobbleutils.util.redis.RedisService;
import com.kingpixel.cobbleutils.util.redis.handlers.RedisMessageHandler;
import com.kingpixel.cobbleutils.util.redis.handlers.RedisTeleportHandler;
import com.kingpixel.cobbleutils.util.redis.handlers.RedisUserCacheHandler;
import com.kingpixel.cobbleutils.util.sql.SQLService;
import com.pokeskies.fabricpluginmessaging.PluginMessageEvent;
import com.pokeskies.fabricpluginmessaging.PluginMessagePacket;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.architectury.event.events.common.InteractionEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.platform.Mod;
import dev.architectury.platform.Platform;
import lombok.Getter;
import lombok.Setter;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

public class CobbleUtils {
  public static final String MOD_ID = "cobbleutils";
  public static final String MOD_NAME = "CobbleUtils";
  public static final String PATH = getPathMod().toString();
  public static final String PATH_LANG = getPathMod().resolve("lang").toString();

  @Deprecated(forRemoval = true)
  public static final UtilsLogger LOGGER = new UtilsLogger();
  public static final Logger LOGGER_RAW = UtilsLogger.getLogger(MOD_NAME);

  @Setter
  @Getter
  private static @Nullable String serverName = "default";
  @Setter
  @Getter
  private static List<String> proxyServers = new ArrayList<>();
  @Getter
  private static final Map<String, List<String>> serverWorlds = new ConcurrentHashMap<>();
  public static CommandRegistryAccess commandRegistryAccess;
  public static MinecraftServer server;
  public static Config config = new Config();
  public static RewardsConfig rewardsConfig = new RewardsConfig();
  public static AdvancedRewardsConfig advancedRewardsConfig = new AdvancedRewardsConfig();
  public static SpawnRates spawnRates = new SpawnRates();

  public static final AsyncContext ASYNC = UtilsAsync.createContext(MOD_ID, MOD_NAME, 1, 4);
  public static Lang language = new Lang();
  public static RedisManager redisManager;

  public static void init() {
    try {
      Class.forName("org.bson.conversions.Bson");
    } catch (ClassNotFoundException e) {
      LOGGER_RAW.warn("Bson library class not found, MongoDB features might be limited.", e);
    }
    try {
      server = (MinecraftServer) FabricLoader.getInstance().getGameInstance();
    } catch (Exception e) {
      LOGGER_RAW.warn("[CobbleUtils] FabricLoader.getGameInstance() is not a MinecraftServer yet (expected during early initialization). Server instance will be bound on server start.");
    }
    tasks();
    events();
    // TM ObtainMethod registration migrated to UltraDatapacksPlus.
  }

  public static void load() {
    files();
    sign();
    try {
      if (config.isGtsSupport()) {
        new CobbleUtilsBridgeGTS();
      }
    } catch (NoClassDefFoundError | NoSuchMethodError | Exception e) {
      LOGGER_RAW.error("================================================================================");
      LOGGER_RAW.error("[CobbleUtils] Failed to initialize GTS economy provider!");
      LOGGER_RAW.error("  Cause: {}", e.getMessage());
      LOGGER_RAW.error("  💡 Troubleshooting / Solution:");
      LOGGER_RAW.error("   - 'gtsSupport' is set to true in config.json, but the GTS mod is missing or incompatible.");
      LOGGER_RAW.error("   - If you do not use GTS, set '\"gtsSupport\": false' in config/cobbleutils/config.json.");
      LOGGER_RAW.error("   - If you do use GTS, ensure the correct version of GTS for Minecraft 1.21.1 is installed.");
      LOGGER_RAW.error("================================================================================");
    }
  }

  private static void tasks() {
    RegistryTasks.register();
  }

  private static void files() {
    config.init();
    if (config.getServer() != null && !config.getServer().isEmpty()) {
      setServerName(config.getServer());
    }
    language.init();
    rewardsConfig.init();
    advancedRewardsConfig.init();
    try {
      DataBaseFactory.init(config.getDatabase());
    } catch (Exception e) {
      LOGGER_RAW.error("================================================================================");
      LOGGER_RAW.error("[CobbleUtils] CRITICAL: Database connection failed [Type: {}]!",
          config.getDatabase() != null ? config.getDatabase().getType() : "null");
      LOGGER_RAW.error("  Cause: {}", e.getMessage(), e);
      LOGGER_RAW.error("  💡 Troubleshooting / Solution:");
      LOGGER_RAW.error("   1. Verify database credentials in config/cobbleutils/config.json:");
      LOGGER_RAW.error("      - Host, port, user, password, and database name.");
      LOGGER_RAW.error("      - Ensure database server is online and firewall allows the connection.");
      LOGGER_RAW.error("   2. For SQLite/H2: Verify server process has filesystem write permissions.");
      LOGGER_RAW.error("   3. Fallback: You can set \"type\": \"JSON\" in config.json to run locally with JSON files.");
      LOGGER_RAW.error("   4. CobbleUtils is falling back to local JSON database for this session to keep the server running.");
      LOGGER_RAW.error("================================================================================");
      try {
        LOGGER_RAW.warn("[CobbleUtils] Initializing local JSON database fallback...");
        DataBaseConfig fallback = new DataBaseConfig();
        fallback.setType(DataBaseType.JSON);
        DataBaseFactory.init(fallback);
      } catch (Exception fallbackEx) {
        LOGGER_RAW.error("[CobbleUtils] Failed to initialize fallback JSON database: {}", fallbackEx.getMessage());
      }
    }
    UtilsFile.extractWiki(CobbleUtils.class, getPathMod());
  }

  private static void sign() {
    info(MOD_ID, "CobbleUtils");
    LOGGER_RAW.info(
        "§e| §6Supported economies: Impactor, BlanketEconomy, CobbleDollars, SDMEconomy, PebbleEconomy and Vault");
    LOGGER_RAW.info("§e+-------------------------------+");
  }

  public static void info(String identifier, String github) {
    info(identifier, null, github);
  }

  public static void info(String identifier, String version, String github) {
    String finalVersion = version;
    String finalName = identifier;
    String authors = "Zonary123";

    Mod mod = Platform.getMods().stream()
      .filter(m -> m.getModId().equalsIgnoreCase(identifier) || m.getName().equalsIgnoreCase(identifier))
      .findFirst()
      .orElse(null);

    if (mod != null) {
      if (mod.getVersion() != null && !mod.getVersion().isBlank()) {
        finalVersion = mod.getVersion();
      }
      if (mod.getName() != null && !mod.getName().isBlank()) {
        finalName = mod.getName();
      }
      if (mod.getAuthors() != null && !mod.getAuthors().isEmpty()) {
        authors = String.join(", ", mod.getAuthors());
      }
    }

    if (finalVersion == null || finalVersion.isBlank()) {
      finalVersion = "unknown";
    }

    String website = (github != null && (github.startsWith("http://") || github.startsWith("https://")))
      ? github
      : "https://github.com/Zonary123/" + github;
    String support = website.endsWith("/") ? website + "issues" : website + "/issues";

    LOGGER_RAW.info("§e+-------------------------------+");
    LOGGER_RAW.info("§e| §6" + finalName);
    LOGGER_RAW.info("§e+-------------------------------+");
    LOGGER_RAW.info("§e| §6Version: §e" + finalVersion);
    LOGGER_RAW.info("§e| §6Author: §e" + authors);
    LOGGER_RAW.info("§e| §6Website: §9" + website);
    LOGGER_RAW.info("§e| §6Discord: §9https://discord.com/invite/fKNc7FnXpa");
    LOGGER_RAW.info("§e| §6Support: §9" + support);
    LOGGER_RAW.info("§e| §6Donate: §9https://ko-fi.com/zonary123");
    LOGGER_RAW.info("§e+-------------------------------+");
  }

  private static void events() {
    files();
    ChatPrompt.init();
    try {
      if (config.isRedisMessaging()) {
        redisManager = config.getRedis().getManager();
        redisManager.registerHandler(new RedisMessageHandler());
        redisManager.registerHandler(new RedisTeleportHandler());
        redisManager.registerHandler(new RedisUserCacheHandler());
      }
    } catch (NoClassDefFoundError | NoSuchMethodError | Exception e) {
      LOGGER_RAW.error("================================================================================");
      LOGGER_RAW.error("[CobbleUtils] Failed to initialize Redis messaging!");
      LOGGER_RAW.error("  Cause: {}", e.getMessage());
      LOGGER_RAW.error("  💡 Troubleshooting / Solution:");
      LOGGER_RAW.error("   1. Check your Redis server host, port, and password in config/cobbleutils/config.json under 'redis'.");
      LOGGER_RAW.error("   2. Verify that your Redis server is online and reachable from this host.");
      LOGGER_RAW.error("   3. If you run a single server (no velocity/bungee proxy cluster), set '\"redisMessaging\": false' in config.json.");
      LOGGER_RAW.error("================================================================================");
    }

    try {
      PluginMessageEvent.EVENT.register((packet, context) -> {
        try {
          ByteArrayDataInput input = ByteStreams.newDataInput(packet.getData());
          String subChannel = input.readUTF();
          if ("GetServer".equals(subChannel)) {
            String name = input.readUTF();
            if (name != null && !name.equalsIgnoreCase(getServerName())) {
              setServerName(name);
              if (config != null) {
                config.setServer(name);
              }
              LOGGER_RAW.info("Server name automatically updated from Proxy: " + name);
            }
          } else if ("GetServers".equals(subChannel)) {
            String rawServers = input.readUTF();
            List<String> list = Arrays.stream(rawServers.split(",\\s*")).toList();
            setProxyServers(list);
            LOGGER_RAW.info("Proxy servers automatically fetched: " + list);
          }
        } catch (Exception e) {
          LOGGER_RAW.error("Failed to parse incoming plugin message: " + e.getMessage());
        }
      });
    } catch (Throwable e) {
      LOGGER_RAW.warn("PluginMessageEvent not registered: " + e.getMessage());
    }

    LifecycleEvent.SERVER_STARTING.register(server -> {
      CobbleUtils.server = server;
      ChunkBlockStorageManager.init(server);
    });

    LifecycleEvent.SERVER_STARTED.register(server -> {
      spawnRates.init();
      load();
      CobbleUtilsSuggests.SUGGESTS_PLAYER_OFFLINE_AND_ONLINE.refreshIfNeeded();
      if (config.isRedisMessaging()) {
        try {
          RedisTeleportHandler.publishWorlds();
          RedisTeleportHandler.requestWorlds();
        } catch (Throwable t) {
          LOGGER_RAW.error("Failed to publish/request worlds over Redis: " + t.getMessage());
        }
      }
    });

    LifecycleEvent.SERVER_STOPPING.register(server1 -> {
      try {
        ChunkBlockStorageManager.shutdownAsync();
      } catch (Exception e) {
        LOGGER_RAW.error("Error staging ChunkBlockStorageManager data: ", e);
      }
    });

    LifecycleEvent.SERVER_STOPPED.register(server -> {
      LOGGER_RAW.info("[SERVER_STOPPED] Initiating global shutdown sequence...");

      try {
        LOGGER_RAW.info("Flushing and closing shared multi-mod thread pools (UtilsAsync)...");
        UtilsAsync.shutdownAll();
      } catch (Exception e) {
        LOGGER_RAW.error("Error shutting down global UtilsAsync: ", e);
      }

      LOGGER_RAW.info("Closing core database connections...");
      try {
        RedisService.shutdown();
      } catch (Exception ignored) {
      }

      try {
        MongoDBService.shutdown();
      } catch (Exception ignored) {
      }

      try {
        SQLService.shutdown();
      } catch (Exception ignored) {
      }

      LOGGER_RAW.info("CobbleUtils backup and database services closed successfully.");
    });

    PlayerEvent.PLAYER_JOIN.register((player) -> {
      if (serverName == null || "default".equalsIgnoreCase(serverName)
          || "ExampleServer".equalsIgnoreCase(serverName)) {
        try {
          ByteArrayDataOutput output = ByteStreams.newDataOutput();
          output.writeUTF("GetServer");
          ServerPlayNetworking.send(player, new PluginMessagePacket(output.toByteArray()));
        } catch (Throwable e) {
          LOGGER_RAW.error("Failed to request server name from proxy for player " + player.getName().getString(), e);
        }
      }

      if (proxyServers.isEmpty()) {
        try {
          ByteArrayDataOutput output = ByteStreams.newDataOutput();
          output.writeUTF("GetServers");
          ServerPlayNetworking.send(player, new PluginMessagePacket(output.toByteArray()));
        } catch (Throwable e) {
          LOGGER_RAW.error("Failed to request servers from proxy for player " + player.getName().getString(), e);
        }
      }

      runAsync(() -> {
        try {
          UserModel user = DataBaseFactory.users().findUserByUUID(player.getUuid());
          if (user == null) {
            user = new UserModel(player);
          }
          user.connect(player);
          user.fix();
          DataBaseFactory.users().save(user);
          DataBaseUsers.USERS.put(player.getUuid(), user);

          Location location = RedisTeleportHandler.LOCATION_CACHE.getIfPresent(player.getUuid());
          if (location != null) {
            RedisTeleportHandler.LOCATION_CACHE.invalidate(player.getUuid());
            location.teleportToNoCrossServer(player);
          } else if (config.isRedisMessaging() && redisManager != null) {
            try {
              JsonObject state = redisManager.getState("teleport:" + player.getUuid().toString());
              if (state != null) {
                redisManager.deleteState("teleport:" + player.getUuid().toString());
                JsonObject loc = state.getAsJsonObject("location");
                Location locModel = new Location();
                locModel.setWorld(loc.get("world").getAsString());
                locModel.setX(loc.get("x").getAsDouble());
                locModel.setY(loc.get("y").getAsDouble());
                locModel.setZ(loc.get("z").getAsDouble());
                locModel.setYaw(loc.get("yaw").getAsFloat());
                locModel.setPitch(loc.get("pitch").getAsFloat());
                locModel.setServer(state.get("server").getAsString());
                locModel.teleportToNoCrossServer(player);
              }
            } catch (Exception e) {
              LOGGER_RAW.error("Failed to check Redis teleport state for " + player.getName().getString(), e);
            }
          }
        } catch (Exception e) {
          LOGGER_RAW.error("Failed to process PLAYER_JOIN asynchronously for " + player.getName().getString(), e);
        }
      });
    });

    PlayerEvent.PLAYER_QUIT.register((player) -> {
      ChatPrompt.cancel(player.getUuid());
      AnimationQueue.clearQueue(player.getUuid());
      runAsync(() -> {
        try {
          DataBaseFactory.users().disconnected(player);
          DataBaseFactory.users().removeIfNecessary(player.getUuid());
        } catch (Exception e) {
          LOGGER_RAW.error("Failed to process PLAYER_QUIT asynchronously for " + player.getName().getString(), e);
        }
      });
    });

    CommandRegistrationEvent.EVENT.register((dispatcher, registry, selection) -> {
      CustomPokemonProperty.Companion.register(MinIvsPropertyType.INSTANCE);
      CustomPokemonProperty.Companion.register(LegendaryPropertyType.INSTANCE);
      CustomPokemonProperty.Companion.register(IvsPropertyType.INSTANCE);
      CustomPokemonProperty.Companion.register(EvsPropertyType.INSTANCE);
      CustomPokemonProperty.Companion.register(RandomSpeciesPropertyType.INSTANCE);
      CommandTree.register(dispatcher, registry);
      commandRegistryAccess = registry;
    });

    InteractionEvent.RIGHT_CLICK_ITEM.register(ItemRightClickEvents::register);
    CobbleUtilsEvents.register();
  }

  public static void shutdownAndAwait(ExecutorService executor) {
    if (executor == null || executor.isShutdown()) {
      return;
    }
    executor.shutdown();
    try {
      if (!executor.awaitTermination(3, TimeUnit.SECONDS)) {
        LOGGER_RAW.warn("An executor did not terminate within 3 seconds, forcing hard shutdown...");
        executor.shutdownNow();
      }
    } catch (InterruptedException e) {
      LOGGER_RAW.error("Executor shutdown process was interrupted, forcing immediate shutdown.");
      executor.shutdownNow();
      Thread.currentThread().interrupt();
    }
  }

  public static CompletableFuture<Void> runAsync(Runnable runnable) {
    return ASYNC.runAsync(runnable);
  }

  public static CompletableFuture<Void> runAsync(Runnable runnable, ExecutorService executor) {
    return ASYNC.runAsync(runnable);
  }

  public static Path getPath() {
    return Platform.getConfigFolder();
  }

  public static Path getPathMod() {
    try {
      return Platform.getConfigFolder().resolve(MOD_ID);
    } catch (Throwable ignored) {
      return Path.of("config", MOD_ID);
    }
  }

  /**
   * Checks whether Redis messaging is fully configured, initialized, and
   * currently connected.
   *
   * @return true if Redis messaging is enabled and active.
   */
  public static boolean isRedisAvailable() {
    return config != null && config.isRedisMessaging() && redisManager != null && redisManager.getConnected().get();
  }
}