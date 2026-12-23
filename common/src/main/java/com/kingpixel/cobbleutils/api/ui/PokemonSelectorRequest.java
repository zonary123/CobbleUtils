package com.kingpixel.cobbleutils.api.ui;

import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * GooeyLibs-free request passed to a custom {@link PokemonSelectorMenuProvider}.
 *
 * @param player               the player opening the selector
 * @param initialMode          initial view mode ({@link PokemonSelectorMode#PARTY} or {@link PokemonSelectorMode#PC})
 * @param startPosition        starting index for PC pagination
 * @param titleParty           configured title for the party view
 * @param titlePc              configured title for the PC view
 * @param partySlots           pre-computed party slot view models
 * @param pcSlots              pre-computed allowed PC Pokémon view models
 * @param requiresConfirmation {@code true} if the caller expects a confirmation step before selection
 * @param onSelect             callback invoked with {@code (player, selectedPokemon)}
 * @param onClose              callback invoked when the player closes or cancels the menu
 */
public record PokemonSelectorRequest(
  ServerPlayerEntity player,
  PokemonSelectorMode initialMode,
  int startPosition,
  String titleParty,
  String titlePc,
  List<PokemonSelectorSlot> partySlots,
  List<PokemonSelectorSlot> pcSlots,
  boolean requiresConfirmation,
  BiConsumer<ServerPlayerEntity, Pokemon> onSelect,
  Consumer<ServerPlayerEntity> onClose
) {
  public PokemonSelectorRequest {
    initialMode = initialMode == null ? PokemonSelectorMode.PARTY : initialMode;
    partySlots = partySlots == null ? List.of() : List.copyOf(partySlots);
    pcSlots = pcSlots == null ? List.of() : List.copyOf(pcSlots);
  }

  /**
   * Notifies the caller that the player selected the given Pokémon.
   */
  public void select(Pokemon pokemon) {
    if (onSelect != null && player != null && pokemon != null) {
      onSelect.accept(player, pokemon);
    }
  }

  /**
   * Notifies the caller that the player closed or cancelled the selector.
   */
  public void close() {
    if (onClose != null && player != null) {
      onClose.accept(player);
    }
  }
}
