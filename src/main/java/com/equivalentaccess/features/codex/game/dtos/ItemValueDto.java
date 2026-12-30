package com.equivalentaccess.features.codex.game.dtos;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
import com.equivalentaccess.features.economy.domain.entities.RulePoolEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** What a client needs to know about one item to show its price. */
public record ItemValueDto(
        String itemId,
        Optional<AmountEntity> value,
        Optional<String> teaches,
        List<Integer> rules) {
    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemValueDto> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    ItemValueDto::itemId,
                    ByteBufCodecs.optional(
                            ByteBufCodecs.STRING_UTF8.map(
                                    AmountEntity::parse, AmountEntity::toString)),
                    ItemValueDto::value,
                    ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8),
                    ItemValueDto::teaches,
                    ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()),
                    ItemValueDto::rules,
                    ItemValueDto::new);

    /** The line for an item, its rules named by their place in the pool. */
    public static ItemValueDto of(String itemId, ItemValueEntity item, RulePoolEntity pool) {
        return new ItemValueDto(itemId, item.value(), item.teaches(), pool.positionsOf(item));
    }

    /** The item as the client keeps it; where the value comes from stays on the server. */
    public ItemValueEntity toEntity(List<ValueRuleEntity> pool) {
        return new ItemValueEntity(
                value, teaches, Optional.empty(), rules.stream().map(pool::get).toList());
    }
}
