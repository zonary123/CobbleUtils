package com.kingpixel.cobbleutils.Model.obtainMethods;

import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.api.PermissionApi;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Custom Cobblemon {@link com.cobblemon.mod.common.api.tms.ObtainMethod} implementation that determines whether
 * a player can unlock or craft a Technical Machine (TM) based on permissions.
 *
 * <p>Registered with Cobblemon's {@link com.cobblemon.mod.common.util.adapters.TMObtainMethodAdapter} using the
 * identifier {@code cobbleutils:permission}. It can be configured directly inside TM datapack JSON definitions.
 *
 * @author Carlos Varas Alonso
 */
@Getter
@Setter
public class PermissionObtainMethod extends BaseObtainMethod {
  /**
   * Unique resource identifier used to register and identify this obtain method in TM datapack JSON files.
   */
  public static final Identifier ID = Identifier.of(CobbleUtils.MOD_ID, "permission");

  /**
   * The permission node required to satisfy this obtain method (e.g. {@code "cobbleutils.obtain.mt1"}).
   */
  private String permission = "cobbleutils.obtain.mt1";

  /**
   * The default operator permission level required if a dedicated permission manager is not present.
   */
  private int level = 2;

  /**
   * Default constructor for GSON deserialization.
   */
  public PermissionObtainMethod() {
    super();
  }

  /**
   * Constructs a new {@link PermissionObtainMethod} with explicit permission, level, and passive settings.
   *
   * @param permission the required permission node string
   * @param level      the fallback permission level (e.g. OP level)
   * @param passive    whether this obtain method is passively obtained
   */
  public PermissionObtainMethod(String permission, int level, boolean passive) {
    super(passive);
    this.permission = permission;
    this.level = level;
  }

  /**
   * Registers this custom obtain method with Cobblemon's {@link com.cobblemon.mod.common.util.adapters.TMObtainMethodAdapter}.
   */
  public static void register() {
    register(PermissionObtainMethod.class, ID);
  }

  /**
   * Checks whether the specified player satisfies the permission condition to obtain or use the TM.
   *
   * @param serverPlayerEntity the server player entity to check
   * @return {@code true} if the player has the required permission node or OP level, {@code false} otherwise
   */
  @Override
  public boolean matches(@NotNull ServerPlayerEntity serverPlayerEntity) {
    try {
      if (permission == null || permission.isEmpty()) return true;
      return PermissionApi.hasPermission(serverPlayerEntity, permission, level);
    } catch (Exception e) {
      logEvaluationError(
          "PermissionObtainMethod",
          serverPlayerEntity.getName().getString(),
          e,
          "Permission node: " + permission + " (required level: " + level + ")",
          "Verify that your permissions plugin (e.g. LuckPerms) is loaded and functional.",
          "Check the permission node string in your TM datapack JSON."
      );
      return false;
    }
  }
}
