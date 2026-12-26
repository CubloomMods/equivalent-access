package com.equivalentaccess.features.bestiary.sigil.integration;

import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Summoning Sigils, for whoever sells or counts them. */
public final class Sigils {
    /** Holds functions only: never made. */
    private Sigils() {}

    /** That many sigils of a creature. */
    public static ItemStack of(ResourceLocation target, int count) {
        ItemStack stack =
                new ItemStack(BuiltInRegistries.ITEM.get(ModIdFormatter.id("summon_sigil")), count);
        stack.set(SummonSlice.TARGET.get(), target);
        return stack;
    }
}
