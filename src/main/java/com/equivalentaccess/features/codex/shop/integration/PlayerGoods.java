package com.equivalentaccess.features.codex.shop.integration;

import com.equivalentaccess.features.codex.shop.data.ItemStacks;
import com.equivalentaccess.features.codex.shop.domain.Goods;
import com.equivalentaccess.features.codex.shop.domain.ShopEntry;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Hands shop stacks to one player, for one request: each stack is built once. */
final class PlayerGoods implements Goods {
    /** Who receives. */
    private final ServerPlayer player;

    /** Parses the stacks entries name. */
    private final ItemStacks stacks;

    /** The stack of each entry, built once per request. */
    private final Map<String, Optional<ItemStack>> built = new HashMap<>();

    /** Goods for this player, built by {@code stacks}. */
    PlayerGoods(ServerPlayer player, ItemStacks stacks) {
        this.player = player;
        this.stacks = stacks;
    }

    /** True when the item codec accepts the stack. */
    @Override
    public boolean exists(ShopEntry entry) {
        return stack(entry).isPresent();
    }

    /** Hands over the stack that was checked; drops it at the player when the inventory is full. */
    @Override
    public void give(ShopEntry entry) {
        stack(entry)
                .ifPresent(stack -> {
                    ItemStack given = stack.copy();
                    if (!player.getInventory().add(given)) player.drop(given, false);
                });
    }

    /** The entry's stack, if the game knows it; do not change it. */
    Optional<ItemStack> stack(ShopEntry entry) {
        return built.computeIfAbsent(
                entry.stackJson(), json -> stacks.resolve(player.registryAccess(), json));
    }
}
