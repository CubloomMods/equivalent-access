package com.equivalentaccess.features.codex.game.states;

import net.minecraft.world.item.ItemStack;

/** A sale the player was asked about: where the stack was, how many, and what it looked like. */
public record PendingSaleState(int question, int source, int count, ItemStack stack) {}
