package com.kingpixel.cobbleutils.api;

import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.Model.EconomyUse;
import com.kingpixel.cobbleutils.Model.ParsedMoney;
import com.kingpixel.cobbleutils.Model.Priority;
import com.kingpixel.cobbleutils.Model.PriorityEconomy;
import com.kingpixel.cobbleutils.util.economys.v1.*;
import lombok.Data;
import lombok.Getter;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Public facade for interacting with supported economy providers (e.g. Impactor, Vault,
 * CobbleDollars, UltraEconomy, PebbleEconomy, BEconomy, SDM Economy).
 *
 * @author Carlos Varas Alonso - 05/11/2024 23:58
 */
@Data
public class EconomyApi {
  @Getter
  private static final Set<EconomyAbstract> economys = ConcurrentHashMap.newKeySet();
  @Getter
  private static final Set<String> registeredEconomies = ConcurrentHashMap.newKeySet();
  @Getter
  private static final Set<String> knownEconomyIds = ConcurrentHashMap.newKeySet();

  static {
    knownEconomyIds.addAll(Set.of(
      "IMPACTOR",
      "VAULT",
      "COBBLE_DOLLARS",
      "PEBBLE_ECONOMY",
      "BECONOMY",
      "SDM_ECONOMY",
      "ULTRA_ECONOMY"
    ));
  }

  /**
   * Initialize and refresh available economy types.
   */
  public static void setEconomyType() {
    Set<EconomyAbstract> candidates = new HashSet<>();
    candidates.add(new UltraEEconomy());
    candidates.add(new ImpactorEconomy());
    candidates.add(new CobbleDollarsEconomy());
    candidates.add(new BeEconomy());
    candidates.add(new PebbleEconomy());
    candidates.add(new SDMEconomy());
    candidates.add(new VaultEconomy());

    candidates.removeIf(economy -> {
      try {
        if (economy.isPresent()) {
          CobbleUtils.LOGGER_RAW.info("Economy found: {}", economy.getIdentify());
          return false;
        } else {
          CobbleUtils.LOGGER_RAW.info("Economy not found: {}", economy.getIdentify());
          return true;
        }
      } catch (NoClassDefFoundError | IncompatibleClassChangeError | Exception e) {
        CobbleUtils.LOGGER_RAW.info("Economy not found: {}", economy.getIdentify());
        return true;
      }
    });

    economys.clear();
    economys.addAll(candidates);
    registeredEconomies.clear();
    for (EconomyAbstract eco : candidates) {
      if (eco != null && eco.getIdentify() != null) {
        registeredEconomies.add(eco.getIdentify().toUpperCase());
        knownEconomyIds.add(eco.getIdentify().toUpperCase());
      }
    }
  }


  private static EconomyAbstract getEconomy(String economyId) {
    if (economys.isEmpty()) {
      setEconomyType();
    }

    List<EconomyAbstract> snapshot = economys.stream()
      .filter(Objects::nonNull)
      .toList();

    if (snapshot.isEmpty()) {
      throw new RuntimeException("You dont have any economys, Supported: " +
        "BeEconomy, CobbleDollarsEconomy, ImpactorEconomy, PebbleEconomy, SDMEconomy, VaultEconomy");
    }

    if (snapshot.size() == 1) {
      EconomyAbstract single = snapshot.getFirst();
      if (economyId != null && !economyId.isBlank() && !single.getIdentify().equalsIgnoreCase(economyId)) {
        CobbleUtils.LOGGER_RAW.warn("Requested economy '{}' but only '{}' is available.", economyId, single.getIdentify());
      }
      return single;
    }

    if (economyId != null && !economyId.isBlank()) {
      for (EconomyAbstract economy : snapshot) {
        if (economy.getIdentify().equalsIgnoreCase(economyId)) {
          return economy;
        }
      }
      CobbleUtils.LOGGER_RAW.warn(
        "Economy '{}' requested but not found among registered economies: {}. Falling back to highest priority economy.",
        economyId, snapshot.stream().map(EconomyAbstract::getIdentify).toList()
      );
    }

    EconomyAbstract economy = getHighestPriorityEconomy(snapshot);
    if (economy == null) throw new RuntimeException("CobbleUtils could not find any economys with id: " + economyId);
    return economy;
  }

