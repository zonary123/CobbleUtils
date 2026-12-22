package com.kingpixel.cobbleutils.Model.conditions.util;

import com.cobblemon.mod.common.api.pokemon.egg.EggGroup;
import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.Model.PokemonBlackList;
import com.kingpixel.cobbleutils.Model.conditions.AndCondition;
import com.kingpixel.cobbleutils.Model.conditions.BiomeCondition;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.cobbleutils.Model.conditions.DateRangeCondition;
import com.kingpixel.cobbleutils.Model.conditions.DayOfMonthCondition;
import com.kingpixel.cobbleutils.Model.conditions.DayOfWeekCondition;
import com.kingpixel.cobbleutils.Model.conditions.EffectCondition;
import com.kingpixel.cobbleutils.Model.conditions.ExperienceLevelCondition;
import com.kingpixel.cobbleutils.Model.conditions.GameModeCondition;
import com.kingpixel.cobbleutils.Model.conditions.HasItemCondition;
import com.kingpixel.cobbleutils.Model.conditions.HasPokemonPartyAmountCondition;
import com.kingpixel.cobbleutils.Model.conditions.HasPokemonPartyCondition;
import com.kingpixel.cobbleutils.Model.conditions.HealthCondition;
import com.kingpixel.cobbleutils.Model.conditions.HeightCondition;
import com.kingpixel.cobbleutils.Model.conditions.HoldingItemCondition;
import com.kingpixel.cobbleutils.Model.conditions.HungerCondition;
import com.kingpixel.cobbleutils.Model.conditions.InWaterCondition;
import com.kingpixel.cobbleutils.Model.conditions.LightLevelCondition;
import com.kingpixel.cobbleutils.Model.conditions.MolangCondition;
import com.kingpixel.cobbleutils.Model.conditions.MonthCondition;
import com.kingpixel.cobbleutils.Model.conditions.NearBlockCondition;
import com.kingpixel.cobbleutils.Model.conditions.NotCondition;
import com.kingpixel.cobbleutils.Model.conditions.OnFireCondition;
import com.kingpixel.cobbleutils.Model.conditions.OrCondition;
import com.kingpixel.cobbleutils.Model.conditions.PermissionCondition;
import com.kingpixel.cobbleutils.Model.conditions.PokemonLevelCondition;
import com.kingpixel.cobbleutils.Model.conditions.RandomChanceCondition;
import com.kingpixel.cobbleutils.Model.conditions.RealTimeCondition;
import com.kingpixel.cobbleutils.Model.conditions.ServerCondition;
import com.kingpixel.cobbleutils.Model.conditions.SneakingCondition;
import com.kingpixel.cobbleutils.Model.conditions.StatsCondition;
import com.kingpixel.cobbleutils.Model.conditions.StructureCondition;
import com.kingpixel.cobbleutils.Model.conditions.TimeOfDayMinecraftCondition;
import com.kingpixel.cobbleutils.Model.conditions.WeatherCondition;
import com.kingpixel.cobbleutils.Model.conditions.WeekOfYearCondition;
import com.kingpixel.cobbleutils.Model.conditions.WorldCondition;
import com.kingpixel.cobbleutils.Model.conditions.YearCondition;
import com.kingpixel.cobbleutils.Model.conditions.ZoneCondition;
import com.kingpixel.cobbleutils.Model.zones.zoneshapes.CompositeShape;
import com.kingpixel.cobbleutils.Model.zones.zoneshapes.CuboidShape;
import com.kingpixel.cobbleutils.Model.zones.zoneshapes.CylinderShape;
import com.kingpixel.cobbleutils.Model.zones.zoneshapes.PolygonShape;
import com.kingpixel.cobbleutils.Model.zones.zoneshapes.SphereShape;
import com.kingpixel.cobbleutils.Model.zones.zoneshapes.ZoneShape;
import com.kingpixel.cobbleutils.config.Lang;
import net.minecraft.block.Block;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.text.DecimalFormat;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Centralized localization and pretty-formatting engine for {@link Condition} requirements.
 * Supports all built-in CobbleUtils conditions as well as custom conditions registered by addon mods.
 */
public final class ConditionFormatter {

  public static final String DEFAULT_FORMAT_MET = "§8• <#6ECF6E>✔ &7%requirement%";
  public static final String DEFAULT_FORMAT_UNMET = "§8• <#E85D5D>✘ &c%requirement%";
  public static final String DEFAULT_OR_HEADER = "Complete at least one of:";
  public static final String DEFAULT_OR_CHILD_MET = "  §8▪ <#6ECF6E>✔ &7%requirement%";
  public static final String DEFAULT_OR_CHILD_UNMET = "  §8▪ <#E85D5D>✘ &c%requirement%";
  public static final String DEFAULT_NOT_PREFIX = "Must NOT: %requirement%";

  private static final DecimalFormat DECIMAL_FMT = new DecimalFormat("0.##");

  private static final Map<String, String> DEFAULT_MESSAGES =
    Collections.synchronizedMap(new LinkedHashMap<>());
  private static final Map<Class<? extends Condition>, ReasonExtractor<? extends Condition>> EXTRACTORS =
    new ConcurrentHashMap<>();
  private static final Map<Class<?>, Boolean> LEGACY_REASON_OVERRIDE_CACHE =
    new ConcurrentHashMap<>();
  private static final ThreadLocal<Set<Condition>> ACTIVE_RESOLUTION =
    ThreadLocal.withInitial(() -> Collections.newSetFromMap(new IdentityHashMap<>()));

  public interface ReasonExtractor<T extends Condition> {
    String reasonKey(T condition, @Nullable ServerPlayerEntity player);

    Map<String, String> placeholders(T condition, @Nullable ServerPlayerEntity player);
  }

  static {
    registerBuiltInDefaults();
    registerBuiltInExtractors();
  }

  private ConditionFormatter() {
  }

  public static void registerMessage(String key, String defaultTemplate) {
    if (key == null || key.isBlank() || defaultTemplate == null) return;
    DEFAULT_MESSAGES.put(key, defaultTemplate);
    if (CobbleUtils.language != null && CobbleUtils.language.getConditionMessages() != null) {
      CobbleUtils.language.getConditionMessages().putIfAbsent(key, defaultTemplate);
    }
  }

