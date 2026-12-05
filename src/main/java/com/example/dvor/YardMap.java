package com.example.dvor;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Строит двор с двумя пятиэтажками вокруг указанной точки. */
public final class YardMap {
    public static void build(ServerLevel level, BlockPos center) {
        for (int x = -20; x <= 20; x++) {
            for (int z = -20; z <= 20; z++) {
                set(level, center.offset(x, -1, z), Math.abs(x) < 3 ? Blocks.GRAVEL : Blocks.GRASS_BLOCK);
                for (int y = 0; y <= 22; y++) set(level, center.offset(x, y, z), Blocks.AIR);
            }
        }
        house(level, center.offset(-18, 0, -18));
        house(level, center.offset(-18, 0, 12));
        for (int x = -10; x <= 10; x += 5) set(level, center.offset(x, 0, -6), DvorMod.BENCH);
        set(level, center.offset(8, 0, 4), DvorMod.TURNIK);
        set(level, center.offset(11, 0, 4), DvorMod.TURNIK);
        for (int i = 0; i < 4; i++) {
            spawn(level, DvorMod.SVOI, center.offset(-16, 0, -4 + i * 2));
            spawn(level, DvorMod.CHUZHIE, center.offset(16, 0, -4 + i * 2));
        }
    }

    private static void house(ServerLevel level, BlockPos start) {
        for (int x = 0; x <= 36; x++) {
            for (int z = 0; z <= 6; z++) {
                for (int y = 0; y <= 20; y++) {
                    boolean wall = x == 0 || x == 36 || z == 0 || z == 6;
                    boolean floor = y % 4 == 0;
                    if (!wall && !floor) continue;
                    boolean window = wall && y % 4 == 2 && x % 3 == 1;
                    boolean door = y < 3 && !floor && x % 12 == 6;
                    if (door) continue;
                    set(level, start.offset(x, y, z), window ? Blocks.GLASS : Blocks.BRICKS);
                }
            }
        }
    }

    private static void set(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS);
    }

    private static void spawn(ServerLevel level, EntityType<Patsan> type, BlockPos pos) {
        Patsan patsan = type.spawn(level, pos, EntitySpawnReason.COMMAND);
        if (patsan != null) patsan.setPersistenceRequired();
    }
}
