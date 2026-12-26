package com.equivalentaccess.shared.platform.calculators;

import com.equivalentaccess.core.constants.Constants;
import java.nio.file.Path;
import net.neoforged.fml.loading.FMLPaths;

/** Where the mod's files are. */
public final class ModPathCalculator {
    /** Holds functions only: never made. */
    private ModPathCalculator() {}

    /** A file or folder under {@code config/equivalent_access/}. */
    public static Path config(String name) {
        return FMLPaths.CONFIGDIR.get().resolve(Constants.Mod.MOD_ID).resolve(name);
    }
}
