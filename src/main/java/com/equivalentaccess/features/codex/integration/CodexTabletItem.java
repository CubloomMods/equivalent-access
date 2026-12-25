package com.equivalentaccess.features.codex.integration;

import java.util.function.Consumer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The carried way into the Codex. */
final class CodexTabletItem extends Item {
    private final Consumer<Player> use;

    /** {@code use} is what the server does when a player right-clicks with the tablet. */
    CodexTabletItem(Properties properties, Consumer<Player> use) {
        super(properties);
        this.use = use;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) use.accept(player);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
