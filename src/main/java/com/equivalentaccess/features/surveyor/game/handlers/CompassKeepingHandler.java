package com.equivalentaccess.features.surveyor.game.handlers;

import com.equivalentaccess.features.surveyor.game.items.CompassItem;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Keeps compasses in inventories. One that would lie in the world or stay in a container is gone:
 * its owner takes another out of the Codex.
 */
public final class CompassKeepingHandler {
    /** A dropped compass never appears, whether thrown, lost on death or spilled. */
    public void onJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ItemEntity item && isCompass(item.getItem())) {
            event.setCanceled(true);
        }
    }

    /** A compass left in a container goes back when it is closed. */
    public void onClose(PlayerContainerEvent.Close event) {
        for (Slot slot : event.getContainer().slots) {
            if (!(slot.container instanceof Inventory) && isCompass(slot.getItem())) {
                slot.set(ItemStack.EMPTY);
            }
        }
    }

    /** Item frames and armor stands do not take one. */
    public void onEntityUse(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof ItemFrame && isCompass(event.getItemStack())) {
            event.setCanceled(true);
        }
    }

    /** Armor stands are asked at an exact spot. */
    public void onEntityUseAt(PlayerInteractEvent.EntityInteractSpecific event) {
        if (event.getTarget() instanceof ArmorStand && isCompass(event.getItemStack())) {
            event.setCanceled(true);
        }
    }

    /** A decorated pot does not swallow one. */
    public void onBlockUse(PlayerInteractEvent.RightClickBlock event) {
        if (isCompass(event.getItemStack())
                && event.getLevel().getBlockState(event.getPos()).getBlock()
                        instanceof DecoratedPotBlock) {
            event.setUseBlock(TriState.FALSE);
        }
    }

    /** Whether the stack is one of the mod's compasses. */
    private static boolean isCompass(ItemStack stack) {
        return stack.getItem() instanceof CompassItem;
    }
}