  public static void registerMessages(Map<String, String> messages) {
    if (messages == null || messages.isEmpty()) return;
    messages.forEach(ConditionFormatter::registerMessage);
  }

  public static <T extends Condition> void registerExtractor(Class<T> clazz, ReasonExtractor<T> extractor) {
    if (clazz == null || extractor == null) return;
    EXTRACTORS.put(clazz, extractor);
  }

  public static Map<String, String> createDefaultMessagesMap() {
    synchronized (DEFAULT_MESSAGES) {
      return new LinkedHashMap<>(DEFAULT_MESSAGES);
    }
  }

  public static boolean ensureDefaults(Lang lang) {
    if (lang == null) return false;
    boolean changed = false;
    if (lang.getConditionFormatMet() == null) {
      lang.setConditionFormatMet(DEFAULT_FORMAT_MET);
      changed = true;
    }
    if (lang.getConditionFormatUnmet() == null) {
      lang.setConditionFormatUnmet(DEFAULT_FORMAT_UNMET);
      changed = true;
    }
    if (lang.getConditionOrHeader() == null) {
      lang.setConditionOrHeader(DEFAULT_OR_HEADER);
      changed = true;
    }
    if (lang.getConditionOrChildFormatMet() == null) {
      lang.setConditionOrChildFormatMet(DEFAULT_OR_CHILD_MET);
      changed = true;
    }
    if (lang.getConditionOrChildFormatUnmet() == null) {
      lang.setConditionOrChildFormatUnmet(DEFAULT_OR_CHILD_UNMET);
      changed = true;
    }
    if (lang.getConditionNotPrefix() == null) {
      lang.setConditionNotPrefix(DEFAULT_NOT_PREFIX);
      changed = true;
    }
    if (lang.getConditionMessages() == null) {
      lang.setConditionMessages(createDefaultMessagesMap());
      changed = true;
    } else {
      synchronized (DEFAULT_MESSAGES) {
        for (Map.Entry<String, String> entry : DEFAULT_MESSAGES.entrySet()) {
          if (!lang.getConditionMessages().containsKey(entry.getKey())) {
            lang.getConditionMessages().put(entry.getKey(), entry.getValue());
            changed = true;
          }
        }
      }
    }
    return changed;
  }

  public static String resolveReason(Condition condition, @Nullable ServerPlayerEntity player) {
    return resolveReason(condition, player, null);
  }

  public static String resolveReason(Condition condition, @Nullable ServerPlayerEntity player,
                                     @Nullable Map<String, String> messageOverrides) {
    if (condition == null) return "";

    Map<String, String> placeholders = extractPlaceholders(condition, player);

    // 1. Per-instance customReason override always takes top priority
    if (condition.getCustomReason() != null && !condition.getCustomReason().isBlank()) {
      return applyPlaceholders(condition.getCustomReason(), placeholders);
    }

    // 2. Composite conditions
    if (condition instanceof NotCondition notCond) {
      if (notCond.getCondition() == null) return "";
      String inner = resolveReason(notCond.getCondition(), player, messageOverrides);
      String notPrefix = getNotPrefix();
      return notPrefix.replace("%requirement%", inner);
    }
    if (condition instanceof OrCondition orCond) {
      List<Condition> sub = orCond.getConditions();
      if (sub == null || sub.isEmpty()) return "";
      StringBuilder sb = new StringBuilder(getOrHeader());
      for (Condition child : sub) {
        if (child == null) continue;
        sb.append("\n  - ").append(resolveReason(child, player, messageOverrides));
      }
      return sb.toString();
    }
    if (condition instanceof AndCondition andCond) {
      List<Condition> sub = andCond.getConditions();
      if (sub == null || sub.isEmpty()) return "";
      List<String> parts = new ArrayList<>();
      for (Condition child : sub) {
        if (child == null) continue;
        if (player == null || !safeCheck(child, player)) {
          parts.add(resolveReason(child, player, messageOverrides));
        }
      }
      if (parts.isEmpty()) {
        for (Condition child : sub) {
          if (child != null) parts.add(resolveReason(child, player, messageOverrides));
        }
      }
      return String.join("\n", parts);
    }

    // 3. Look up template by reasonKey
    String key = extractReasonKey(condition, player);
    String template = lookupTemplate(key, messageOverrides);
    if (template == null && !Objects.equals(key, condition.getType())) {
      template = lookupTemplate(condition.getType(), messageOverrides);
    }

    if (template != null) {
      return applyPlaceholders(template, placeholders);
    }

    // 4. Fallback for third-party conditions overriding getReason(player) directly
    if (overridesGetReason(condition.getClass())) {
      Set<Condition> active = ACTIVE_RESOLUTION.get();
      if (active.add(condition)) {
        try {
          String legacy = condition.getReason(player);
          if (legacy != null) return applyPlaceholders(legacy, placeholders);
        } finally {
          active.remove(condition);
        }
      }
    }

    return condition.getType();
  }

  /**
   * Builds structured {@link ConditionRequirement} entries for a list of conditions.
   * Flattens {@link AndCondition} (unless it defines a {@code customReason}) and preserves
   * {@link OrCondition} child branches.
   */
  public static List<ConditionRequirement> describe(List<Condition> conditions,
                                                    @Nullable ServerPlayerEntity player) {
    return describe(conditions, player, null, null, null);
  }

  public static List<ConditionRequirement> describe(List<Condition> conditions,
                                                    @Nullable ServerPlayerEntity player,
                                                    @Nullable Map<String, String> messageOverrides,
                                                    @Nullable String customFormatMet,
                                                    @Nullable String customFormatUnmet) {
    if (conditions == null || conditions.isEmpty()) return Collections.emptyList();

    String fmtMet = customFormatMet != null ? customFormatMet : getFormatMet();
    String fmtUnmet = customFormatUnmet != null ? customFormatUnmet : getFormatUnmet();
    String yesIcon = getYesIcon();
    String noIcon = getNoIcon();

    List<Condition> flattened = new ArrayList<>();
    flattenAndConditions(conditions, flattened);

    List<ConditionRequirement> result = new ArrayList<>();
    for (Condition condition : flattened) {
      if (condition == null) continue;
      ConditionRequirement req = buildRequirement(
        condition, player, messageOverrides, fmtMet, fmtUnmet, yesIcon, noIcon
      );
      if (req != null) {
        result.add(req);
      }
    }
    return result;
  }

