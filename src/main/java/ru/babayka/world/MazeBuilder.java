package ru.babayka.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import ru.babayka.registry.ModBlocks;

import java.util.ArrayList;
import java.util.List;

/** Строит общий для измерения процедурный лабиринт-особняк при первом входе. */
public final class MazeBuilder {
    public static final int BASE_Y = 4;
    public static final int CELLS = 17;
    public static final int CELL_SIZE = 7;
    public static final int BASE_X = -(CELLS * CELL_SIZE) / 2;
    public static final int BASE_Z = -(CELLS * CELL_SIZE) / 2;
    private static final int WALL_HEIGHT = 4;

    private static final class Cell {
        boolean north = true, east = true, south = true, west = true, visited;
    }

    public static void ensureBuilt(ServerLevel level) {
        BlockPos marker = new BlockPos(BASE_X, BASE_Y, BASE_Z);
        if (level.getBlockState(marker).is(Blocks.DEEPSLATE_TILES)) return;
        build(level);
    }

    private static void build(ServerLevel level) {
        Cell[][] maze = new Cell[CELLS][CELLS];
        for (int x = 0; x < CELLS; x++) for (int z = 0; z < CELLS; z++) maze[x][z] = new Cell();
        carveMaze(maze, level.getRandom());

        // Пол, потолок и внутренние перегородки. Проходы оставляем двухблочной ширины.
        for (int x = 0; x < CELLS; x++) {
            for (int z = 0; z < CELLS; z++) {
                int wx = BASE_X + x * CELL_SIZE;
                int wz = BASE_Z + z * CELL_SIZE;
                boolean lowCeiling = (x != 0 || z != 0) && ((x * 7 + z * 3) % 13 == 0);
                for (int dx = 0; dx < CELL_SIZE; dx++) {
                    for (int dz = 0; dz < CELL_SIZE; dz++) {
                        set(level, wx + dx, BASE_Y, wz + dz, Blocks.DEEPSLATE_TILES);
                        set(level, wx + dx, BASE_Y + WALL_HEIGHT + 1, wz + dz, Blocks.DARK_OAK_PLANKS);
                        // В отдельных комнатах низкий потолок: игрок проходит стоя,
                        // а Бабайка вынуждена приседать или ползти.
                        if (lowCeiling && dx > 0 && dx < CELL_SIZE - 1 && dz > 0 && dz < CELL_SIZE - 1) {
                            set(level, wx + dx, BASE_Y + 3, wz + dz, Blocks.DARK_OAK_PLANKS);
                        }
                    }
                }
                buildNorthWall(level, wx, wz, maze[x][z].north);
                buildWestWall(level, wx, wz, maze[x][z].west);
                if (x == CELLS - 1) buildEastBoundary(level, wx + CELL_SIZE, wz);
                if (z == CELLS - 1) buildSouthBoundary(level, wx, wz + CELL_SIZE);
            }
        }

        // Стартовый вход оставляем открытым; выход спрятан в дальней комнате.
        int exitX = BASE_X + (CELLS - 1) * CELL_SIZE + CELL_SIZE / 2;
        int exitZ = BASE_Z + (CELLS - 1) * CELL_SIZE + CELL_SIZE / 2;
        set(level, exitX, BASE_Y + 1, exitZ, ModBlocks.EXIT_DOOR.get());
        set(level, exitX, BASE_Y + 2, exitZ, Blocks.SOUL_LANTERN);

        // Небольшая зона старта без потолочной темноты — игрок сразу понимает, где оказался.
        for (int dx = 2; dx <= 4; dx++) {
            for (int dz = 2; dz <= 4; dz++) {
                set(level, BASE_X + dx, BASE_Y + WALL_HEIGHT + 1, BASE_Z + dz, Blocks.AIR);
            }
        }

        // Редкие дубы за пределами особняка — ориентиры в вечном тумане.
        buildSparseOaks(level);
    }