  private static EconomyAbstract getHighestPriorityEconomy(List<EconomyAbstract> economies) {
    if (economies.isEmpty()) return null;

    List<EconomyAbstract> sorted = new ArrayList<>(economies);
    sorted.sort((e1, e2) -> {
      Priority p1 = CobbleUtils.config.getPriorityEconomy().stream()
        .filter(pe -> pe.getEconomyId().equals(e1.getIdentify()))
        .findFirst()
        .map(PriorityEconomy::getPriority)
        .orElse(Priority.LOWEST);
      Priority p2 = CobbleUtils.config.getPriorityEconomy().stream()
        .filter(pe -> pe.getEconomyId().equals(e2.getIdentify()))
        .findFirst()
        .map(PriorityEconomy::getPriority)
        .orElse(Priority.LOWEST);
      return p1.compareTo(p2);
    });
    return sorted.getFirst();
  }


  /**
   * Registers a custom economy provider implementation and marks its ID as known.
   *
   * @param economy the economy implementation to register
   */
  public static void addEconomy(EconomyAbstract economy) {
    economys.add(economy);
    if (economy != null && economy.getIdentify() != null) {
      registerEconomyId(economy.getIdentify());
      registeredEconomies.add(economy.getIdentify().toUpperCase());
    }
  }

  /**
   * Registers a known economy identifier.
   *
   * @param id The economy ID to register (case-insensitive).
   */
  public static void registerEconomyId(String id) {
    if (id != null && !id.isBlank()) {
      knownEconomyIds.add(id.toUpperCase());
    }
  }

  /**
   * Checks whether the given identifier matches an active registered economy or a known supported economy.
   *
   * @param id The economy identifier (e.g. "IMPACTOR", "VAULT").
   * @return true if the identifier is recognized as an economy.
   */
  public static boolean isEconomy(String id) {
    if (id == null || id.isBlank()) return false;
    String upper = id.toUpperCase();
    if (registeredEconomies.contains(upper) || knownEconomyIds.contains(upper)) {
      return true;
    }
    if (economys.isEmpty()) {
      setEconomyType();
    }
    return registeredEconomies.contains(upper) || knownEconomyIds.contains(upper);
  }

  /**
   * Deposits money into the specified player's account using the raw economy ID.
   *
   * @param playerUuid the target player's UUID
   * @param money      the amount to deposit
   * @param currency   the currency identifier
   * @param economyId  the economy provider identifier
   * @return {@code true} if the deposit succeeded
   */
  @Deprecated
  public static boolean addMoney(@NotNull UUID playerUuid, @NotNull BigDecimal money, @NotNull String currency, @NotNull String economyId) {
    return getEconomy(economyId).deposit(playerUuid, money, currency);
  }

  /**
   * Deposits money into the specified player's account using an {@link EconomyUse} descriptor.
   *
   * @param playerUuid the target player's UUID
   * @param money      the amount to deposit
   * @param economy    the economy and currency configuration
   * @return {@code true} if the deposit succeeded
   */
  public static boolean addMoney(@NotNull UUID playerUuid, @NotNull BigDecimal money, @NotNull EconomyUse economy) {
    return addMoney(playerUuid, money, economy.getCurrency(), economy.getEconomyId());
  }

  /**
   * Deposits the amount described in {@code parsedMoney} into the specified player's account.
   *
   * @param playerUuid  the target player's UUID
   * @param parsedMoney the parsed money amount and economy reference
   * @return {@code true} if the deposit succeeded
   */
  public static boolean addMoney(@NotNull UUID playerUuid, @NotNull ParsedMoney parsedMoney) {
    return addMoney(playerUuid, parsedMoney.getAmount(), parsedMoney.getCurrency(), parsedMoney.getEconomyId());
  }

  /**
   * Deposits the amount described in {@code parsedMoney} into the given online player's account.
   *
   * @param player      the target player
   * @param parsedMoney the parsed money amount and economy reference
   * @return {@code true} if the deposit succeeded
   */
  public static boolean addMoney(@NotNull ServerPlayerEntity player, @NotNull ParsedMoney parsedMoney) {
    return addMoney(player.getUuid(), parsedMoney);
  }

  /**
   * Deposits money using the player UUID embedded in {@code parsedMoney}.
   *
   * @param parsedMoney the parsed money containing player UUID, amount, and economy reference
   * @return {@code true} if the deposit succeeded
   * @throws IllegalArgumentException if {@code parsedMoney} does not contain a player UUID
   */
  public static boolean addMoney(@NotNull ParsedMoney parsedMoney) {
    if (parsedMoney.getPlayerUuid() == null) {
      throw new IllegalArgumentException("ParsedMoney does not contain a player UUID");
    }
    return addMoney(parsedMoney.getPlayerUuid(), parsedMoney);
  }