  /**
   * Formats a list of conditions into ready-to-display lore/chat lines with ✔/✘ indicators.
   */
  public static List<String> formatRequirements(List<Condition> conditions,
                                                @Nullable ServerPlayerEntity player) {
    return formatRequirements(conditions, player, null, null, null);
  }

  public static List<String> formatRequirements(List<Condition> conditions,
                                                @Nullable ServerPlayerEntity player,
                                                @Nullable Map<String, String> messageOverrides,
                                                @Nullable String customFormatMet,
                                                @Nullable String customFormatUnmet) {
    List<ConditionRequirement> described = describe(
      conditions, player, messageOverrides, customFormatMet, customFormatUnmet
    );
    if (described.isEmpty()) return Collections.emptyList();

    List<String> lines = new ArrayList<>();
    for (ConditionRequirement req : described) {
      if (req.getFormattedLine() != null && !req.getFormattedLine().isBlank()) {
        lines.add(req.getFormattedLine());
      }
      for (ConditionRequirement child : req.getChildren()) {
        if (child.getFormattedLine() != null && !child.getFormattedLine().isBlank()) {
          lines.add(child.getFormattedLine());
        }
      }
    }
    return lines;
  }

  private static ConditionRequirement buildRequirement(Condition condition,
                                                       @Nullable ServerPlayerEntity player,
                                                       @Nullable Map<String, String> messageOverrides,
                                                       String fmtMet,
                                                       String fmtUnmet,
                                                       String yesIcon,
                                                       String noIcon) {
    boolean met = safeCheck(condition, player);

    // Special structured handling for OrCondition when no customReason overrides it
    if (condition instanceof OrCondition orCond
      && (orCond.getCustomReason() == null || orCond.getCustomReason().isBlank())) {
      List<Condition> sub = orCond.getConditions();
      if (sub == null || sub.isEmpty()) return null;

      String header = getOrHeader();
      String headerFormatted = formatLine(met ? fmtMet : fmtUnmet, met ? yesIcon : noIcon, header);
      String childFmtMet = getOrChildFormatMet();
      String childFmtUnmet = getOrChildFormatUnmet();

      List<ConditionRequirement> children = new ArrayList<>();
      for (Condition child : sub) {
        if (child == null) continue;
        boolean childMet = safeCheck(child, player);
        String childReason = resolveReason(child, player, messageOverrides);
        if (childReason == null || childReason.isBlank()) continue;
        String childKey = extractReasonKey(child, player);
        String childFormatted = formatLine(
          childMet ? childFmtMet : childFmtUnmet,
          childMet ? yesIcon : noIcon,
          childReason
        );
        children.add(ConditionRequirement.builder()
          .type(child.getType())
          .reasonKey(childKey)
          .description(childReason)
          .formattedLine(childFormatted)
          .met(childMet)
          .build());
      }

      return ConditionRequirement.builder()
        .type(orCond.getType())
        .reasonKey(OrCondition.TYPE)
        .description(header)
        .formattedLine(headerFormatted)
        .met(met)
        .children(children)
        .build();
    }

    String reason = resolveReason(condition, player, messageOverrides);
    if (reason == null || reason.isBlank()) return null;

    String key = extractReasonKey(condition, player);
    String formatted = formatLine(met ? fmtMet : fmtUnmet, met ? yesIcon : noIcon, reason);

    return ConditionRequirement.builder()
      .type(condition.getType())
      .reasonKey(key)
      .description(reason)
      .formattedLine(formatted)
      .met(met)
      .build();
  }

  private static String formatLine(String format, String statusIcon, String requirement) {
    return format
      .replace("%status%", statusIcon)
      .replace("%requirement%", requirement);
  }

  private static void flattenAndConditions(List<Condition> source, List<Condition> target) {
    if (source == null) return;
    for (Condition condition : source) {
      if (condition == null) continue;
      if (condition instanceof AndCondition andCond
        && (andCond.getCustomReason() == null || andCond.getCustomReason().isBlank())
        && andCond.getConditions() != null
        && !andCond.getConditions().isEmpty()) {
        flattenAndConditions(andCond.getConditions(), target);
      } else {
        target.add(condition);
      }
    }
  }

  @SuppressWarnings("unchecked")
  private static String extractReasonKey(Condition condition, @Nullable ServerPlayerEntity player) {
    ReasonExtractor<Condition> extractor = (ReasonExtractor<Condition>) EXTRACTORS.get(condition.getClass());
    if (extractor != null) {
      String key = extractor.reasonKey(condition, player);
      if (key != null && !key.isBlank()) return key;
    }
    String key = condition.getReasonKey(player);
    return (key != null && !key.isBlank()) ? key : condition.getType();
  }

  @SuppressWarnings("unchecked")
  private static Map<String, String> extractPlaceholders(Condition condition, @Nullable ServerPlayerEntity player) {
    Map<String, String> result = new LinkedHashMap<>();
    ReasonExtractor<Condition> extractor = (ReasonExtractor<Condition>) EXTRACTORS.get(condition.getClass());
    if (extractor != null) {
      Map<String, String> extracted = extractor.placeholders(condition, player);
      if (extracted != null) result.putAll(extracted);
    }
    Map<String, String> custom = condition.getPlaceholders(player);
    if (custom != null) result.putAll(custom);
    return result;
  }

