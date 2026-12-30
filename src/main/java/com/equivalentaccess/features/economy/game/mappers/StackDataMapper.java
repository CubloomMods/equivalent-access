package com.equivalentaccess.features.economy.game.mappers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.data.parsers.ComponentTextParser;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Reads from a game stack the data its value rules ask for. */
public final class StackDataMapper {
    /** Holds functions only: never made. */
    private StackDataMapper() {}

    /** What the stack reads for each key; a key it has nothing for is left out. */
    public static Map<DataKeyEntity, String> of(
            ItemStack stack, HolderLookup.Provider registries, List<DataKeyEntity> keys) {
        Map<DataKeyEntity, String> read = new HashMap<>();
        for (DataKeyEntity key : keys) {
            type(key.component())
                    .flatMap(type -> text(stack, registries, type, key.field()))
                    .ifPresent(text -> read.put(key, text));
        }
        return read;
    }

    /** The component of this id, if the game has it. */
    public static Optional<DataComponentType<?>> type(String component) {
        return Optional.ofNullable(ResourceLocation.tryParse(component))
                .flatMap(BuiltInRegistries.DATA_COMPONENT_TYPE::getOptional);
    }

    /** The stack's component as text; empty when it has none or it cannot be written. */
    private static <T> Optional<String> text(
            ItemStack stack,
            HolderLookup.Provider registries,
            DataComponentType<T> type,
            Optional<String> field) {
        T value = stack.get(type);
        Codec<T> codec = type.codec();
        if (value == null || codec == null) return Optional.empty();
        // another mod's codec runs here and must not stop the server
        try {
            return codec.encodeStart(registries.createSerializationContext(JsonOps.INSTANCE), value)
                    .result()
                    .flatMap(written -> ComponentTextParser.text(written, field));
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.warn("Could not read {} of {}", type, stack.getItem(), ex);
            return Optional.empty();
        }
    }
}
