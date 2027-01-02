package com.equivalentaccess.features.codex.game.handlers;

import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * Keeps the lock on a block that was placed and broken again. A placed block remembers the lock of
 * its item, but the game's loot tables do not copy it back onto the drop, so a locked shulker box
 * would come back unlocked.
 */
public final class LockKeepingHandler {
    /** The mark of a locked item. */
    private final Supplier<DataComponentType<Unit>> locked;

    /** Keeps the mark {@code locked}. */
    public LockKeepingHandler(Supplier<DataComponentType<Unit>> locked) {
        this.locked = locked;
    }

    /** Marks the drop of a locked block. */
    public void onDrops(BlockDropsEvent event) {
        BlockEntity placed = event.getBlockEntity();
        if (placed == null || !placed.components().has(locked.get())) return;
        Item own = event.getState().getBlock().asItem();
        event.getDrops().stream()
                .map(ItemEntity::getItem)
                .filter(drop -> drop.is(own))
                .forEach(drop -> drop.set(locked.get(), Unit.INSTANCE));
    }
}
