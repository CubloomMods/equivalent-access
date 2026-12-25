package com.equivalentaccess.features.shop.integration;

import com.equivalentaccess.features.shop.data.ItemStacks;
import com.equivalentaccess.features.shop.domain.Goods;
import com.equivalentaccess.features.shop.domain.ShopEntry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Hands shop stacks to one player. */
final class PlayerGoods implements Goods {
    private final ServerPlayer player;

    /** Goods for this player. */
    PlayerGoods(ServerPlayer player) {
        this.player = player;
    }

    /** True when the item codec accepts the stack. */
    @Override
    public boolean exists(ShopEntry entry) {
        return ItemStacks.resolve(player.registryAccess(), entry.stackJson()).isPresent();
    }

    /** Drops the stack at the player when the inventory is full. */
    @Override
    public void give(ShopEntry entry) {
        ItemStacks.resolve(player.registryAccess(), entry.stackJson())
                .ifPresent(stack -> {
                    ItemStack given = stack.copy();
                    if (!player.getInventory().add(given)) player.drop(given, false);
                });
    }
}
