package com.equivalentaccess.features.codex.game.dtos;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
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
        List<ValueRuleDto> rules) {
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
                    ValueRuleDto.CODEC.apply(ByteBufCodecs.list()),
                    ItemValueDto::rules,
                    ItemValueDto::new);

    /** The line for an item. */
    public static ItemValueDto of(String itemId, ItemValueEntity item) {
        return new ItemValueDto(
                itemId,
                item.value(),
                item.teaches(),
                item.rules().stream().map(ValueRuleDto::of).toList());
    }

    /** The item as the client keeps it; where the value comes from stays on the server. */
    public ItemValueEntity toEntity() {
        return new ItemValueEntity(
                value,
                teaches,
                Optional.empty(),
                rules.stream().map(ValueRuleDto::toEntity).toList());
    }
}
