package com.kingpixel.cobbleutils.Model.obtainMethods;

import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.cobbleutils.api.ConditionApi;
import com.kingpixel.cobbleutils.util.UtilsFile;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

/**
 * Custom Cobblemon {@link com.cobblemon.mod.common.api.tms.ObtainMethod} implementation that determines whether
 * a player can obtain, unlock, or craft a Technical Machine (TM) based on CobbleUtils {@link Condition} rules.
 *
 * <p>Registered with Cobblemon's {@link com.cobblemon.mod.common.util.adapters.TMObtainMethodAdapter} using the identifiers:
 * <ul>
 *   <li>{@code cobbleutils:condition}</li>
 *   <li>{@code cobbleutils:conditions}</li>
 * </ul>
 *
 * @author Carlos Varas Alonso
 */
@Getter
@Setter
public class ConditionObtainMethod extends BaseObtainMethod {
  /**
   * Primary identifier for this obtain method in TM datapack JSON definitions.
   */
  public static final Identifier ID = Identifier.of(CobbleUtils.MOD_ID, "condition");

  /**
   * Plural alias identifier for convenience in TM datapack JSON definitions.
   */
  public static final Identifier ID_PLURAL = Identifier.of(CobbleUtils.MOD_ID, "conditions");

  /**
   * Type token used to deserialize condition lists.
   */
  private static final Type CONDITION_LIST_TYPE = new TypeToken<List<Condition>>() {}.getType();

  /**
   * Raw JSON representation of the condition(s).
   */
  private JsonElement conditions;

  /**
   * Cached list of parsed conditions to avoid repeated JSON deserialization.
   */
  private transient List<Condition> parsedConditions;

  /**
   * Default constructor for GSON deserialization.
   */
  public ConditionObtainMethod() {
    super();
  }

  /**
   * Constructs a new {@link ConditionObtainMethod} with explicit conditions and passive flag.
   *
   * @param conditions the raw JSON element representing one or more conditions
   * @param passive    whether this obtain method is passively obtained
   */
  public ConditionObtainMethod(JsonElement conditions, boolean passive) {
    super(passive);
    this.conditions = conditions;
  }

  /**
   * Registers this obtain method with Cobblemon's {@link com.cobblemon.mod.common.util.adapters.TMObtainMethodAdapter}.
   */
  public static void register() {
    register(ConditionObtainMethod.class, ID, ID_PLURAL);
  }

  /**
   * Retrieves the parsed conditions list, lazily deserializing the raw JSON on first access.
   *
   * @return a non-null list of conditions to check
   */
  public List<Condition> getConditions() {
    if (parsedConditions == null) {
      if (conditions == null || conditions.isJsonNull()) {
        parsedConditions = Collections.emptyList();
      } else {
        try {
          if (conditions.isJsonArray()) {
            List<Condition> list = UtilsFile.getGson().fromJson(conditions, CONDITION_LIST_TYPE);
            parsedConditions = list != null ? list : Collections.emptyList();
          } else if (conditions.isJsonObject()) {
            Condition single = UtilsFile.getGson().fromJson(conditions, Condition.class);
            parsedConditions = single != null ? Collections.singletonList(single) : Collections.emptyList();
          } else {
            logStructureError(
                "ConditionObtainMethod",
                conditions,
                "JSON Array [...] or JSON Object {...}",
                "Provide conditions as an array: \"conditions\": [ { \"type\": \"...\" } ]",
                "Or as a single object: \"conditions\": { \"type\": \"...\" }",
                "Check catalog at: https://github.com/zonary123/CobbleUtils/blob/1.21.1/TM_OBTAIN_METHODS.md"
            );
            parsedConditions = Collections.emptyList();
          }
        } catch (Exception e) {
          logParseError(
              "ConditionObtainMethod",
              e,
              conditions,
              "Verify that each condition object has a valid 'type' property (e.g. 'cobbleutils:permission', 'cobbleutils:biome').",
              "Check for syntax typos in field names and brackets/commas in your datapack JSON.",
              "See full condition specification & examples in TM_OBTAIN_METHODS.md or https://github.com/zonary123/CobbleUtils/blob/1.21.1/TM_OBTAIN_METHODS.md"
          );
          parsedConditions = Collections.emptyList();
        }
      }
    }
    return parsedConditions;
  }

  /**
   * Checks whether the specified player satisfies all configured conditions to obtain or use the TM.
   *
   * @param serverPlayerEntity the server player entity to check
   * @return {@code true} if all conditions are satisfied, {@code false} otherwise
   */
  @Override
  public boolean matches(@NotNull ServerPlayerEntity serverPlayerEntity) {
    try {
      List<Condition> conds = getConditions();
      if (conds.isEmpty()) return true;
      return ConditionApi.check(conds, serverPlayerEntity);
    } catch (Exception e) {
      logEvaluationError(
          "ConditionObtainMethod",
          serverPlayerEntity.getName().getString(),
          e,
          "Evaluating TM obtain conditions",
          "Check if any configured condition references invalid Cobblemon species, items, or biomes."
      );
      return false;
    }
  }
}