  @Nullable
  private static String lookupTemplate(String key, @Nullable Map<String, String> overrides) {
    if (key == null || key.isBlank()) return null;
    if (overrides != null && overrides.containsKey(key)) {
      String val = overrides.get(key);
      if (val != null) return val;
    }
    if (CobbleUtils.language != null && CobbleUtils.language.getConditionMessages() != null) {
      String val = CobbleUtils.language.getConditionMessages().get(key);
      if (val != null) return val;
    }
    return DEFAULT_MESSAGES.get(key);
  }

  private static String applyPlaceholders(String template, Map<String, String> placeholders) {
    if (template == null || placeholders == null || placeholders.isEmpty()) {
      return template != null ? template : "";
    }
    String out = template;
    for (Map.Entry<String, String> entry : placeholders.entrySet()) {
      String k = entry.getKey();
      if (k == null || k.isEmpty()) continue;
      String token = k.startsWith("%") && k.endsWith("%") ? k : "%" + k + "%";
      out = out.replace(token, entry.getValue() != null ? entry.getValue() : "");
    }
    return out;
  }

  private static boolean safeCheck(Condition condition, @Nullable ServerPlayerEntity player) {
    if (player == null) return false;
    try {
      return condition.check(player);
    } catch (Exception e) {
      return false;
    }
  }

  private static boolean overridesGetReason(Class<?> clazz) {
    return LEGACY_REASON_OVERRIDE_CACHE.computeIfAbsent(clazz, c -> {
      try {
        Method m = c.getMethod("getReason", ServerPlayerEntity.class);
        return m.getDeclaringClass() != Condition.class;
      } catch (NoSuchMethodException e) {
        return false;
      }
    });
  }

  private static String getFormatMet() {
    return CobbleUtils.language != null && CobbleUtils.language.getConditionFormatMet() != null
      ? CobbleUtils.language.getConditionFormatMet()
      : DEFAULT_FORMAT_MET;
  }

  private static String getFormatUnmet() {
    return CobbleUtils.language != null && CobbleUtils.language.getConditionFormatUnmet() != null
      ? CobbleUtils.language.getConditionFormatUnmet()
      : DEFAULT_FORMAT_UNMET;
  }

  private static String getOrHeader() {
    return CobbleUtils.language != null && CobbleUtils.language.getConditionOrHeader() != null
      ? CobbleUtils.language.getConditionOrHeader()
      : DEFAULT_OR_HEADER;
  }

  private static String getOrChildFormatMet() {
    return CobbleUtils.language != null && CobbleUtils.language.getConditionOrChildFormatMet() != null
      ? CobbleUtils.language.getConditionOrChildFormatMet()
      : DEFAULT_OR_CHILD_MET;
  }

  private static String getOrChildFormatUnmet() {
    return CobbleUtils.language != null && CobbleUtils.language.getConditionOrChildFormatUnmet() != null
      ? CobbleUtils.language.getConditionOrChildFormatUnmet()
      : DEFAULT_OR_CHILD_UNMET;
  }

  private static String getNotPrefix() {
    return CobbleUtils.language != null && CobbleUtils.language.getConditionNotPrefix() != null
      ? CobbleUtils.language.getConditionNotPrefix()
      : DEFAULT_NOT_PREFIX;
  }

  private static String getYesIcon() {
    return CobbleUtils.language != null && CobbleUtils.language.getYes() != null
      ? CobbleUtils.language.getYes()
      : "&a✔";
  }

  private static String getNoIcon() {
    return CobbleUtils.language != null && CobbleUtils.language.getNo() != null
      ? CobbleUtils.language.getNo()
      : "&c✘";
  }

  // =========================================================================
  // PRETTY VALUE FORMATTERS
  // =========================================================================

  public static String formatItems(Collection<String> itemIds) {
    if (itemIds == null || itemIds.isEmpty()) return "";
    return itemIds.stream()
      .filter(Objects::nonNull)
      .map(id -> {
        Identifier parsed = Identifier.tryParse(id);
        if (parsed != null && Registries.ITEM.containsId(parsed)) {
          Item item = Registries.ITEM.get(parsed);
          return "<lang:'" + item.getTranslationKey() + "'>";
        }
        return prettifyIdentifier(id);
      })
      .collect(Collectors.joining(", "));
  }

  public static String formatBlocks(Collection<String> blockIds) {
    if (blockIds == null || blockIds.isEmpty()) return "";
    return blockIds.stream()
      .filter(Objects::nonNull)
      .map(id -> {
        Identifier parsed = Identifier.tryParse(id);
        if (parsed != null && Registries.BLOCK.containsId(parsed)) {
          Block block = Registries.BLOCK.get(parsed);
          return "<lang:'" + block.getTranslationKey() + "'>";
        }
        return prettifyIdentifier(id);
      })
      .collect(Collectors.joining(", "));
  }

  public static String formatEffects(Collection<String> effectIds) {
    if (effectIds == null || effectIds.isEmpty()) return "";
    return effectIds.stream()
      .filter(Objects::nonNull)
      .map(id -> {
        Identifier parsed = Identifier.tryParse(id);
        if (parsed != null && Registries.STATUS_EFFECT.containsId(parsed)) {
          StatusEffect effect = Registries.STATUS_EFFECT.get(parsed);
          if (effect != null) {
            return "<lang:'" + effect.getTranslationKey() + "'>";
          }
        }
        return prettifyIdentifier(id);
      })
      .collect(Collectors.joining(", "));
  }

  public static String formatWorlds(Collection<String> worlds) {
    if (worlds == null || worlds.isEmpty()) return "";
    Map<String, String> worldMap = CobbleUtils.language != null ? CobbleUtils.language.getWorlds() : null;
    return worlds.stream()
      .filter(Objects::nonNull)
      .map(w -> worldMap != null && worldMap.containsKey(w) ? worldMap.get(w) : prettifyIdentifier(w))
      .collect(Collectors.joining(", "));
  }

  public static String formatBiomes(Collection<String> biomes) {
    if (biomes == null || biomes.isEmpty()) return "";
    Map<String, String> biomeMap = CobbleUtils.language != null ? CobbleUtils.language.getBiomes() : null;
    return biomes.stream()
      .filter(Objects::nonNull)
      .map(b -> {
        if (biomeMap != null && biomeMap.containsKey(b)) {
          return biomeMap.get(b);
        }
        Identifier parsed = Identifier.tryParse(b);
        if (parsed != null) {
          return "<lang:'biome." + parsed.getNamespace() + "." + parsed.getPath() + "'>";
        }
        return prettifyIdentifier(b);
      })
      .collect(Collectors.joining(", "));
  }

