package com.equivalentaccess.features.surveyor.game.gateways;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.calculators.RingWalkCalculator;
import com.equivalentaccess.features.surveyor.domain.entities.CellEntity;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.entities.SearchProgressEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.RunningSearchGateway;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

/**
 * The search {@code /locate} does, a few spots at a time: first the fixed positions such as the
 * strongholds', then ring after ring of the placement grid. No chunk is generated further than its
 * structure starts.
 */
public final class SlicedStructureSearchGateway implements RunningSearchGateway {
    /** The level searched. */
    private final ServerLevel level;

    /** Where the search started. */
    private final BlockPos from;

    /** The most rings looked at. */
    private final int rings;

    /** The fixed positions still to check, nearest first. */
    private final Deque<Spot> fixed = new ArrayDeque<>();

    /** The grid placements, with the structures each may hold. */
    private final Map<RandomSpreadStructurePlacement, List<Holder<Structure>>> grids =
            new HashMap<>();

    /** The cells of the ring being looked at that are left. */
    private final Deque<Spot> cells = new ArrayDeque<>();

    /** The ring the cells belong to. */
    private int ring = -1;

    /** The nearest fixed position that holds a structure. */
    private Optional<BlockPos> nearestFixed = Optional.empty();

    /** The nearest hit of the ring being looked at. */
    private Optional<BlockPos> nearestInRing = Optional.empty();

    /** One place to look: a chunk, and what may start there. */
    private record Spot(
            ChunkPos chunk, StructurePlacement placement, Holder<Structure> structure) {}

    /** Searches for any of {@code structures} around {@code from}. */
    public SlicedStructureSearchGateway(
            ServerLevel level, BlockPos from, List<Holder<Structure>> structures, int rings) {
        this.level = level;
        this.from = from.immutable();
        this.rings =
                level.getServer().getWorldData().worldGenOptions().generateStructures()
                        ? rings
                        : -1;
        ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
        List<Spot> rigid = new ArrayList<>();
        for (Holder<Structure> structure : structures) {
            for (StructurePlacement placement : state.getPlacementsForStructure(structure)) {
                if (placement instanceof ConcentricRingsStructurePlacement concentric) {
                    List<ChunkPos> positions = state.getRingPositionsFor(concentric);
                    if (positions == null) continue;
                    positions.forEach(chunk -> rigid.add(new Spot(chunk, placement, structure)));
                } else if (placement instanceof RandomSpreadStructurePlacement grid) {
                    grids.computeIfAbsent(grid, key -> new ArrayList<>()).add(structure);
                }
            }
        }
        rigid.sort(Comparator.comparingDouble(spot -> distance(position(spot))));
        if (this.rings >= 0) fixed.addAll(rigid);
    }

    /** Looks at spots until the tick's share of time is used, at least one. */
    @Override
    public SearchProgressEntity step() {
        long end = System.nanoTime() + Constants.Compass.SEARCH_NANOS_PER_TICK;
        try {
            do {
                Optional<SearchProgressEntity> ended = lookOnce();
                if (ended.isPresent()) return ended.get();
            } while (System.nanoTime() < end);
            return SearchProgressEntity.PENDING;
        } catch (RuntimeException ex) {
            // another mod's structure: its error costs this search, not the server
            Constants.Mod.LOG.error("Could not search for a structure", ex);
            return SearchProgressEntity.done(Optional.empty());
        }
    }

    /** One spot, or the step to the next ring; a value when the search is over. */
    private Optional<SearchProgressEntity> lookOnce() {
        Spot next = fixed.poll();
        if (next != null) {
            if (starts(next)) {
                nearestFixed = Optional.of(position(next));
                fixed.clear();
            }
            return Optional.empty();
        }
        next = cells.poll();
        if (next != null) {
            if (starts(next)) nearestInRing = nearer(nearestInRing, position(next));
            return Optional.empty();
        }
        if (nearestInRing.isPresent() || grids.isEmpty() || ring >= rings) {
            Optional<BlockPos> found = nearestFixed;
            if (nearestInRing.isPresent()) found = nearer(found, nearestInRing.get());
            return Optional.of(SearchProgressEntity.done(found.map(this::spot)));
        }
        queue(++ring);
        return Optional.empty();
    }

    /** Puts the spots of one ring of every grid in line. */
    private void queue(int next) {
        ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
        int chunkX = SectionPos.blockToSectionCoord(from.getX());
        int chunkZ = SectionPos.blockToSectionCoord(from.getZ());
        grids.forEach((grid, structures) -> {
            for (CellEntity cell : RingWalkCalculator.ring(next)) {
                ChunkPos chunk =
                        grid.getPotentialStructureChunk(
                                state.getLevelSeed(),
                                chunkX + grid.spacing() * cell.x(),
                                chunkZ + grid.spacing() * cell.z());
                structures.forEach(each -> cells.add(new Spot(chunk, grid, each)));
            }
        });
    }

    /**
     * Whether the structure has a start in the spot's chunk, finding out as {@code /locate} does.
     */
    private boolean starts(Spot spot) {
        StructureCheckResult presence =
                level.structureManager()
                        .checkStructurePresence(
                                spot.chunk(), spot.structure().value(), spot.placement(), false);
        if (presence != StructureCheckResult.CHUNK_LOAD_NEEDED) {
            return presence == StructureCheckResult.START_PRESENT;
        }
        ChunkAccess chunk =
                level.getChunk(spot.chunk().x, spot.chunk().z, ChunkStatus.STRUCTURE_STARTS);
        StructureStart start =
                level.structureManager()
                        .getStartForStructure(
                                SectionPos.bottomOf(chunk), spot.structure().value(), chunk);
        return start != null && start.isValid();
    }

    /** Where {@code /locate} says a spot's structure is. */
    private static BlockPos position(Spot spot) {
        return spot.placement().getLocatePos(spot.chunk());
    }

    /** The nearer of the best so far and another position. */
    private Optional<BlockPos> nearer(Optional<BlockPos> best, BlockPos other) {
        return best.isPresent() && distance(best.get()) <= distance(other)
                ? best
                : Optional.of(other);
    }

    /** How far a position is from the start, squared. */
    private double distance(BlockPos position) {
        return from.distSqr(position);
    }

    /** The position as a compass keeps it. */
    private FoundSpotEntity spot(BlockPos position) {
        return new FoundSpotEntity(
                level.dimension().location().toString(), position.getX(), position.getZ());
    }
}