  /**
   * Withdraws money from the specified player's account using the raw economy ID.
   *
   * @param playerUuid the target player's UUID
   * @param money      the amount to withdraw
   * @param currency   the currency identifier
   * @param economyId  the economy provider identifier
   * @return {@code true} if the withdrawal succeeded
   */
  @Deprecated(forRemoval = true)
  public static boolean removeMoney(UUID playerUuid, BigDecimal money, String currency, String economyId) {
    return getEconomy(economyId).withdraw(playerUuid, money, currency);
  }

  /**
   * Withdraws money from the specified player's account using an {@link EconomyUse} descriptor.
   *
   * @param playerUuid the target player's UUID
   * @param money      the amount to withdraw
   * @param economy    the economy and currency configuration
   * @return {@code true} if the withdrawal succeeded
   */
  public static boolean removeMoney(@NotNull UUID playerUuid, @NotNull BigDecimal money, @NotNull EconomyUse economy) {
    return removeMoney(playerUuid, money, economy.getCurrency(), economy.getEconomyId());
  }

  /**
   * Withdraws the amount described in {@code parsedMoney} from the specified player's account.
   *
   * @param playerUuid  the target player's UUID
   * @param parsedMoney the parsed money amount and economy reference
   * @return {@code true} if the withdrawal succeeded
   */
  public static boolean removeMoney(@NotNull UUID playerUuid, @NotNull ParsedMoney parsedMoney) {
    return removeMoney(playerUuid, parsedMoney.getAmount(), parsedMoney.getCurrency(), parsedMoney.getEconomyId());
  }

  /**
   * Withdraws the amount described in {@code parsedMoney} from the given online player's account.
   *
   * @param player      the target player
   * @param parsedMoney the parsed money amount and economy reference
   * @return {@code true} if the withdrawal succeeded
   */
  public static boolean removeMoney(@NotNull ServerPlayerEntity player, @NotNull ParsedMoney parsedMoney) {
    return removeMoney(player.getUuid(), parsedMoney);
  }

  /**
   * Withdraws money using the player UUID embedded in {@code parsedMoney}.
   *
   * @param parsedMoney the parsed money containing player UUID, amount, and economy reference
   * @return {@code true} if the withdrawal succeeded
   * @throws IllegalArgumentException if {@code parsedMoney} does not contain a player UUID
   */
  public static boolean removeMoney(@NotNull ParsedMoney parsedMoney) {
    if (parsedMoney.getPlayerUuid() == null) {
      throw new IllegalArgumentException("ParsedMoney does not contain a player UUID");
    }
    return removeMoney(parsedMoney.getPlayerUuid(), parsedMoney);
  }

  /**
   * Retrieves the balance of a player using the raw economy ID.
   *
   * @param playerUuid the target player's UUID
   * @param currency   the currency identifier
   * @param economyId  the economy provider identifier
   * @return the player's current balance
   */
  @Deprecated(forRemoval = true)
  public static BigDecimal getBalance(UUID playerUuid, String currency, String economyId) {
    return getEconomy(economyId).getBalance(playerUuid, currency);
  }

  /**
   * Retrieves the balance of a player using an {@link EconomyUse} descriptor.
   *
   * @param playerUuid the target player's UUID
   * @param economy    the economy and currency configuration
   * @return the player's current balance
   */
  public static BigDecimal getBalance(@NotNull UUID playerUuid, @NotNull EconomyUse economy) {
    return getBalance(playerUuid, economy.getCurrency(), economy.getEconomyId());
  }

  /**
   * Retrieves the balance of a player for the currency referenced by {@code parsedMoney}.
   *
   * @param playerUuid  the target player's UUID
   * @param parsedMoney the parsed money economy reference
   * @return the player's current balance
   */
  public static BigDecimal getBalance(@NotNull UUID playerUuid, @NotNull ParsedMoney parsedMoney) {
    return getBalance(playerUuid, parsedMoney.getCurrency(), parsedMoney.getEconomyId());
  }

  /**
   * Retrieves the balance of an online player for the currency referenced by {@code parsedMoney}.
   *
   * @param player      the target player
   * @param parsedMoney the parsed money economy reference
   * @return the player's current balance
   */
  public static BigDecimal getBalance(@NotNull ServerPlayerEntity player, @NotNull ParsedMoney parsedMoney) {
    return getBalance(player.getUuid(), parsedMoney);
  }

