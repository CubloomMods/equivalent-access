package com.equivalentaccess.shared.platform;

import com.equivalentaccess.core.constants.ModConstants;
import net.minecraft.resources.ResourceLocation;

/** Registry and message names in the mod's namespace. */
public final class ModIds {
    /** Holds functions only: never made. */
    private ModIds() {}

    /** {@code equivalent_access:<path>}. */
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ModConstants.MOD_ID, path);
    }
}
