package com.equivalentaccess.features.codex.game.items;

import java.util.function.BiConsumer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The carried way into the Codex. */
public final class CodexTabletItem extends Item {
    /** What using the tablet does. */
    private final BiConsumer<Player, InteractionHand> use;

    /** {@code use} is what the server does when a player right-clicks with the tablet. */
    public CodexTabletItem(Properties properties, BiConsumer<Player, InteractionHand> use) {
        super(properties);
        this.use = use;
    }

    /** Opens the Codex on the server. */
    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) use.accept(player, hand);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
