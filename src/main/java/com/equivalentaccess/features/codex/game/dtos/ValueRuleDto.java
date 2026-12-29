package com.equivalentaccess.features.codex.game.dtos;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.ScaleRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.TableRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** One value rule as it travels: {@code scales} tells a multiplier from a table. */
public record ValueRuleDto(
        boolean scales,
        String component,
        Optional<String> field,
        Map<String, AmountEntity> listed) {
    /** How it goes over the network. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ValueRuleDto> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL,
                    ValueRuleDto::scales,
                    ByteBufCodecs.STRING_UTF8,
                    ValueRuleDto::component,
                    ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8),
                    ValueRuleDto::field,
                    ByteBufCodecs.map(
                            HashMap::new,
                            ByteBufCodecs.STRING_UTF8,
                            ByteBufCodecs.STRING_UTF8.map(
                                    AmountEntity::parse, AmountEntity::toString)),
                    ValueRuleDto::listed,
                    ValueRuleDto::new);

    /** The rule as it travels. */
    public static ValueRuleDto of(ValueRuleEntity rule) {
        DataKeyEntity key = rule.key();
        return switch (rule) {
            case TableRuleEntity table ->
                    new ValueRuleDto(false, key.component(), key.field(), table.prices());
            case ScaleRuleEntity scale ->
                    new ValueRuleDto(true, key.component(), key.field(), scale.factors());
        };
    }

    /** The rule it stands for. */
    public ValueRuleEntity toEntity() {
        DataKeyEntity key = new DataKeyEntity(component, field);
        return scales ? new ScaleRuleEntity(key, listed) : new TableRuleEntity(key, listed);
    }
}
