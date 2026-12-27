package com.equivalentaccess.features.codex.game.blocks;

import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The placed way into the Codex: a low reading desk that faces whoever placed it. */
public final class CodexTableBlock extends HorizontalDirectionalBlock {
    /** The outline of legs and top. */
    private static final VoxelShape SHAPE =
            Shapes.or(
                    Block.box(1, 0, 1, 4, 9, 4),
                    Block.box(12, 0, 1, 15, 9, 4),
                    Block.box(1, 0, 12, 4, 9, 15),
                    Block.box(12, 0, 12, 15, 9, 15),
                    Block.box(3, 3, 3, 13, 4, 13),
                    Block.box(0, 9, 0, 16, 13, 16));

    /** What a right-click does. */
    private final BiConsumer<Player, BlockPos> use;

    /** {@code use} is what the server does when a player right-clicks the table at a position. */
    public CodexTableBlock(Properties properties, BiConsumer<Player, BlockPos> use) {
        super(properties);
        this.use = use;
    }

    /** How the block is described in data. */
    @Override
    protected MapCodec<CodexTableBlock> codec() {
        return simpleCodec(properties -> new CodexTableBlock(properties, use));
    }

    /** Gives the block its facing. */
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** Turns the table to face the player. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    /** The outline of legs and top. */
    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Opens the Codex on the server. */
    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) use.accept(player, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
