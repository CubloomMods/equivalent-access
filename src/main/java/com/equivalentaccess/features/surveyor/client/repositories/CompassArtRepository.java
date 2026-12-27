package com.equivalentaccess.features.surveyor.client.repositories;

import com.equivalentaccess.features.surveyor.client.calculators.CompassArtCalculator;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

/** Finds the pictures of a compass among the loaded resource packs. */
public final class CompassArtRepository {
    /** Answers already worked out, by look and layer; one per place and layer at most. */
    private final Map<String, ResourceLocation> found = new HashMap<>();

    /** The picture of one layer of a look, or the default's. */
    public ResourceLocation layer(String look, String layer) {
        return found.computeIfAbsent(
                look + "/" + layer,
                key -> {
                    List<String> paths = CompassArtCalculator.paths(look, layer);
                    return paths.stream()
                            .map(ModIdFormatter::id)
                            .filter(id ->
                                    Minecraft.getInstance()
                                            .getResourceManager()
                                            .getResource(id)
                                            .isPresent())
                            .findFirst()
                            .orElseGet(() -> ModIdFormatter.id(paths.get(paths.size() - 1)));
                });
    }

    /** Forgets everything, as resource packs changed. */
    public void clear() {
        found.clear();
    }
}
