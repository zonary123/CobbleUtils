package com.kingpixel.cobbleutils.api.ui;

/**
 * Result of a headless storage claim operation.
 */
public record StorageClaimResult(
  boolean success,
  int claimedCount,
  int failedCount,
  String message
) {
  public static StorageClaimResult ok(int claimedCount, String message) {
    return new StorageClaimResult(true, claimedCount, 0, message);
  }

  public static StorageClaimResult partial(int claimedCount, int failedCount, String message) {
    return new StorageClaimResult(claimedCount > 0, claimedCount, failedCount, message);
  }

  public static StorageClaimResult fail(String message) {
    return new StorageClaimResult(false, 0, 1, message);
  }
}
