package com.equivalentaccess.features.bestiary.game.services;

import com.equivalentaccess.features.bestiary.game.registries.SummonItemsRegistry;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Summoning Sigils, for whoever sells or counts them. */
public final class SigilService {
    /** Holds functions only: never made. */
    private SigilService() {}

    /** That many sigils of a creature. */
    public static ItemStack of(ResourceLocation target, int count) {
        ItemStack stack =
                new ItemStack(BuiltInRegistries.ITEM.get(ModIdFormatter.id("summon_sigil")), count);
        stack.set(SummonItemsRegistry.TARGET.get(), target);
        return stack;
    }
}
