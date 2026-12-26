package com.equivalentaccess.features.income.client;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.integration.EstateRow;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/** The ink scene of a holding: a resource pack's sprite, or the workshop with the item. */
final class SceneArt {
    /** Only the static lookups are used. */
    private SceneArt() {}

    /** The picture to draw for a row, and whether it is the workshop, whose sign is blank. */
    static Picture of(EstateRow row) {
        Optional<ResourceLocation> named =
                sprite(row.scene(), row.stage())
                        .filter(at -> !row.scene().equals(IncomeConstants.DEFAULT_SCENE))
                        .filter(SceneArt::exists);
        return named.map(found -> new Picture(found, false))
                .orElseGet(() ->
                        new Picture(
                                sprite(IncomeConstants.DEFAULT_SCENE, row.stage()).orElseThrow(),
                                true));
    }

    /** Whether some resource pack or the mod has the sprite. */
    private static boolean exists(ResourceLocation name) {
        return !Minecraft.getInstance()
                .getGuiSprites()
                .getSprite(name)
                .contents()
                .name()
                .equals(MissingTextureAtlasSprite.getLocation());
    }

    /** The sprite {@code namespace:name} has for a stage; empty for a bad id. */
    private static Optional<ResourceLocation> sprite(String scene, int stage) {
        return Optional.ofNullable(ResourceLocation.tryParse(scene))
                .flatMap(id ->
                        Optional.ofNullable(
                                ResourceLocation.tryBuild(
                                        id.getNamespace(),
                                        "estate/" + id.getPath() + "_" + stage)));
    }
}
