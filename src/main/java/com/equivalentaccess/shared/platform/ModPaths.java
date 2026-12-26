package com.equivalentaccess.shared.platform;

import com.equivalentaccess.core.constants.ModConstants;
import java.nio.file.Path;
import net.neoforged.fml.loading.FMLPaths;

/** Where the mod's files are. */
public final class ModPaths {
    /** Holds functions only: never made. */
    private ModPaths() {}

    /** A file or folder under {@code config/equivalent_access/}. */
    public static Path config(String name) {
        return FMLPaths.CONFIGDIR.get().resolve(ModConstants.MOD_ID).resolve(name);
    }
}