  public static String formatZone(@Nullable ZoneShape zone) {
    if (zone == null) return "Zone";
    if (zone instanceof CuboidShape cuboid && cuboid.getMin() != null && cuboid.getMax() != null) {
      return "(" + cuboid.getMin().getX() + ", " + cuboid.getMin().getY() + ", " + cuboid.getMin().getZ()
        + ") - (" + cuboid.getMax().getX() + ", " + cuboid.getMax().getY() + ", " + cuboid.getMax().getZ() + ")";
    }
    if (zone instanceof SphereShape sphere && sphere.getCenter() != null) {
      return "(" + sphere.getCenter().getX() + ", " + sphere.getCenter().getY() + ", " + sphere.getCenter().getZ()
        + ") r=" + DECIMAL_FMT.format(sphere.getRadius());
    }
    if (zone instanceof CylinderShape cyl && cyl.getCenter() != null) {
      return "(" + cyl.getCenter().x() + ", " + cyl.getCenter().z()
        + ") r=" + DECIMAL_FMT.format(cyl.getRadius()) + ", Y=" + cyl.getMinY() + ".." + cyl.getMaxY();
    }
    if (zone instanceof PolygonShape poly) {
      return "Area (Y=" + poly.getMinY() + ".." + poly.getMaxY() + ")";
    }
    if (zone instanceof CompositeShape comp && comp.getShapes() != null && !comp.getShapes().isEmpty()) {
      return comp.getShapes().stream().map(ConditionFormatter::formatZone).collect(Collectors.joining(" / "));
    }
    return zone.getType() != null ? prettifyIdentifier(zone.getType()) : "Zone";
  }

  public static String formatMinecraftClock(long ticks) {
    long normalized = ((ticks % 24000L) + 24000L) % 24000L;
    int totalMinutes = (int) (((normalized + 6000L) % 24000L) * 60L / 1000L);
    int hours = totalMinutes / 60;
    int mins = totalMinutes % 60;
    return String.format("%02d:%02d", hours, mins);
  }

  public static String formatAmplifierRoman(int minAmplifier) {
    if (minAmplifier <= 0) return "";
    int level = minAmplifier + 1;
    return switch (level) {
      case 2 -> " II";
      case 3 -> " III";
      case 4 -> " IV";
      case 5 -> " V";
      case 6 -> " VI";
      case 7 -> " VII";
      case 8 -> " VIII";
      case 9 -> " IX";
      case 10 -> " X";
      default -> " " + level;
    };
  }

  public static String formatPokemonFilter(@Nullable PokemonBlackList filter) {
    if (filter == null) return "Pokémon";
    List<String> parts = new ArrayList<>();

    if (filter.getPokemons() != null && !filter.getPokemons().isEmpty()) {
      List<String> species = filter.getPokemons().stream()
        .filter(Objects::nonNull)
        .filter(s -> !s.equalsIgnoreCase("egg") && !s.equalsIgnoreCase("pokestop"))
        .map(s -> s.equals("*") ? "Any Pokémon" : "<lang:'cobblemon.species." + cleanPath(s) + ".name'>")
        .toList();
      if (!species.isEmpty()) {
        parts.add(String.join("/", species));
      }
    }

    if (filter.getTypes() != null && !filter.getTypes().isEmpty()) {
      Map<String, String> typeMap = CobbleUtils.language != null ? CobbleUtils.language.getTypes() : null;
      List<String> types = filter.getTypes().stream()
        .filter(Objects::nonNull)
        .filter(t -> !t.equalsIgnoreCase("water_example"))
        .map(t -> {
          String lower = t.toLowerCase(Locale.ROOT);
          return typeMap != null && typeMap.containsKey(lower)
            ? typeMap.get(lower)
            : "<lang:'cobblemon.type." + lower + "'>";
        })
        .toList();
      if (!types.isEmpty()) {
        parts.add(String.join("/", types));
      }
    }

    if (filter.getLabels() != null && !filter.getLabels().isEmpty() && parts.isEmpty()) {
      parts.add(filter.getLabels().stream()
        .filter(Objects::nonNull)
        .map(ConditionFormatter::prettifyIdentifier)
        .collect(Collectors.joining("/")));
    }

    if (filter.getForms() != null && !filter.getForms().isEmpty()) {
      parts.add(filter.getForms().stream()
        .filter(Objects::nonNull)
        .map(ConditionFormatter::prettifyIdentifier)
        .collect(Collectors.joining("/")));
    }

    if (filter.getAspects() != null && !filter.getAspects().isEmpty()) {
      parts.add(filter.getAspects().stream()
        .filter(Objects::nonNull)
        .map(ConditionFormatter::prettifyIdentifier)
        .collect(Collectors.joining("/")));
    }

    if (filter.getProperties() != null && !filter.getProperties().isEmpty()) {
      List<String> props = filter.getProperties().stream()
        .filter(p -> p != null && !p.isBlank())
        .map(p -> p.equalsIgnoreCase("shiny=true") || p.equalsIgnoreCase("shiny") ? "Shiny" : p)
        .toList();
      if (!props.isEmpty()) {
        parts.add(String.join(", ", props));
      }
    }

    if (filter.getEggGroups() != null && !filter.getEggGroups().isEmpty() && parts.isEmpty()) {
      parts.add(filter.getEggGroups().stream()
        .filter(Objects::nonNull)
        .map(EggGroup::name)
        .map(ConditionFormatter::prettifyIdentifier)
        .collect(Collectors.joining("/")));
    }

    return parts.isEmpty() ? "Pokémon" : String.join(" ", parts);
  }

