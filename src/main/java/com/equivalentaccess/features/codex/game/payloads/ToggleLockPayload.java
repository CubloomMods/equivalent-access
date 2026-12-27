package com.equivalentaccess.features.codex.game.payloads;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: lock or unlock what is in an inventory slot.
 *
 * @param containerId the open menu
 * @param slot the menu's inventory slot
 */
public record ToggleLockPayload(int containerId, int slot) implements CustomPacketPayload {
    /** The message's registry name. */
    public static final Type<ToggleLockPayload> TYPE = new Type<>(ModIdFormatter.id("toggle_lock"));

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleLockPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    ToggleLockPayload::containerId,
                    ByteBufCodecs.VAR_INT,
                    ToggleLockPayload::slot,
                    ToggleLockPayload::new);

    /** Which message this is. */
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
