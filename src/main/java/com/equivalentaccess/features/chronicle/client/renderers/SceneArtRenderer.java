package com.equivalentaccess.features.chronicle.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.chronicle.client.states.PictureState;
import com.equivalentaccess.features.chronicle.game.dtos.ChronicleRowDto;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/** The ink scene of a story: a resource pack's sprite, or the workshop with the item. */
final class SceneArtRenderer {
    /** Only the static lookups are used. */
    private SceneArtRenderer() {}

    /** The picture to draw for a row, and whether it is the workshop, whose sign is blank. */
    static PictureState of(ChronicleRowDto row) {
        Optional<ResourceLocation> named =
                sprite(row.scene(), row.stage())
                        .filter(at -> !row.scene().equals(Constants.Income.DEFAULT_SCENE))
                        .filter(SceneArtRenderer::exists);
        return named.map(found -> new PictureState(found, false))
                .orElseGet(() ->
                        new PictureState(
                                sprite(Constants.Income.DEFAULT_SCENE, row.stage()).orElseThrow(),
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
                                        "chronicle/" + id.getPath() + "_" + stage)));
    }
}
