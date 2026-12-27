package com.equivalentaccess.features.codex.game.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.data.models.CodexThemeModel;
import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

/** The theme of the resource packs in use; reloaded with them. */
public final class CodexThemesService implements ResourceManagerReloadListener {
    /** The colours of the loaded resource packs. */
    private CodexThemeEntity current = CodexThemeEntity.DEFAULT;

    /** The colours to draw with. */
    public CodexThemeEntity current() {
        return current;
    }

    /** Reads the file of the highest resource pack that has one. */
    @Override
    public void onResourceManagerReload(ResourceManager resources) {
        current = CodexThemeEntity.DEFAULT;
        resources
                .getResource(ModIdFormatter.id("codex_theme.json"))
                .ifPresent(resource -> {
                    try (BufferedReader reader = resource.openAsReader()) {
                        current =
                                CodexThemeModel.fromJson(
                                        JsonParser.parseReader(reader).getAsJsonObject());
                    } catch (IOException | RuntimeException ex) {
                        Constants.Mod.LOG.error("Could not read codex_theme.json", ex);
                    }
                });
    }
}
