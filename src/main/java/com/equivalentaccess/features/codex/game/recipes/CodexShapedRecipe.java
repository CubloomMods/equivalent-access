package com.equivalentaccess.features.codex.game.recipes;

import com.equivalentaccess.core.constants.Enums.CodexRecipe;
import com.equivalentaccess.features.codex.domain.entities.AccessSettingsEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

/**
 * A shaped recipe of the table or the tablet that crafts only while the world's settings allow it.
 * It asks as the player crafts, because the settings load after the recipes do.
 */
public final class CodexShapedRecipe extends ShapedRecipe {
    /** When this recipe works. */
    private final CodexRecipe when;

    /** Which ways into the Codex are on. */
    private final Supplier<AccessSettingsEntity> access;

    /** What makes these, which the game asks for to save and send one. */
    private final RecipeSerializer<CodexShapedRecipe> serializer;

    /** The shaped recipe {@code base}, working {@code when} the settings of {@code access} say. */
    private CodexShapedRecipe(
            ShapedRecipe base,
            CodexRecipe when,
            Supplier<AccessSettingsEntity> access,
            RecipeSerializer<CodexShapedRecipe> serializer) {
        super(
                base.getGroup(),
                base.category(),
                base.pattern,
                base.getResultItem(HolderLookup.Provider.create(Stream.empty())),
                base.showNotification());
        this.when = when;
        this.access = access;
        this.serializer = serializer;
    }

    /**
     * Makes nothing while the settings do not allow it. The grid still matches, because the crafter
     * remembers what matched and would not ask again after a setting changed.
     */
    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return access.get().crafts(when) ? super.assemble(input, registries) : ItemStack.EMPTY;
    }

    /** Its own, so that it is saved and sent with its condition. */
    @Override
    public RecipeSerializer<?> getSerializer() {
        return serializer;
    }

    /** Reads and sends a shaped recipe with one more field, {@code when}. */
    public static final class Serializer implements RecipeSerializer<CodexShapedRecipe> {
        /** The condition by its name in lower case. */
        private static final Codec<CodexRecipe> WHEN =
                Codec.STRING.comapFlatMap(
                        Serializer::read, when -> when.name().toLowerCase(Locale.ROOT));

        /** How it is written in a datapack. */
        private final MapCodec<CodexShapedRecipe> codec;

        /** How it goes to clients. */
        private final StreamCodec<RegistryFriendlyByteBuf, CodexShapedRecipe> streamCodec;

        /** Recipes that follow the settings of {@code access}. */
        public Serializer(Supplier<AccessSettingsEntity> access) {
            this.codec =
                    RecordCodecBuilder.mapCodec(instance ->
                            instance.group(
                                            WHEN.fieldOf("when").forGetter(r -> r.when),
                                            RecipeSerializer.SHAPED_RECIPE
                                                    .codec()
                                                    .forGetter(r -> r))
                                    .apply(
                                            instance,
                                            (when, base) ->
                                                    new CodexShapedRecipe(
                                                            base, when, access, this)));
            this.streamCodec =
                    StreamCodec.composite(
                            ByteBufCodecs.STRING_UTF8,
                            r -> r.when.name(),
                            RecipeSerializer.SHAPED_RECIPE.streamCodec(),
                            r -> r,
                            (when, base) ->
                                    new CodexShapedRecipe(
                                            base, CodexRecipe.valueOf(when), access, this));
        }

        /** The condition of this name, or what is wrong with it. */
        private static DataResult<CodexRecipe> read(String name) {
            for (CodexRecipe when : CodexRecipe.values()) {
                if (when.name().toLowerCase(Locale.ROOT).equals(name)) {
                    return DataResult.success(when);
                }
            }
            return DataResult.error(() -> "Unknown value of when: " + name);
        }

        /** How it is written in a datapack. */
        @Override
        public MapCodec<CodexShapedRecipe> codec() {
            return codec;
        }

        /** How it goes to clients. */
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CodexShapedRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
