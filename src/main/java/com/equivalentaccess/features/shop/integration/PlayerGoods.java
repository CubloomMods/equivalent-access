package com.equivalentaccess.features.shop.integration;

import com.equivalentaccess.features.shop.domain.Goods;
import com.equivalentaccess.features.shop.domain.ShopEntry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Hands shop stacks to one player. */
final class PlayerGoods implements Goods {
    private final ServerPlayer player;

    PlayerGoods(ServerPlayer player) {
        this.player = player;
    }

    @Override
    public boolean exists(ShopEntry entry) {
        return ItemStacks.resolve(player.registryAccess(), entry.stackJson()).isPresent();
    }

    @Override
    public void give(ShopEntry entry) {
        ItemStacks.resolve(player.registryAccess(), entry.stackJson())
                .ifPresent(stack -> {
                    ItemStack given = stack.copy();
                    if (!player.getInventory().add(given)) player.drop(given, false);
                });
    }
}
