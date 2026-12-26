package com.equivalentaccess.features.bestiary.game.registries;

import com.equivalentaccess.core.constants.Constants;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The trophies of the bosses that leave nothing of their own. Neither has a recipe. */
public final class BestiaryItemsRegistry {
    /** Where the trophy items are registered. */
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(Constants.Mod.MOD_ID);

    /** What the warden alone drops. */
    public static final DeferredItem<Item> WARDENS_HEART = trophy("wardens_heart");

    /** What the elder guardian alone drops. */
    public static final DeferredItem<Item> ELDER_GUARDIAN_EYE = trophy("elder_guardian_eye");

    /** Registers a trophy: rare, and safe from fire. */
    private static DeferredItem<Item> trophy(String name) {
        return ITEMS.registerSimpleItem(
                name, new Item.Properties().rarity(Rarity.EPIC).fireResistant());
    }

    /** Holds functions only: never made. */
    private BestiaryItemsRegistry() {}
}