  public static String prettifyIdentifier(String raw) {
    if (raw == null || raw.isBlank()) return "";
    String path = cleanPath(raw);
    String[] tokens = path.replace('-', '_').replace('.', '_').replace('/', '_').split("_");
    StringBuilder sb = new StringBuilder();
    for (String token : tokens) {
      if (token.isEmpty()) continue;
      if (!sb.isEmpty()) sb.append(' ');
      sb.append(Character.toUpperCase(token.charAt(0)));
      if (token.length() > 1) {
        sb.append(token.substring(1).toLowerCase(Locale.ROOT));
      }
    }
    return sb.toString();
  }

  private static String cleanPath(String raw) {
    int colon = raw.indexOf(':');
    return colon >= 0 ? raw.substring(colon + 1) : raw;
  }

  // =========================================================================
  // BUILT-IN REGISTRATIONS
  // =========================================================================

  private static void registerBuiltInDefaults() {
    DEFAULT_MESSAGES.put("PERMISSION", "Requires permission: %permission%");
    DEFAULT_MESSAGES.put("WORLD", "Be in world: %worlds%");
    DEFAULT_MESSAGES.put("SERVER", "Be on server: %servers%");
    DEFAULT_MESSAGES.put("BIOME", "Be in biome: %biomes%");
    DEFAULT_MESSAGES.put("ZONE", "Be inside zone: %zone%");
    DEFAULT_MESSAGES.put("STRUCTURE", "Be inside structure: %structures%");
    DEFAULT_MESSAGES.put("NEAR_BLOCK", "Stand within %radius% blocks of: %blocks%");
    DEFAULT_MESSAGES.put("HEIGHT", "Altitude between Y=%min% and Y=%max%");
    DEFAULT_MESSAGES.put("HEIGHT_MIN", "Altitude at least Y=%min%");
    DEFAULT_MESSAGES.put("HEIGHT_MAX", "Altitude at most Y=%max%");
    DEFAULT_MESSAGES.put("LIGHT_LEVEL", "Light level between %min% and %max% (%type%)");
    DEFAULT_MESSAGES.put("TIME_OF_DAY_MINECRAFT", "In-game time between %min_clock% and %max_clock%");
    DEFAULT_MESSAGES.put("WEATHER_RAIN", "During rainy weather");
    DEFAULT_MESSAGES.put("WEATHER_THUNDER", "During a thunderstorm");
    DEFAULT_MESSAGES.put("WEATHER_CLEAR", "During clear weather");
    DEFAULT_MESSAGES.put("GAME_MODE", "Game mode: %gamemodes%");
    DEFAULT_MESSAGES.put("HEALTH", "Health between %min% and %max% ❤");
    DEFAULT_MESSAGES.put("HUNGER", "Hunger between %min% and %max%");
    DEFAULT_MESSAGES.put("EXPERIENCE_LEVEL", "XP level between %min% and %max%");
    DEFAULT_MESSAGES.put("EXPERIENCE_LEVEL_MIN", "Reach XP level %min%");
    DEFAULT_MESSAGES.put("HOLDING_ITEM", "Hold in hand: %items%");
    DEFAULT_MESSAGES.put("HAS_ITEM", "Carry at least %amount%x %items%");
    DEFAULT_MESSAGES.put("EFFECT", "Active effect: %effects%%amplifier%");
    DEFAULT_MESSAGES.put("SNEAKING", "Must be sneaking");
    DEFAULT_MESSAGES.put("NOT_SNEAKING", "Must not be sneaking");
    DEFAULT_MESSAGES.put("ON_FIRE", "Must be on fire");
    DEFAULT_MESSAGES.put("NOT_ON_FIRE", "Must not be on fire");
    DEFAULT_MESSAGES.put("IN_WATER", "Must be in water");
    DEFAULT_MESSAGES.put("NOT_IN_WATER", "Must not be in water");
    DEFAULT_MESSAGES.put("REAL_TIME", "Available between %min% and %max% (real time)");
    DEFAULT_MESSAGES.put("DAY_OF_WEEK", "Available on: %days%");
    DEFAULT_MESSAGES.put("DAY_OF_MONTH", "Available on day(s) of month: %days%");
    DEFAULT_MESSAGES.put("WEEK_OF_YEAR", "Available during weeks %min% - %max%");
    DEFAULT_MESSAGES.put("MONTH", "Available during: %months%");
    DEFAULT_MESSAGES.put("YEAR", "Available in year(s): %years%");
    DEFAULT_MESSAGES.put("DATE_RANGE", "Available from %start% to %end%");
    DEFAULT_MESSAGES.put("RANDOM_CHANCE", "%chance%% chance");
    DEFAULT_MESSAGES.put("MOLANG", "Special condition requirement");
    DEFAULT_MESSAGES.put("HAS_POKEMON_PARTY", "Have in party: %filter%");
    DEFAULT_MESSAGES.put("HAS_POKEMON_PARTY_AMOUNT", "Have at least %amount%x in party: %filter%");
    DEFAULT_MESSAGES.put("POKEMON_LEVEL_ANY", "Have a Pokémon at level %min% - %max% in party");
    DEFAULT_MESSAGES.put("POKEMON_LEVEL_ANY_MIN", "Have a Pokémon of at least level %min% in party");
    DEFAULT_MESSAGES.put("POKEMON_LEVEL_ALL", "All party Pokémon between level %min% and %max%");
    DEFAULT_MESSAGES.put("STATS", "Reach %value% in %stat%");
  }

