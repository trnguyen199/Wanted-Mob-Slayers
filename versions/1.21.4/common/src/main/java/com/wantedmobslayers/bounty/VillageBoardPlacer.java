package com.wantedmobslayers.bounty;

import com.wantedmobslayers.block.BountyBoardBlock;
import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.config.WantedMobSlayersConfig;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Lightweight, worldgen-safe village integration: places a Bounty Board near village Bells
 * when players explore villages, without altering vanilla or modded structure templates.
 */
public final class VillageBoardPlacer {
    private static final Map<ServerLevel, Set<BlockPos>> PROCESSED_BELLS = new WeakHashMap<>();

    private VillageBoardPlacer() {
    }

    public static void tryPlaceNearPlayer(ServerPlayer player) {
        WantedMobSlayersConfig config = ModConfigManager.get();
        if (!config.enableNaturalVillageSpawn) {
            return;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (!level.dimension().equals(Level.OVERWORLD)) {
            return;
        }

        Set<BlockPos> seen = PROCESSED_BELLS.computeIfAbsent(level, w -> new HashSet<>());
        BlockPos origin = player.blockPosition();

        int scanXZ = 16;
        int scanY = 8;
        for (BlockPos pos : BlockPos.betweenClosed(
                origin.getX() - scanXZ, origin.getY() - scanY, origin.getZ() - scanXZ,
                origin.getX() + scanXZ, origin.getY() + scanY, origin.getZ() + scanXZ
        )) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            if (!level.getBlockState(pos).is(Blocks.BELL)) {
                continue;
            }
            BlockPos bellPos = pos.immutable();
            if (seen.contains(bellPos)) {
                continue;
            }
            seen.add(bellPos);

            if (!config.allowMultipleBoardsPerVillage && hasBoardNearby(level, bellPos, config.villageBoardSearchRadius)) {
                continue;
            }
            placeBoardNearBell(level, bellPos);
            return;
        }
    }

    private static boolean hasBoardNearby(ServerLevel level, BlockPos center, int radius) {
        int yRange = 10;
        for (BlockPos pos : BlockPos.betweenClosed(
                center.getX() - radius, center.getY() - yRange, center.getZ() - radius,
                center.getX() + radius, center.getY() + yRange, center.getZ() + radius
        )) {
            if (level.isLoaded(pos) && level.getBlockState(pos).is(ModRegistries.BOUNTY_BOARD_BLOCK.get())) {
                return true;
            }
        }
        return false;
    }

    private static void placeBoardNearBell(ServerLevel level, BlockPos bellPos) {
        for (int dist = 2; dist <= 4; dist++) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos base = bellPos.relative(dir, dist);
                for (int dy = -2; dy <= 2; dy++) {
                    BlockPos candidate = base.above(dy);
                    BlockPos below = candidate.below();
                    if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                            && level.getBlockState(candidate).isAir()
                            && level.getBlockState(candidate.above()).isAir()) {
                        BlockState boardState = ModRegistries.BOUNTY_BOARD_BLOCK.get().defaultBlockState()
                                .setValue(BountyBoardBlock.FACING, dir.getOpposite());
                        level.setBlockAndUpdate(candidate, boardState);
                        return;
                    }
                }
            }
        }
    }
}