    private static void buildSparseOaks(ServerLevel level) {
        RandomSource random = level.getRandom();
        for (int i = 0; i < 24; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            int radius = 78 + random.nextInt(34);
            int x = (int)Math.round(Math.cos(angle) * radius);
            int z = (int)Math.round(Math.sin(angle) * radius);
            int groundY = BASE_Y + 1;
            int height = 4 + random.nextInt(3);
            for (int y = 0; y < height; y++) {
                level.setBlock(new BlockPos(x, groundY + y, z), Blocks.OAK_LOG.defaultBlockState(), 2);
            }
            for (int dy = -1; dy <= 2; dy++) {
                int spread = dy == 2 ? 1 : 2;
                for (int dx = -spread; dx <= spread; dx++) {
                    for (int dz = -spread; dz <= spread; dz++) {
                        if (Math.abs(dx) == spread && Math.abs(dz) == spread && random.nextBoolean()) continue;
                        BlockPos leaf = new BlockPos(x + dx, groundY + height - 2 + dy, z + dz);
                        if (level.getBlockState(leaf).isAir()) {
                            level.setBlock(leaf, Blocks.OAK_LEAVES.defaultBlockState()
                                    .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true), 2);
                        }
                    }
                }
            }
        }
    }

    private static void carveMaze(Cell[][] maze, RandomSource random) {
        List<int[]> stack = new ArrayList<>();
        maze[0][0].visited = true;
        stack.add(new int[]{0, 0});
        int[][] dirs = {{0,-1},{1,0},{0,1},{-1,0}}; // север, восток, юг, запад
        while (!stack.isEmpty()) {
            int[] p = stack.get(stack.size() - 1);
            int x = p[0], z = p[1];
            List<Integer> candidates = new ArrayList<>();
            for (int d = 0; d < 4; d++) {
                int nx = x + dirs[d][0], nz = z + dirs[d][1];
                if (nx >= 0 && nz >= 0 && nx < CELLS && nz < CELLS && !maze[nx][nz].visited) candidates.add(d);
            }
            if (candidates.isEmpty()) {
                stack.remove(stack.size() - 1);
                continue;
            }
            int d = candidates.get(random.nextInt(candidates.size()));
            int nx = x + dirs[d][0], nz = z + dirs[d][1];
            if (d == 0) { maze[x][z].north = false; maze[nx][nz].south = false; }
            if (d == 1) { maze[x][z].east = false; maze[nx][nz].west = false; }
            if (d == 2) { maze[x][z].south = false; maze[nx][nz].north = false; }
            if (d == 3) { maze[x][z].west = false; maze[nx][nz].east = false; }
            maze[nx][nz].visited = true;
            stack.add(new int[]{nx, nz});
        }
    }

    private static void buildNorthWall(ServerLevel level, int x, int z, boolean closed) {
        for (int dx = 0; dx < CELL_SIZE; dx++) {
            if (!closed && (dx == CELL_SIZE / 2 || dx == CELL_SIZE / 2 - 1)) continue;
            for (int y = 1; y <= WALL_HEIGHT; y++) set(level, x + dx, BASE_Y + y, z, Blocks.DEEPSLATE_BRICKS);
        }
    }

    private static void buildWestWall(ServerLevel level, int x, int z, boolean closed) {
        for (int dz = 0; dz < CELL_SIZE; dz++) {
            if (!closed && (dz == CELL_SIZE / 2 || dz == CELL_SIZE / 2 - 1)) continue;
            for (int y = 1; y <= WALL_HEIGHT; y++) set(level, x, BASE_Y + y, z + dz, Blocks.DEEPSLATE_BRICKS);
        }
    }

    private static void buildEastBoundary(ServerLevel level, int x, int z) {
        for (int dz = 0; dz < CELL_SIZE; dz++) for (int y = 1; y <= WALL_HEIGHT; y++)
            set(level, x, BASE_Y + y, z + dz, Blocks.DEEPSLATE_BRICKS);
    }

    private static void buildSouthBoundary(ServerLevel level, int x, int z) {
        for (int dx = 0; dx < CELL_SIZE; dx++) for (int y = 1; y <= WALL_HEIGHT; y++)
            set(level, x + dx, BASE_Y + y, z, Blocks.DEEPSLATE_BRICKS);
    }

    private static void set(ServerLevel level, int x, int y, int z, net.minecraft.world.level.block.Block block) {
        level.setBlock(new BlockPos(x, y, z), block.defaultBlockState(), 2);
    }

    private MazeBuilder() {}
}
