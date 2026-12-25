package com.equivalentaccess.features.codex.integration;

import com.equivalentaccess.features.trade.domain.TradeStack;
import com.equivalentaccess.features.value.domain.SoldAs;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.ItemContainerContents;

/** Reads from a game stack what its price depends on. */
public final class ItemTradeStacks {
    private ItemTradeStacks() {}

    /**
     * The stack as the trading rules see it, with everything it holds. {@code registries} are
     * needed to read the data of other mods.
     */
    public static TradeStack of(ItemStack stack, HolderLookup.Provider registries) {
        boolean wears = stack.isDamageableItem();
        List<TradeStack> contents = new ArrayList<>();
        stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                .nonEmptyItems()
                .forEach(inside -> contents.add(of(inside, registries)));
        stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)
                .items()
                .forEach(inside -> contents.add(of(inside, registries)));
        stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY)
                .getItems()
                .forEach(inside -> contents.add(of(inside, registries)));
        return new TradeStack(
                SoldAs.itemId(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()),
                stack.getCount(),
                wears ? stack.getMaxDamage() - stack.getDamageValue() : 0,
                wears ? stack.getMaxDamage() : 0,
                altered(stack),
                contents,
                stack.has(DataComponents.INTANGIBLE_PROJECTILE),
                stack.has(CodexSlice.LOCKED.get()),
                ItemHoldings.of(
                        stack, registries, contents.stream().mapToInt(TradeStack::count).sum()));
    }

    /** True when the stack differs from a new one in more than wear, contents and the lock. */
    private static boolean altered(ItemStack stack) {
        return stack.getComponentsPatch().entrySet().stream()
                .map(Map.Entry::getKey)
                .anyMatch(type ->
                        type != DataComponents.DAMAGE
                                && type != DataComponents.CONTAINER
                                && type != DataComponents.BUNDLE_CONTENTS
                                && type != DataComponents.CHARGED_PROJECTILES
                                && type != CodexSlice.LOCKED.get());
    }
}
