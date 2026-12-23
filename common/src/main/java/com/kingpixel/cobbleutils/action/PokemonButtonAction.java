package com.kingpixel.cobbleutils.action;

import ca.landonjw.gooeylibs2.api.button.ButtonAction;
import com.cobblemon.mod.common.pokemon.Pokemon;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * @author Carlos Varas Alonso - 29/06/2024 20:35
 */
@Getter
@Setter
public class PokemonButtonAction {
  private ButtonAction action;
  private Pokemon pokemon;
  private ServerPlayerEntity player;

  public PokemonButtonAction(ButtonAction action, Pokemon pokemon) {
    this.action = action;
    this.pokemon = pokemon;
    this.player = action != null ? action.getPlayer() : null;
  }

  public PokemonButtonAction(ServerPlayerEntity player, Pokemon pokemon) {
    this.action = null;
    this.pokemon = pokemon;
    this.player = player;
  }

  public ServerPlayerEntity getPlayer() {
    if (player != null) {
      return player;
    }
    return action != null ? action.getPlayer() : null;
  }
}
