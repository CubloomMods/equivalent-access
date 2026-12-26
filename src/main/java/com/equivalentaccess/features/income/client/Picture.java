package com.equivalentaccess.features.income.client;

import net.minecraft.resources.ResourceLocation;

/**
 * A scene picture to draw.
 *
 * @param sprite its name among the game's GUI sprites, which animates it if it has frames
 * @param hasSign whether the holding's item goes on its blank sign
 */
record Picture(ResourceLocation sprite, boolean hasSign) {}