  /**
   * Retrieves the balance using the player UUID embedded in {@code parsedMoney}.
   *
   * @param parsedMoney the parsed money containing player UUID and economy reference
   * @return the player's current balance
   * @throws IllegalArgumentException if {@code parsedMoney} does not contain a player UUID
   */
  public static BigDecimal getBalance(@NotNull ParsedMoney parsedMoney) {
    if (parsedMoney.getPlayerUuid() == null) {
      throw new IllegalArgumentException("ParsedMoney does not contain a player UUID");
    }
    return getBalance(parsedMoney.getPlayerUuid(), parsedMoney);
  }

  /**
   * Sets a player's balance using the raw economy ID.
   *
   * @param playerUuid the target player's UUID
   * @param money      the new balance amount
   * @param currency   the currency identifier
   * @param economyId  the economy provider identifier
   * @return {@code true} if the balance was updated
   */
  @Deprecated(forRemoval = true)
  public static boolean setBalance(UUID playerUuid, BigDecimal money, String currency, String economyId) {
    return getEconomy(economyId).setBalance(playerUuid, money, currency);
  }

  /**
   * Sets a player's balance using an {@link EconomyUse} descriptor.
   *
   * @param playerUuid the target player's UUID
   * @param money      the new balance amount
   * @param economy    the economy and currency configuration
   * @return {@code true} if the balance was updated
   */
  public static boolean setBalance(@NotNull UUID playerUuid, @NotNull BigDecimal money, @NotNull EconomyUse economy) {
    return setBalance(playerUuid, money, economy.getCurrency(), economy.getEconomyId());
  }

  /**
   * Transfers money from one player to another.
   *
   * @param fromPlayerUuid the sender's UUID
   * @param toPlayerUuid   the recipient's UUID
   * @param money          the amount to transfer
   * @param economy        the economy and currency configuration
   * @param needHasEnough  whether to require sufficient funds before transferring
   * @return {@code true} if the transfer succeeded
   */
  public static boolean transferMoney(UUID fromPlayerUuid, UUID toPlayerUuid, BigDecimal money, EconomyUse economy,
                                      boolean needHasEnough) {
    if (needHasEnough && !hasEnoughMoney(fromPlayerUuid, money, economy, true)) {
      if (CobbleUtils.config.isDebug()) {
        CobbleUtils.LOGGER_RAW.info("Player " + fromPlayerUuid + " does not have enough money to transfer " + money +
          " to " + toPlayerUuid + " using " + economy.getEconomyId());
      }
      return false;
    }
    if (addMoney(toPlayerUuid, money, economy)) {
      if (CobbleUtils.config.isDebug()) {
        CobbleUtils.LOGGER_RAW.info("Transferred " + money + " from " + fromPlayerUuid + " to " + toPlayerUuid +
          " using " + economy.getEconomyId());
      }
      return removeMoney(fromPlayerUuid, money, economy);
    }
    if (CobbleUtils.config.isDebug()) {
      CobbleUtils.LOGGER_RAW.info("Failed to transfer " + money + " from " + fromPlayerUuid + " to " + toPlayerUuid +
        " using " + economy.getEconomyId());
    }
    return false;
  }

  /**
   * Formats a monetary amount using the raw economy ID.
   *
   * @param money     the amount to format
   * @param currency  the currency identifier
   * @param economyId the economy provider identifier
   * @return the formatted currency string
   */
  @Deprecated(forRemoval = false)
  public static String formatMoney(BigDecimal money, String currency, String economyId) {
    return getEconomy(economyId).format(money, currency);
  }

  /**
   * Formats a monetary amount using an {@link EconomyUse} descriptor.
   *
   * @param money   the amount to format
   * @param economy the economy and currency configuration
   * @return the formatted currency string
   */
  public static String formatMoney(BigDecimal money, EconomyUse economy) {
    return formatMoney(money, economy.getCurrency(), economy.getEconomyId());
  }

  /**
   * Formats the amount contained inside {@code parsedMoney}.
   *
   * @param parsedMoney the parsed money object
   * @return the formatted currency string
   */
  public static String formatMoney(@NotNull ParsedMoney parsedMoney) {
    return formatMoney(parsedMoney.getAmount(), parsedMoney.getCurrency(), parsedMoney.getEconomyId());
  }

