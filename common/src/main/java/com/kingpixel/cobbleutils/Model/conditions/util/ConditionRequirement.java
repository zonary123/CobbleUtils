package com.kingpixel.cobbleutils.Model.conditions.util;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.util.Collections;
import java.util.List;

/**
 * Structured representation of a resolved {@link com.kingpixel.cobbleutils.Model.conditions.Condition}
 * requirement for a player, ready for GUI lores, chat messages, or custom client UIs.
 */
@Getter
@Builder
@ToString
public class ConditionRequirement {
  private final String type;
  private final String reasonKey;
  private final String description;
  private final String formattedLine;
  private final boolean met;
  @Builder.Default
  private final List<ConditionRequirement> children = Collections.emptyList();
}