  private static void registerBuiltInExtractors() {
    registerExtractor(PermissionCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(PermissionCondition c, ServerPlayerEntity p) {
        return PermissionCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(PermissionCondition c, ServerPlayerEntity p) {
        return Map.of("permission", c.getPermission() != null ? c.getPermission() : "");
      }
    });

    registerExtractor(WorldCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(WorldCondition c, ServerPlayerEntity p) {
        return WorldCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(WorldCondition c, ServerPlayerEntity p) {
        return Map.of("worlds", formatWorlds(c.getWorlds()));
      }
    });

    registerExtractor(ServerCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(ServerCondition c, ServerPlayerEntity p) {
        return ServerCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(ServerCondition c, ServerPlayerEntity p) {
        String servers = c.getServers() != null ? String.join(", ", c.getServers()) : "";
        return Map.of("servers", servers);
      }
    });

    registerExtractor(BiomeCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(BiomeCondition c, ServerPlayerEntity p) {
        return BiomeCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(BiomeCondition c, ServerPlayerEntity p) {
        return Map.of("biomes", formatBiomes(c.getBiomes()));
      }
    });

    registerExtractor(ZoneCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(ZoneCondition c, ServerPlayerEntity p) {
        return ZoneCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(ZoneCondition c, ServerPlayerEntity p) {
        return Map.of("zone", formatZone(c.getZone()));
      }
    });

    registerExtractor(StructureCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(StructureCondition c, ServerPlayerEntity p) {
        return StructureCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(StructureCondition c, ServerPlayerEntity p) {
        String structures = c.getStructures() != null
          ? c.getStructures().stream().map(ConditionFormatter::prettifyIdentifier).collect(Collectors.joining(", "))
          : "";
        return Map.of("structures", structures);
      }
    });

    registerExtractor(NearBlockCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(NearBlockCondition c, ServerPlayerEntity p) {
        return NearBlockCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(NearBlockCondition c, ServerPlayerEntity p) {
        return Map.of(
          "blocks", formatBlocks(c.getBlockIds()),
          "radius", String.valueOf(c.getRadius())
        );
      }
    });

    registerExtractor(HeightCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(HeightCondition c, ServerPlayerEntity p) {
        if (c.getMaxHeight() >= 320 && c.getMinHeight() > -64) return "HEIGHT_MIN";
        if (c.getMinHeight() <= -64 && c.getMaxHeight() < 320) return "HEIGHT_MAX";
        return HeightCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(HeightCondition c, ServerPlayerEntity p) {
        return Map.of(
          "min", String.valueOf(c.getMinHeight()),
          "max", String.valueOf(c.getMaxHeight())
        );
      }
    });

    registerExtractor(LightLevelCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(LightLevelCondition c, ServerPlayerEntity p) {
        return LightLevelCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(LightLevelCondition c, ServerPlayerEntity p) {
        return Map.of(
          "min", String.valueOf(c.getMinLight()),
          "max", String.valueOf(c.getMaxLight()),
          "type", c.getLightType() != null ? prettifyIdentifier(c.getLightType()) : "Block"
        );
      }
    });

    registerExtractor(TimeOfDayMinecraftCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(TimeOfDayMinecraftCondition c, ServerPlayerEntity p) {
        return TimeOfDayMinecraftCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(TimeOfDayMinecraftCondition c, ServerPlayerEntity p) {
        return Map.of(
          "min", String.valueOf(c.getMinTime()),
          "max", String.valueOf(c.getMaxTime()),
          "min_clock", formatMinecraftClock(c.getMinTime()),
          "max_clock", formatMinecraftClock(c.getMaxTime())
        );
      }
    });

    registerExtractor(WeatherCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(WeatherCondition c, ServerPlayerEntity p) {
        if (c.isRequiresThundering()) return "WEATHER_THUNDER";
        return c.isRequiresRaining() ? "WEATHER_RAIN" : "WEATHER_CLEAR";
      }

      @Override
      public Map<String, String> placeholders(WeatherCondition c, ServerPlayerEntity p) {
        return Collections.emptyMap();
      }
    });

    registerExtractor(GameModeCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(GameModeCondition c, ServerPlayerEntity p) {
        return GameModeCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(GameModeCondition c, ServerPlayerEntity p) {
        String modes = c.getGameModes() != null
          ? c.getGameModes().stream().map(ConditionFormatter::prettifyIdentifier).collect(Collectors.joining(", "))
          : "";
        return Map.of("gamemodes", modes);
      }
    });

    registerExtractor(HealthCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(HealthCondition c, ServerPlayerEntity p) {
        return HealthCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(HealthCondition c, ServerPlayerEntity p) {
        return Map.of(
          "min", DECIMAL_FMT.format(c.getMinHealth()),
          "max", DECIMAL_FMT.format(c.getMaxHealth())
        );
      }
    });

    registerExtractor(HungerCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(HungerCondition c, ServerPlayerEntity p) {
        return HungerCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(HungerCondition c, ServerPlayerEntity p) {
        return Map.of(
          "min", String.valueOf(c.getMinHunger()),
          "max", String.valueOf(c.getMaxHunger())
        );
      }
    });

    registerExtractor(ExperienceLevelCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(ExperienceLevelCondition c, ServerPlayerEntity p) {
        return c.getMaxLevel() == Integer.MAX_VALUE ? "EXPERIENCE_LEVEL_MIN" : ExperienceLevelCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(ExperienceLevelCondition c, ServerPlayerEntity p) {
        return Map.of(
          "min", String.valueOf(c.getMinLevel()),
          "max", String.valueOf(c.getMaxLevel())
        );
      }
    });

    registerExtractor(HoldingItemCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(HoldingItemCondition c, ServerPlayerEntity p) {
        return HoldingItemCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(HoldingItemCondition c, ServerPlayerEntity p) {
        return Map.of("items", formatItems(c.getItemIds()));
      }
    });

    registerExtractor(HasItemCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(HasItemCondition c, ServerPlayerEntity p) {
        return HasItemCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(HasItemCondition c, ServerPlayerEntity p) {
        return Map.of(
          "items", formatItems(c.getItemIds()),
          "amount", String.valueOf(c.getMinAmount())
        );
      }
    });

    registerExtractor(EffectCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(EffectCondition c, ServerPlayerEntity p) {
        return EffectCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(EffectCondition c, ServerPlayerEntity p) {
        return Map.of(
          "effects", formatEffects(c.getEffects()),
          "amplifier", formatAmplifierRoman(c.getMinAmplifier()),
          "min_amplifier", String.valueOf(c.getMinAmplifier())
        );
      }
    });

