package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.core.constants.ModConstants;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The trophies of the bosses that leave nothing of their own. Neither has a recipe. */
final class BestiaryItems {
    /** Where the trophy items are registered. */
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ModConstants.MOD_ID);

    /** What the warden alone drops. */
    static final DeferredItem<Item> WARDENS_HEART = trophy("wardens_heart");

    /** What the elder guardian alone drops. */
    static final DeferredItem<Item> ELDER_GUARDIAN_EYE = trophy("elder_guardian_eye");

    /** Registers a trophy: rare, and safe from fire. */
    private static DeferredItem<Item> trophy(String name) {
        return ITEMS.registerSimpleItem(
                name, new Item.Properties().rarity(Rarity.EPIC).fireResistant());
    }

    /** Holds functions only: never made. */
    private BestiaryItems() {}
}
