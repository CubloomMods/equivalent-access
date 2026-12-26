package com.equivalentaccess.features.economy.knowledge.game.gateways;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.account.game.services.AccountsService;
import com.equivalentaccess.features.economy.knowledge.domain.gateways.LearnerGateway;
import com.equivalentaccess.features.economy.value.domain.services.PriceListService;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** Teaches one player, turning ids and tags into the game's items. */
public final class PlayerLearnerGateway implements LearnerGateway {
    /** The players' accounts. */
    private final AccountsService accounts;

    /** Which items have a value. */
    private final PriceListService prices;

    /** Who learns. */
    private final ServerPlayer player;

    /** Teaches this player the items that have a value. */
    public PlayerLearnerGateway(
            AccountsService accounts, PriceListService prices, ServerPlayer player) {
        this.accounts = accounts;
        this.prices = prices;
        this.player = player;
    }

    /** Expands tags, skips unknown ids with a warning and counts new items. */
    @Override
    public int learn(String setId, List<String> entries) {
        Set<Item> items = new LinkedHashSet<>();
        for (String entry : entries) add(items, setId, entry);
        List<String> tradable =
                items.stream()
                        .map(item -> BuiltInRegistries.ITEM.getKey(item).toString())
                        .filter(prices::hasValue)
                        .toList();
        return accounts.of(player).learn(tradable);
    }

    /** Adds the item or every item of the tag an entry names. */
    private static void add(Set<Item> out, String setId, String entry) {
        if (entry.startsWith("#")) {
            Optional.ofNullable(ResourceLocation.tryParse(entry.substring(1)))
                    .flatMap(tag ->
                            BuiltInRegistries.ITEM.getTag(TagKey.create(Registries.ITEM, tag)))
                    .ifPresent(holders -> holders.forEach(h -> out.add(h.value())));
            return;
        }
        Optional.ofNullable(ResourceLocation.tryParse(entry))
                .flatMap(BuiltInRegistries.ITEM::getOptional)
                .ifPresentOrElse(
                        out::add,
                        () ->
                                Constants.Mod.LOG.warn(
                                        "Knowledge set '{}': unknown item '{}'", setId, entry));
    }
}
