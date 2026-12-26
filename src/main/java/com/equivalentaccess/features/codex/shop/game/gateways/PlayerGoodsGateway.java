package com.equivalentaccess.features.codex.shop.game.gateways;

import com.equivalentaccess.features.codex.shop.data.parsers.ItemStackParser;
import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntryEntity;
import com.equivalentaccess.features.codex.shop.domain.gateways.GoodsGateway;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Hands shop stacks to one player, for one request: each stack is built once. */
public final class PlayerGoodsGateway implements GoodsGateway {
    /** Who receives. */
    private final ServerPlayer player;

    /** Parses the stacks entries name. */
    private final ItemStackParser stacks;

    /** The stack of each entry, built once per request. */
    private final Map<String, Optional<ItemStack>> built = new HashMap<>();

    /** Goods for this player, built by {@code stacks}. */
    public PlayerGoodsGateway(ServerPlayer player, ItemStackParser stacks) {
        this.player = player;
        this.stacks = stacks;
    }

    /** True when the item codec accepts the stack. */
    @Override
    public boolean exists(ShopEntryEntity entry) {
        return stack(entry).isPresent();
    }

    /** Hands over the stack that was checked; drops it at the player when the inventory is full. */
    @Override
    public void give(ShopEntryEntity entry) {
        stack(entry)
                .ifPresent(stack -> {
                    ItemStack given = stack.copy();
                    if (!player.getInventory().add(given)) player.drop(given, false);
                });
    }

    /** The entry's stack, if the game knows it; do not change it. */
    public Optional<ItemStack> stack(ShopEntryEntity entry) {
        return built.computeIfAbsent(
                entry.stackJson(), json -> stacks.resolve(player.registryAccess(), json));
    }
}
