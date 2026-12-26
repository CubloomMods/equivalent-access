package com.equivalentaccess.features.bestiary.sigil.game.services;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/**
 * Rolls a creature's loot table as if a player without Looting had killed it, loot modifiers of
 * other mods included.
 */
public final class LootRollsService {
    /** The creature's loot table. */
    private final LootTable table;

    /** A kill by a player without Looting. */
    private final LootParams params;

    /** Prepares the rolls for this creature. */
    public LootRollsService(ServerLevel level, LivingEntity entity) {
        Player player = FakePlayerFactory.getMinecraft(level);
        DamageSource source = level.damageSources().playerAttack(player);
        this.table = level.getServer().reloadableRegistries().getLootTable(entity.getLootTable());
        this.params =
                new LootParams.Builder(level)
                        .withParameter(LootContextParams.THIS_ENTITY, entity)
                        .withParameter(LootContextParams.ORIGIN, entity.position())
                        .withParameter(LootContextParams.DAMAGE_SOURCE, source)
                        .withParameter(LootContextParams.ATTACKING_ENTITY, player)
                        .withParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, player)
                        .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player)
                        .create(LootContextParamSets.ENTITY);
    }

    /** What one kill gives. */
    public List<ItemStack> roll(RandomSource random) {
        return table.getRandomItems(params, random);
    }
}
