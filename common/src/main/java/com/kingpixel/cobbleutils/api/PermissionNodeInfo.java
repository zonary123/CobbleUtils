package com.kingpixel.cobbleutils.api;

/**
 * Immutable snapshot of an active permission or metadata node, including its optional expiration timestamp.
 *
 * @param key             permission key or metadata key
 * @param value           raw node value (e.g. metadata value or parsed numeric suffix)
 * @param expiresAtMillis epoch timestamp in milliseconds when the node expires, or {@code -1L} if permanent
 */
public record PermissionNodeInfo(String key, String value, long expiresAtMillis) {
  /**
   * Returns whether this node has no expiration timestamp.
   *
   * @return {@code true} if permanent
   */
  public boolean isPermanent() {
    return expiresAtMillis <= 0L;
  }

  /**
   * Returns the remaining duration in milliseconds at the given timestamp, or {@code -1L} if permanent.
   *
   * @param nowMillis current epoch timestamp in milliseconds
   * @return remaining milliseconds, or {@code -1L} if permanent
   */
  public long getRemainingMillis(long nowMillis) {
    if (isPermanent()) return -1L;
    return Math.max(0L, expiresAtMillis - nowMillis);
  }

  /**
   * Parses {@link #value()} as a {@code double}, returning {@code fallback} if not numeric.
   *
   * @param fallback value returned when parsing fails
   * @return parsed numeric value or {@code fallback}
   */
  public double asDouble(double fallback) {
    if (value == null || value.isBlank()) return fallback;
    try {
      double parsed = Double.parseDouble(value.trim());
      return Double.isFinite(parsed) ? parsed : fallback;
    } catch (NumberFormatException ignored) {
      return fallback;
    }
  }
}
