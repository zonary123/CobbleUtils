package com.kingpixel.cobbleutils.api.ui;

import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.database.DataBaseFactory;
import com.kingpixel.cobbleutils.database.users.UserModel;
import com.kingpixel.cobbleutils.database.users.models.Storage;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

/**
 * Headless service for querying and claiming pending rewards from CobbleUtils storage
 * without depending on GooeyLibs. Custom UI providers should use this service instead of
 * mutating database repositories directly.
 */
public final class StorageActionService {

  private StorageActionService() {
  }

  /**
   * Reads fresh storage entries for {@code targetUUID} and converts them to read-only view models.
   * Invalid entries encountered during deserialization are automatically pruned.
   *
   * @param targetUUID the UUID of the storage owner
   * @return list of read-only {@link StorageEntryView} items (never {@code null})
   */
  public static List<StorageEntryView> getEntries(UUID targetUUID) {
    if (targetUUID == null || DataBaseFactory.dataBaseUsers == null) {
      return List.of();
    }
    DataBaseFactory.dataBaseUsers.invalidateUser(targetUUID);
    UserModel userModel = DataBaseFactory.dataBaseUsers.findUser(targetUUID);
    if (userModel == null) {
      return List.of();
    }
    if (userModel.getStorageList() == null) {
      userModel.setStorageList(new HashSet<>());
      return List.of();
    }

    List<StorageEntryView> views = new ArrayList<>();
    List<Storage> invalid = new ArrayList<>();
    for (Storage storage : userModel.getStorageList()) {
      try {
        ItemStack display = storage.getDisplay();
        String displayName = display != null ? display.getName().getString() : "";
        views.add(new StorageEntryView(storage.getId(), display, displayName));
      } catch (Exception e) {
        CobbleUtils.LOGGER_RAW.error("Invalid storage entry for user {}", targetUUID, e);
        invalid.add(storage);
      }
    }
    if (!invalid.isEmpty()) {
      DataBaseFactory.dataBaseUsers.removeStorageBatch(invalid, targetUUID);
    }
    return views;
  }

  /**
   * Claims a single pending reward by its {@code entryId}. Only the storage owner may claim.
   *
   * @param player     the player attempting to claim the reward
   * @param targetUUID the UUID of the storage owner
   * @param entryId    the unique identifier of the pending reward entry
   * @return the outcome of the claim operation
   */
  public static StorageClaimResult claimEntry(ServerPlayerEntity player, UUID targetUUID, UUID entryId) {
    if (player == null || targetUUID == null || entryId == null) {
      return StorageClaimResult.fail("Invalid claim request.");
    }
    if (!player.getUuid().equals(targetUUID)) {
      return StorageClaimResult.fail("Only the storage owner can claim rewards.");
    }
    DataBaseFactory.dataBaseUsers.invalidateUser(targetUUID);
    UserModel userModel = DataBaseFactory.dataBaseUsers.findUser(targetUUID);
    if (userModel == null || userModel.getStorageList() == null) {
      return StorageClaimResult.fail("Reward not found.");
    }

    Storage match = null;
    for (Storage storage : new ArrayList<>(userModel.getStorageList())) {
      if (entryId.equals(storage.getId())) {
        match = storage;
        break;
      }
    }
    if (match == null) {
      return StorageClaimResult.fail("Reward no longer exists.");
    }

    try {
      if (match.giveToPlayer(player)) {
        DataBaseFactory.dataBaseUsers.removeStorage(match, targetUUID);
        return StorageClaimResult.ok(1, "Reward claimed successfully.");
      }
      return StorageClaimResult.fail("Could not claim this reward. Is your inventory full?");
    } catch (Exception e) {
      CobbleUtils.LOGGER_RAW.error("Error claiming storage entry {} for {}", entryId, targetUUID, e);
      return StorageClaimResult.fail("Unexpected error while claiming reward.");
    }
  }

  /**
   * Claims all pending rewards for the owner.
   *
   * @param player     the player attempting to claim all rewards
   * @param targetUUID the UUID of the storage owner
   * @return the aggregated outcome indicating how many rewards succeeded or failed
   */
  public static StorageClaimResult claimAll(ServerPlayerEntity player, UUID targetUUID) {
    if (player == null || targetUUID == null) {
      return StorageClaimResult.fail("Invalid claim-all request.");
    }
    if (!player.getUuid().equals(targetUUID)) {
      return StorageClaimResult.fail("Only the storage owner can claim rewards.");
    }
    DataBaseFactory.dataBaseUsers.invalidateUser(targetUUID);
    UserModel data = DataBaseFactory.dataBaseUsers.findUser(targetUUID);
    if (data == null || data.getStorageList() == null || data.getStorageList().isEmpty()) {
      return StorageClaimResult.fail("No pending rewards to claim.");
    }

    List<Storage> toClaim = new ArrayList<>(data.getStorageList());
    List<Storage> claimed = new ArrayList<>();
    int failed = 0;

    for (Storage storage : toClaim) {
      try {
        if (storage.giveToPlayer(player)) {
          claimed.add(storage);
        } else {
          failed++;
        }
      } catch (Exception e) {
        CobbleUtils.LOGGER_RAW.error("Error claiming storage for {}", targetUUID, e);
        failed++;
      }
    }

    if (!claimed.isEmpty()) {
      DataBaseFactory.dataBaseUsers.removeStorageBatch(claimed, targetUUID);
    }

    if (failed == 0) {
      return StorageClaimResult.ok(claimed.size(), "Claimed " + claimed.size() + " rewards.");
    }
    return StorageClaimResult.partial(claimed.size(), failed,
      "Claimed " + claimed.size() + " rewards (" + failed + " failed).");
  }
}
