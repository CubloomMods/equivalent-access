package com.equivalentaccess.features.bestiary.sigil.game.services;

import com.equivalentaccess.features.bestiary.sigil.game.handlers.SummonMarkHandler;
import com.equivalentaccess.features.bestiary.sigil.game.mixins.MobDropChanceAccessor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.item.ItemStack;

/**
 * What a creature holds as it dies, as opposed to what its death makes. Stacks are told apart by
 * identity, never by item. Kept only while the creature drops, on the server thread.
 */
public final class CarriedItemsService {
    /** The creatures dropping right now, each with what it carried. */
    private static final Map<LivingEntity, CarriedItemsService> DYING = new HashMap<>();

    /** The very stacks carried, not yet matched to a drop. */
    private final Set<ItemStack> stacks = Collections.newSetFromMap(new IdentityHashMap<>());

    /** Those of them the creature was given or picked up, rather than appeared with. */
    private final Set<ItemStack> given = Collections.newSetFromMap(new IdentityHashMap<>());

    /** Starts with nothing carried. */
    private CarriedItemsService() {}

    /**
     * Notes what a creature holds for as long as {@code drop} runs, if a sigil summoned it or a
     * player gets the credit for it.
     */
    public static void whileDying(LivingEntity entity, Runnable drop) {
        if (!SummonMarkHandler.isOn(entity) && !(entity.getKillCredit() instanceof ServerPlayer)) {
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
        CarriedItemsService carried = DYING.get(entity);
        if (carried == null) {
            empty.run();
            return;
        }
        List<ItemEntity> before = copy(entity.captureDrops());
        empty.run();
        List<ItemEntity> added = copy(entity.captureDrops());
        added.removeAll(before);
        added.forEach(drop -> carried.hold(drop.getItem(), true));
    }

    /** What was noted; for drops another mod fires by itself, what the creature still holds. */
    public static CarriedItemsService noted(LivingEntity entity) {
        CarriedItemsService carried = DYING.get(entity);
        return carried != null ? carried : of(entity);
    }

    /** Whether this dropped stack was carried; each is matched once. */
    public boolean take(ItemStack stack) {
        return stacks.remove(stack);
    }

    /**
     * Whether this dropped stack came from someone: given, picked up, or emptied out of a saddle,
     * chest, mouth or inventory. Gear the creature appeared with is its own.
     */
    public boolean given(ItemStack stack) {
        return given.contains(stack);
    }

    /** Remembers a carried stack, and whether someone gave it. */
    private void hold(ItemStack stack, boolean fromSomeone) {
        if (stack.isEmpty()) return;
        stacks.add(stack);
        if (fromSomeone) given.add(stack);
    }

    /**
     * Whether what a slot holds was put there by someone. The game marks such gear to always drop
     * and the creature to stay; a drowned's shell always drops too, but marks nothing.
     */
    private static boolean fromSomeone(LivingEntity entity, EquipmentSlot slot) {
        return entity instanceof Mob mob
                && mob.isPersistenceRequired()
                && ((MobDropChanceAccessor) mob).equivalentAccess$dropChance(slot) > 1;
    }

    /** Notes worn gear and the inventories that drop along with it, before the equipment. */
    private static CarriedItemsService of(LivingEntity entity) {
        CarriedItemsService carried = new CarriedItemsService();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            carried.hold(entity.getItemBySlot(slot), fromSomeone(entity, slot));
        }
        if (entity instanceof InventoryCarrier carrier) {
            var inventory = carrier.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                carried.hold(inventory.getItem(i), true);
            }
        }
        return carried;
    }

    /** Copies the captured drops, which the game keeps adding to; none when it captures nothing. */
    private static List<ItemEntity> copy(Collection<ItemEntity> drops) {
        return drops == null ? new ArrayList<>() : new ArrayList<>(drops);
    }
}
