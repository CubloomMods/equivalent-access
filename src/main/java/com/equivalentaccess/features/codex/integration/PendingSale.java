package com.equivalentaccess.features.codex.integration;

import net.minecraft.world.item.ItemStack;

/** A sale the player was asked about: where the stack was, how many, and what it looked like. */
record PendingSale(int question, int source, int count, ItemStack stack) {}
