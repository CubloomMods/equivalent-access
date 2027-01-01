package com.equivalentaccess.features.chronicle.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.chronicle.client.states.FrameState;
import com.equivalentaccess.features.chronicle.client.states.PictureState;
import com.equivalentaccess.features.chronicle.client.states.SheetState;
import com.equivalentaccess.features.chronicle.game.dtos.ChronicleRowDto;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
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

    /** The frames in a sprite's file and the order they show in. */
    static SheetState sheet(ResourceLocation name) {
        SpriteContents contents =
                Minecraft.getInstance().getGuiSprites().getSprite(name).contents();
        Optional<AnimationMetadataSection> animation =
                contents.metadata().getSection(AnimationMetadataSection.SERIALIZER);
        if (animation.isEmpty()) return new SheetState(1, List.of());
        List<FrameState> steps = new ArrayList<>();
        animation.get().forEachFrame((index, ticks) -> steps.add(new FrameState(index, ticks)));
        int[] frames = contents.getUniqueFrames().toArray();
        if (steps.isEmpty()) {
            for (int index : frames) {
                steps.add(new FrameState(index, animation.get().getDefaultFrameTime()));
            }
        }
        return new SheetState(Arrays.stream(frames).max().orElse(0) + 1, steps);
    }

    /**
     * The file a sprite is read from, held as a plain texture with every frame. A mod that animates
     * textures, such as GeckoLib, would otherwise load only one frame of a moving scene.
     */
    static ResourceLocation file(ResourceLocation name) {
        ResourceLocation file = name.withPath("textures/gui/sprites/" + name.getPath() + ".png");
        TextureManager textures = Minecraft.getInstance().getTextureManager();
        if (textures.getTexture(file, null) == null) {
            textures.register(file, new SimpleTexture(file));
        }
        return file;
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
