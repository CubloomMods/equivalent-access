package com.equivalentaccess.features.chronicle.client.states;

import net.minecraft.resources.ResourceLocation;

/**
 * A scene picture to draw.
 *
 * @param sprite its name among the game's GUI sprites
 * @param hasSign whether the story's item goes on its blank sign
 */
public record PictureState(ResourceLocation sprite, boolean hasSign) {}
