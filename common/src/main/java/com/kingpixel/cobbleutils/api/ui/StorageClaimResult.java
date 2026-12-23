package com.kingpixel.cobbleutils.api.ui;

/**
 * Result of a headless storage claim operation.
 *
 * @param success      {@code true} if at least one reward was claimed successfully
 * @param claimedCount number of rewards successfully delivered and removed
 * @param failedCount  number of rewards that failed to claim
 * @param message      human-readable summary message
 */
public record StorageClaimResult(
  boolean success,
  int claimedCount,
  int failedCount,
  String message
) {
  /**
   * Creates a successful result where all requested rewards were claimed.
   *
   * @param claimedCount number of claimed rewards
   * @param message      summary message
   * @return a successful {@link StorageClaimResult}
   */
  public static StorageClaimResult ok(int claimedCount, String message) {
    return new StorageClaimResult(true, claimedCount, 0, message);
  }

  /**
   * Creates a partial result when some rewards succeeded and others failed.
   *
   * @param claimedCount number of rewards successfully claimed
   * @param failedCount  number of rewards that failed
   * @param message      summary message
   * @return a partial {@link StorageClaimResult}
   */
  public static StorageClaimResult partial(int claimedCount, int failedCount, String message) {
    return new StorageClaimResult(claimedCount > 0, claimedCount, failedCount, message);
  }

  /**
   * Creates a failed result where no rewards could be claimed.
   *
   * @param message failure reason
   * @return a failed {@link StorageClaimResult}
   */
  public static StorageClaimResult fail(String message) {
    return new StorageClaimResult(false, 0, 1, message);
  }
}
