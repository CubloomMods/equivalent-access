package com.equivalentaccess.features.codex.integration;

import com.equivalentaccess.features.codex.trade.domain.TradeStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.ItemContainerContents;

/** Reads from a game stack what its price depends on. */
public final class ItemTradeStacks {
    /** Holds functions only: never made. */
    private ItemTradeStacks() {}

    /**
     * The stack as the trading rules see it, with everything it holds. {@code registries} are
     * needed to read the data of other mods. {@code asNew} gives the changes an untouched item of a
     * kind has, which therefore do not count as altering it.
     */
    public static TradeStack of(
            ItemStack stack,
            HolderLookup.Provider registries,
            Function<Item, DataComponentPatch> asNew) {
        boolean wears = stack.isDamageableItem();
        List<TradeStack> contents = new ArrayList<>();
        stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                .nonEmptyItems()
                .forEach(inside -> contents.add(of(inside, registries, asNew)));
        stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)
                .items()
                .forEach(inside -> contents.add(of(inside, registries, asNew)));
        stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY)
                .getItems()
                .forEach(inside -> contents.add(of(inside, registries, asNew)));
        return new TradeStack(
                BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),
                stack.getCount(),
                wears ? stack.getMaxDamage() - stack.getDamageValue() : 0,
                wears ? stack.getMaxDamage() : 0,
                altered(stack, asNew.apply(stack.getItem())),
                contents,
                stack.has(DataComponents.INTANGIBLE_PROJECTILE),
                stack.has(CodexSlice.LOCKED.get()),
                ItemHoldings.of(
                        stack, registries, contents.stream().mapToInt(TradeStack::count).sum()));
    }

    /** True when the stack differs from a new one in more than wear, contents and the lock. */
    private static boolean altered(ItemStack stack, DataComponentPatch untouched) {
        return stack.getComponentsPatch().entrySet().stream()
                .filter(change ->
                        !Objects.equals(untouched.get(change.getKey()), change.getValue()))
                .map(Map.Entry::getKey)
                .anyMatch(type ->
                        type != DataComponents.DAMAGE
                                && type != DataComponents.CONTAINER
                                && type != DataComponents.BUNDLE_CONTENTS
                                && type != DataComponents.CHARGED_PROJECTILES
                                && type != CodexSlice.LOCKED.get());
    }
}