    registerExtractor(SneakingCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(SneakingCondition c, ServerPlayerEntity p) {
        return c.isRequiresSneaking() ? "SNEAKING" : "NOT_SNEAKING";
      }

      @Override
      public Map<String, String> placeholders(SneakingCondition c, ServerPlayerEntity p) {
        return Collections.emptyMap();
      }
    });

    registerExtractor(OnFireCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(OnFireCondition c, ServerPlayerEntity p) {
        return c.isRequiresOnFire() ? "ON_FIRE" : "NOT_ON_FIRE";
      }

      @Override
      public Map<String, String> placeholders(OnFireCondition c, ServerPlayerEntity p) {
        return Collections.emptyMap();
      }
    });

    registerExtractor(InWaterCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(InWaterCondition c, ServerPlayerEntity p) {
        return c.isRequiresInWater() ? "IN_WATER" : "NOT_IN_WATER";
      }

      @Override
      public Map<String, String> placeholders(InWaterCondition c, ServerPlayerEntity p) {
        return Collections.emptyMap();
      }
    });

    registerExtractor(RealTimeCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(RealTimeCondition c, ServerPlayerEntity p) {
        return RealTimeCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(RealTimeCondition c, ServerPlayerEntity p) {
        return Map.of(
          "min", c.getMinTime() != null ? c.getMinTime() : "",
          "max", c.getMaxTime() != null ? c.getMaxTime() : ""
        );
      }
    });

    registerExtractor(DayOfWeekCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(DayOfWeekCondition c, ServerPlayerEntity p) {
        return DayOfWeekCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(DayOfWeekCondition c, ServerPlayerEntity p) {
        String days = c.getDays() != null
          ? c.getDays().stream().map(ConditionFormatter::prettifyIdentifier).collect(Collectors.joining(", "))
          : "";
        return Map.of("days", days);
      }
    });

    registerExtractor(DayOfMonthCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(DayOfMonthCondition c, ServerPlayerEntity p) {
        return DayOfMonthCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(DayOfMonthCondition c, ServerPlayerEntity p) {
        String days = c.getDays() != null
          ? c.getDays().stream().sorted().map(String::valueOf).collect(Collectors.joining(", "))
          : "";
        return Map.of("days", days);
      }
    });

    registerExtractor(WeekOfYearCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(WeekOfYearCondition c, ServerPlayerEntity p) {
        return WeekOfYearCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(WeekOfYearCondition c, ServerPlayerEntity p) {
        return Map.of(
          "min", String.valueOf(c.getMinWeek()),
          "max", String.valueOf(c.getMaxWeek())
        );
      }
    });

    registerExtractor(MonthCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(MonthCondition c, ServerPlayerEntity p) {
        return MonthCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(MonthCondition c, ServerPlayerEntity p) {
        String months = c.getMonths() != null
          ? c.getMonths().stream()
            .filter(m -> m != null && m >= 1 && m <= 12)
            .sorted()
            .map(m -> Month.of(m).getDisplayName(TextStyle.FULL, Locale.ENGLISH))
            .collect(Collectors.joining(", "))
          : "";
        return Map.of("months", months);
      }
    });

    registerExtractor(YearCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(YearCondition c, ServerPlayerEntity p) {
        return YearCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(YearCondition c, ServerPlayerEntity p) {
        String years = c.getYears() != null
          ? c.getYears().stream().sorted().map(String::valueOf).collect(Collectors.joining(", "))
          : "";
        return Map.of("years", years);
      }
    });

    registerExtractor(DateRangeCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(DateRangeCondition c, ServerPlayerEntity p) {
        return DateRangeCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(DateRangeCondition c, ServerPlayerEntity p) {
        return Map.of(
          "start", c.getStartDate() != null ? c.getStartDate() : "",
          "end", c.getEndDate() != null ? c.getEndDate() : ""
        );
      }
    });

    registerExtractor(RandomChanceCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(RandomChanceCondition c, ServerPlayerEntity p) {
        return RandomChanceCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(RandomChanceCondition c, ServerPlayerEntity p) {
        return Map.of("chance", DECIMAL_FMT.format(c.getChance() * 100.0));
      }
    });

    registerExtractor(MolangCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(MolangCondition c, ServerPlayerEntity p) {
        return MolangCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(MolangCondition c, ServerPlayerEntity p) {
        String expr = c.getExpression() != null ? String.join("; ", c.getExpression()) : "";
        return Map.of("expression", expr);
      }
    });

    registerExtractor(HasPokemonPartyCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(HasPokemonPartyCondition c, ServerPlayerEntity p) {
        return HasPokemonPartyCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(HasPokemonPartyCondition c, ServerPlayerEntity p) {
        return Map.of("filter", formatPokemonFilter(c.getFilter()));
      }
    });

    registerExtractor(HasPokemonPartyAmountCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(HasPokemonPartyAmountCondition c, ServerPlayerEntity p) {
        return HasPokemonPartyAmountCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(HasPokemonPartyAmountCondition c, ServerPlayerEntity p) {
        return Map.of(
          "filter", formatPokemonFilter(c.getFilter()),
          "amount", String.valueOf(c.getSize())
        );
      }
    });

    registerExtractor(PokemonLevelCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(PokemonLevelCondition c, ServerPlayerEntity p) {
        if (c.isAnyInParty()) {
          return c.getMaxLevel() >= 100 ? "POKEMON_LEVEL_ANY_MIN" : "POKEMON_LEVEL_ANY";
        }
        return "POKEMON_LEVEL_ALL";
      }

      @Override
      public Map<String, String> placeholders(PokemonLevelCondition c, ServerPlayerEntity p) {
        return Map.of(
          "min", String.valueOf(c.getMinLevel()),
          "max", String.valueOf(c.getMaxLevel())
        );
      }
    });

    registerExtractor(StatsCondition.class, new ReasonExtractor<>() {
      @Override
      public String reasonKey(StatsCondition c, ServerPlayerEntity p) {
        return StatsCondition.TYPE;
      }

      @Override
      public Map<String, String> placeholders(StatsCondition c, ServerPlayerEntity p) {
        return Map.of(
          "type", prettifyIdentifier(c.getTypeId()),
          "stat", prettifyIdentifier(c.getStatId()),
          "value", String.valueOf(c.getRequiredValue())
        );
      }
    });
  }
}
