package com.equivalentaccess.features.codex.game.mappers;

import com.equivalentaccess.features.codex.CodexSlice;
import com.equivalentaccess.features.codex.domain.entities.TradeStackEntity;
import com.equivalentaccess.features.codex.game.services.ItemHoldingsService;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.game.mappers.StackDataMapper;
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
public final class ItemTradeStackMapper {
    /** Holds functions only: never made. */
    private ItemTradeStackMapper() {}

    /**
     * The stack as the trading rules see it, with everything it holds. {@code registries} are
     * needed to read the data of other mods, {@code asked} gives the data an item is priced by and
     * {@code asNew} gives the changes an untouched item of a kind has, which therefore do not count
     * as altering it.
     */
    public static TradeStackEntity of(
            ItemStack stack,
            HolderLookup.Provider registries,
            Function<Item, DataComponentPatch> asNew,
            Function<String, List<DataKeyEntity>> asked) {
        boolean wears = stack.isDamageableItem();
        List<TradeStackEntity> contents = new ArrayList<>();
        stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                .nonEmptyItems()
                .forEach(inside -> contents.add(of(inside, registries, asNew, asked)));
        stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)
                .items()
                .forEach(inside -> contents.add(of(inside, registries, asNew, asked)));
        stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY)
                .getItems()
                .forEach(inside -> contents.add(of(inside, registries, asNew, asked)));
        String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return new TradeStackEntity(
                        itemId,
                        stack.getCount(),
                        wears ? stack.getMaxDamage() - stack.getDamageValue() : 0,
                        wears ? stack.getMaxDamage() : 0,
                        altered(stack, asNew.apply(stack.getItem())),
                        contents,
                        stack.has(DataComponents.INTANGIBLE_PROJECTILE),
                        stack.has(CodexSlice.LOCKED.get()),
                        ItemHoldingsService.of(
                                stack,
                                registries,
                                contents.stream().mapToInt(TradeStackEntity::count).sum()))
                .withData(StackDataMapper.of(stack, registries, asked.apply(itemId)));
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
