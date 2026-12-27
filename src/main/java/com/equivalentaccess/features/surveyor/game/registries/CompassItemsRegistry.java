package com.equivalentaccess.features.surveyor.game.registries;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.game.codecs.FoundSpotCodec;
import com.mojang.serialization.Codec;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** What a compass stack carries. */
public final class CompassItemsRegistry {
    /** Where the data types are registered. */
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(
                    Registries.DATA_COMPONENT_TYPE, Constants.Mod.MOD_ID);

    /** The place the compass is for. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> PLACE =
            COMPONENTS.registerComponentType(
                    "compass_place",
                    b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** Who the compass was handed to; anyone else holding it loses it. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> OWNER =
            COMPONENTS.registerComponentType(
                    "compass_owner",
                    b -> b.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));

    /** The set of art the compass is drawn with. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> LOOK =
            COMPONENTS.registerComponentType(
                    "compass_look",
                    b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** What the needle points at. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FoundSpotEntity>>
            SPOT =
                    COMPONENTS.registerComponentType(
                            "compass_spot",
                            b ->
                                    b.persistent(FoundSpotCodec.SPOT)
                                            .networkSynchronized(
                                                    ByteBufCodecs.fromCodec(FoundSpotCodec.SPOT)));

    /** The game time at which the running search ends. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> SEARCHING =
            COMPONENTS.registerComponentType(
                    "compass_searching",
                    b -> b.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    /** The dimension the compass was last used in where its place cannot be. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> ASTRAY =
            COMPONENTS.registerComponentType(
                    "compass_astray",
                    b -> b.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** Holds registrations only: never made. */
    private CompassItemsRegistry() {}
}
