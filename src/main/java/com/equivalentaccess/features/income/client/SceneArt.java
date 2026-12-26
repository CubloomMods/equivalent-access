package com.equivalentaccess.features.income.client;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.integration.LedgerRow;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

/** The ink scene of a holding: a resource pack's picture, or the workshop with the item. */
final class SceneArt {
    /** Only the static lookups are used. */
    private SceneArt() {}

    /** The picture to draw for a row, and whether it is the workshop, whose sign is blank. */
    static Picture of(LedgerRow row) {
        return texture(row.scene(), row.stage())
                .filter(found -> !row.scene().equals(IncomeConstants.DEFAULT_SCENE))
                .map(found -> new Picture(found, false))
                .orElseGet(() ->
                        new Picture(
                                location(IncomeConstants.DEFAULT_SCENE, row.stage()).orElseThrow(),
                                true));
    }

    /** A scene's picture, if some resource pack or the mod has it. */
    private static Optional<ResourceLocation> texture(String scene, int stage) {
        return location(scene, stage)
                .filter(at ->
                        Minecraft.getInstance().getResourceManager().getResource(at).isPresent());
    }

    /** Where {@code namespace:name} keeps the picture of a stage; empty for a bad id. */
    private static Optional<ResourceLocation> location(String scene, int stage) {
        return Optional.ofNullable(ResourceLocation.tryParse(scene))
                .flatMap(id ->
                        Optional.ofNullable(
                                ResourceLocation.tryBuild(
                                        id.getNamespace(),
                                        "textures/gui/estate/"
                                                + id.getPath()
                                                + "_"
                                                + stage
                                                + ".png")));
    }
}
