package com.equivalentaccess.features.income.client;

import net.minecraft.resources.ResourceLocation;

/**
 * A scene picture to draw.
 *
 * @param texture where it is
 * @param hasSign whether the holding's item goes on its blank sign
 */
record Picture(ResourceLocation texture, boolean hasSign) {}
