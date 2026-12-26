package com.equivalentaccess.features.summon.integration;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.item.ItemStack;

/**
 * What a summoned creature holds as it dies, as opposed to what its death makes. Stacks are told
 * apart by identity, never by item. Kept only while the creature drops, on the server thread.
 */
public final class CarriedItems {
    /** The creatures dropping right now, each with what it carried. */
    private static final Map<LivingEntity, CarriedItems> DYING = new HashMap<>();

    /** The very stacks carried, not yet matched to a drop. */
    private final Set<ItemStack> stacks = Collections.newSetFromMap(new IdentityHashMap<>());

    /** Starts with nothing carried. */
    private CarriedItems() {}

    /** Notes what a summoned creature holds, for as long as {@code drop} runs. */
    public static void whileDying(LivingEntity entity, Runnable drop) {
        if (!SummonMark.isOn(entity)) {
            drop.run();
            return;
        }
        DYING.put(entity, of(entity));
        try {
            drop.run();
        } finally {
            DYING.remove(entity);
        }
    }

    /** Notes what drops while the game empties saddles, chests, mouths and inventories. */
    public static void whileEmptying(LivingEntity entity, Runnable empty) {
        CarriedItems carried = DYING.get(entity);
        if (carried == null) {
            empty.run();
            return;
        }
        List<ItemEntity> before = copy(entity.captureDrops());
        empty.run();
        List<ItemEntity> added = copy(entity.captureDrops());
        added.removeAll(before);
        added.forEach(drop -> carried.stacks.add(drop.getItem()));
    }

    /** What was noted; for drops another mod fires by itself, what the creature still holds. */
    static CarriedItems noted(LivingEntity entity) {
        CarriedItems carried = DYING.get(entity);
        return carried != null ? carried : of(entity);
    }

    /** Whether this dropped stack was carried; each is matched once. */
    boolean take(ItemStack stack) {
        return stacks.remove(stack);
    }

    /** Notes worn gear and the inventories that drop along with it, before the equipment. */
    private static CarriedItems of(LivingEntity entity) {
        CarriedItems carried = new CarriedItems();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack worn = entity.getItemBySlot(slot);
            if (!worn.isEmpty()) carried.stacks.add(worn);
        }
        if (entity instanceof InventoryCarrier carrier) {
            var inventory = carrier.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack held = inventory.getItem(i);
                if (!held.isEmpty()) carried.stacks.add(held);
            }
        }
        return carried;
    }

    /** Copies the captured drops, which the game keeps adding to; none when it captures nothing. */
    private static List<ItemEntity> copy(Collection<ItemEntity> drops) {
        return drops == null ? new ArrayList<>() : new ArrayList<>(drops);
    }
}