  /**
   * Formats an explicit amount using the currency and economy referenced by {@code parsedMoney}.
   *
   * @param amount      the amount to format
   * @param parsedMoney the parsed money economy reference
   * @return the formatted currency string
   */
  public static String formatMoney(@NotNull BigDecimal amount, @NotNull ParsedMoney parsedMoney) {
    return formatMoney(amount, parsedMoney.getCurrency(), parsedMoney.getEconomyId());
  }

  /**
   * Checks whether a player has enough balance and optionally withdraws it using the raw economy ID.
   *
   * @param playerUuid  the target player's UUID
   * @param money       the required amount
   * @param currency    the currency identifier
   * @param removeMoney {@code true} to withdraw the amount if the player can afford it
   * @param economyId   the economy provider identifier
   * @return {@code true} if the player had enough money
   */
  @Deprecated(forRemoval = true)
  public static boolean hasEnoughMoney(UUID playerUuid, BigDecimal money, String currency, boolean removeMoney,
                                       String economyId) {
    return getEconomy(economyId).hasEnough(playerUuid, money, currency, removeMoney);
  }

  /**
   * Checks whether a player has enough balance and optionally withdraws it.
   *
   * @param playerUuid  the target player's UUID
   * @param money       the required amount
   * @param economy     the economy and currency configuration
   * @param removeMoney {@code true} to withdraw the amount if the player can afford it
   * @return {@code true} if the player had enough money
   */
  public static boolean hasEnoughMoney(UUID playerUuid, BigDecimal money, EconomyUse economy, boolean removeMoney) {
    return hasEnoughMoney(playerUuid, money, economy.getCurrency(), removeMoney, economy.getEconomyId());
  }

  /**
   * Checks whether a player can afford {@code parsedMoney} and optionally withdraws it.
   *
   * @param playerUuid  the target player's UUID
   * @param parsedMoney the parsed money amount and economy reference
   * @param removeMoney {@code true} to withdraw the amount if the player can afford it
   * @return {@code true} if the player had enough money
   */
  public static boolean hasEnoughMoney(@NotNull UUID playerUuid, @NotNull ParsedMoney parsedMoney, boolean removeMoney) {
    return hasEnoughMoney(playerUuid, parsedMoney.getAmount(), parsedMoney.getCurrency(), removeMoney, parsedMoney.getEconomyId());
  }

  /**
   * Checks whether an online player can afford {@code parsedMoney} and optionally withdraws it.
   *
   * @param player      the target player
   * @param parsedMoney the parsed money amount and economy reference
   * @param removeMoney {@code true} to withdraw the amount if the player can afford it
   * @return {@code true} if the player had enough money
   */
  public static boolean hasEnoughMoney(@NotNull ServerPlayerEntity player, @NotNull ParsedMoney parsedMoney, boolean removeMoney) {
    return hasEnoughMoney(player.getUuid(), parsedMoney, removeMoney);
  }

  /**
   * Checks whether the player embedded in {@code parsedMoney} can afford the amount and optionally withdraws it.
   *
   * @param parsedMoney the parsed money containing player UUID, amount, and economy reference
   * @param removeMoney {@code true} to withdraw the amount if the player can afford it
   * @return {@code true} if the player had enough money
   * @throws IllegalArgumentException if {@code parsedMoney} does not contain a player UUID
   */
  public static boolean hasEnoughMoney(@NotNull ParsedMoney parsedMoney, boolean removeMoney) {
    if (parsedMoney.getPlayerUuid() == null) {
      throw new IllegalArgumentException("ParsedMoney does not contain a player UUID");
    }
    return hasEnoughMoney(parsedMoney.getPlayerUuid(), parsedMoney, removeMoney);
  }

  /**
   * Returns the display symbol for a currency using the raw economy ID.
   *
   * @param currency  the currency identifier
   * @param economyId the economy provider identifier
   * @return the currency symbol
   */
  @Deprecated(forRemoval = true)
  public static String getSymbol(String currency, String economyId) {
    return getEconomy(economyId).getSymbol(currency);
  }

  /**
   * Returns the display symbol for the currency described by {@code economy}.
   *
   * @param economy the economy and currency configuration
   * @return the currency symbol
   */
  public static String getSymbol(EconomyUse economy) {
    return getSymbol(economy.getCurrency(), economy.getEconomyId());
  }

  /**
   * Returns the number of decimal places used by the currency described by {@code economy}.
   *
   * @param economy the economy and currency configuration
   * @return the decimal precision for the currency
   */
  public static int getDecimals(EconomyUse economy) {
    return getEconomy(economy.getEconomyId()).getDecimals(economy.getCurrency());
  }
}
