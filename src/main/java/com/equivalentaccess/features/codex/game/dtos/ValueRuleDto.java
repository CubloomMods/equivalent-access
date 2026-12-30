package com.equivalentaccess.features.codex.game.dtos;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.ListPriceEntity;
import com.equivalentaccess.features.economy.domain.entities.ListRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ScaleRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.TableRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * One value rule as it travels. {@code listed} holds one amount for a table or a multiplier, and
 * for a list the base followed by the price of each level.
 */
public record ValueRuleDto(
        int kind,
        String component,
        Optional<String> field,
        String name,
        String level,
        Map<String, List<AmountEntity>> listed,
        Optional<String> perLevel) {
    /** A table of prices. */
    private static final int TABLE = 0;

    /** A multiplier. */
    private static final int SCALE = 1;

    /** A price for each name of a list. */
    private static final int LIST = 2;

    /** One amount as text. */
    private static final StreamCodec<io.netty.buffer.ByteBuf, AmountEntity> AMOUNT =
            ByteBufCodecs.STRING_UTF8.map(AmountEntity::parse, AmountEntity::toString);

    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ValueRuleDto> CODEC =
            StreamCodec.of(
                    (buffer, rule) -> {
                        buffer.writeVarInt(rule.kind);
                        buffer.writeUtf(rule.component);
                        buffer.writeOptional(rule.field, (b, text) -> b.writeUtf(text));
                        buffer.writeUtf(rule.name);
                        buffer.writeUtf(rule.level);
                        buffer.writeMap(
                                rule.listed,
                                (b, text) -> b.writeUtf(text),
                                (b, amounts) -> b.writeCollection(amounts, AMOUNT));
                        buffer.writeOptional(rule.perLevel, (b, text) -> b.writeUtf(text));
                    },
                    buffer ->
                            new ValueRuleDto(
                                    buffer.readVarInt(),
                                    buffer.readUtf(),
                                    buffer.readOptional(b -> b.readUtf()),
                                    buffer.readUtf(),
                                    buffer.readUtf(),
                                    buffer.readMap(
                                            HashMap::new,
                                            b -> b.readUtf(),
                                            b -> b.readList(AMOUNT)),
                                    buffer.readOptional(b -> b.readUtf())));

    /** The rule as it travels. */
    public static ValueRuleDto of(ValueRuleEntity rule) {
        Map<String, List<AmountEntity>> listed = new LinkedHashMap<>();
        Optional<String> perLevel = Optional.empty();
        int kind =
                switch (rule) {
                    case TableRuleEntity table -> {
                        table.prices().forEach((n, price) -> listed.put(n, List.of(price)));
                        yield TABLE;
                    }
                    case ScaleRuleEntity scale -> {
                        scale.factors().forEach((n, factor) -> listed.put(n, List.of(factor)));
                        yield SCALE;
                    }
                    case ListRuleEntity list -> {
                        list.prices()
                                .forEach((n, price) -> {
                                    List<AmountEntity> amounts = new ArrayList<>();
                                    amounts.add(price.base());
                                    amounts.addAll(price.levels());
                                    listed.put(n, amounts);
                                });
                        yield LIST;
                    }
                };
        if (rule instanceof ListRuleEntity list) {
            perLevel = list.perLevel().map(AmountEntity::toString);
        }
        DataKeyEntity key = rule.key();
        return new ValueRuleDto(
                kind, key.component(), key.field(), key.name(), key.level(), listed, perLevel);
    }

    /** The rule it stands for. */
    public ValueRuleEntity toEntity() {
        DataKeyEntity key = new DataKeyEntity(component, field, name, level);
        if (kind == LIST) {
            Map<String, ListPriceEntity> prices = new HashMap<>();
            listed.forEach((n, amounts) ->
                    prices.put(
                            n,
                            new ListPriceEntity(
                                    amounts.get(0), amounts.subList(1, amounts.size()))));
            return new ListRuleEntity(key, prices, perLevel.map(AmountEntity::parse));
        }
        Map<String, AmountEntity> one = new HashMap<>();
        listed.forEach((n, amounts) -> one.put(n, amounts.get(0)));
        return kind == SCALE ? new ScaleRuleEntity(key, one) : new TableRuleEntity(key, one);
    }
}
