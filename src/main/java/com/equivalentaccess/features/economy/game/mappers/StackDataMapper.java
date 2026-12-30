package com.equivalentaccess.features.economy.game.mappers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.data.parsers.ComponentDataParser;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.DataReadEntity;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Reads from a game stack the data its value rules ask for. */
public final class StackDataMapper {
    /** Data that names the item or holds others, so that no rule prices by it. */
    private static final Set<DataComponentType<?>> UNPRICEABLE =
            Set.of(
                    DataComponents.CUSTOM_NAME,
                    DataComponents.ITEM_NAME,
                    DataComponents.LORE,
                    DataComponents.CONTAINER,
                    DataComponents.BUNDLE_CONTENTS,
                    DataComponents.CHARGED_PROJECTILES);

    /** Holds functions only: never made. */
    private StackDataMapper() {}

    /** What the stack reads for each key; a key it has nothing for is left out. */
    public static Map<DataKeyEntity, DataReadEntity> of(
            ItemStack stack, HolderLookup.Provider registries, List<DataKeyEntity> keys) {
        Map<DataKeyEntity, DataReadEntity> read = new HashMap<>();
        for (DataKeyEntity key : keys) {
            type(key.component())
                    .flatMap(type -> data(stack, registries, type, key))
                    .ifPresent(found -> read.put(key, found));
        }
        return read;
    }

    /** The data of the stack a new rule could read, among what differs from a new item. */
    public static Map<DataKeyEntity, DataReadEntity> found(
            ItemStack stack, HolderLookup.Provider registries) {
        Map<DataKeyEntity, DataReadEntity> found = new LinkedHashMap<>();
        stack.getComponentsPatch().entrySet().stream()
                .filter(change -> change.getValue().isPresent())
                .map(Map.Entry::getKey)
                .filter(type -> !UNPRICEABLE.contains(type))
                .forEach(type -> {
                    String id = String.valueOf(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type));
                    written(stack, registries, type)
                            .flatMap(json -> ComponentDataParser.find(id, json))
                            .ifPresent(data -> found.put(data.getKey(), data.getValue()));
                });
        return found;
    }

    /** The component of this id, if the game has it. */
    public static Optional<DataComponentType<?>> type(String component) {
        return Optional.ofNullable(ResourceLocation.tryParse(component))
                .flatMap(BuiltInRegistries.DATA_COMPONENT_TYPE::getOptional);
    }

    /** What the key reads in the component; empty when it has none or it cannot be written. */
    private static Optional<DataReadEntity> data(
            ItemStack stack,
            HolderLookup.Provider registries,
            DataComponentType<?> type,
            DataKeyEntity key) {
        return written(stack, registries, type)
                .flatMap(written -> ComponentDataParser.read(written, key));
    }

    /** The component of the stack as JSON; empty when it has none or it cannot be written. */
    private static <T> Optional<JsonElement> written(
            ItemStack stack, HolderLookup.Provider registries, DataComponentType<T> type) {
        T value = stack.get(type);
        Codec<T> codec = type.codec();
        if (value == null || codec == null) return Optional.empty();
        // another mod's codec runs here and must not stop the server
        try {
            return codec.encodeStart(registries.createSerializationContext(JsonOps.INSTANCE), value)
                    .result();
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.warn("Could not read {} of {}", type, stack.getItem(), ex);
            return Optional.empty();
        }
    }
}
