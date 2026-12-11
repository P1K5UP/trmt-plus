package milkucha.trmt.erosion;

import milkucha.trmt.TRMTBlocks;
import milkucha.trmt.TRMTConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Small, bounded vegetation regrowth helper used by natural terrain recovery.
 * Regrowth is deliberately limited to short grass, air positions, and normal
 * vanilla survival checks. It never replaces existing blocks or structures.
 */
public final class RecoveryVegetation {

    private static final Direction[] HORIZONTAL = {
            Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
    };

    private RecoveryVegetation() {}

    public static boolean tryRegrow(ServerLevel world, BlockPos groundPos, RandomSource random) {
        TRMTConfig config = TRMTConfig.get();
        float chance = config.recoveryVegetationChance;
        if (chance <= 0.0f || (chance < 1.0f && random.nextFloat() >= chance)) return false;

        BlockPos plantPos = groundPos.above();
        if (!world.getBlockState(plantPos).isAir()) return false;

        if (config.recoveryVegetationEdgeBias && !isExposedEdge(world, groundPos)) return false;

        BlockState plant = Blocks.SHORT_GRASS.defaultBlockState();
        if (!plant.canSurvive(world, plantPos)) return false;

        return world.setBlock(plantPos, plant, net.minecraft.world.level.block.Block.UPDATE_ALL);
    }

    private static boolean isExposedEdge(ServerLevel world, BlockPos pos) {
        for (Direction direction : HORIZONTAL) {
            BlockState neighbour = world.getBlockState(pos.relative(direction));
            if (!isErodedTerrain(neighbour)) return true;
        }
        return false;
    }

    private static boolean isErodedTerrain(BlockState state) {
        return state.is(TRMTBlocks.ERODED_GRASS_BLOCK)
                || state.is(TRMTBlocks.ERODED_DIRT)
                || state.is(TRMTBlocks.ERODED_COARSE_DIRT)
                || state.is(TRMTBlocks.ERODED_SAND);
    }
}
