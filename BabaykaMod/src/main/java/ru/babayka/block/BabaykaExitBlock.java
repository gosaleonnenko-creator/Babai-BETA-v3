package ru.babayka.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.levelgen.Heightmap;
import ru.babayka.network.BabaykaNetwork;

import java.util.Set;

/** Скрытая дверь-выход. ПКМ переносит игрока в Верхний мир и даёт временную защиту. */
public class BabaykaExitBlock extends Block {
    public BabaykaExitBlock(Properties properties) { super(properties); }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            MinecraftServer server = serverPlayer.getServer();
            ServerLevel overworld = server == null ? null : server.getLevel(Level.OVERWORLD);
            if (overworld != null) {
                int x = overworld.getSharedSpawnPos().getX();
                int z = overworld.getSharedSpawnPos().getZ();
                int y = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                boolean teleported = serverPlayer.teleportTo(overworld, x + 0.5D, y, z + 0.5D,
                        Set.of(), serverPlayer.getYRot(), serverPlayer.getXRot());
                if (teleported) {
                    serverPlayer.getPersistentData().remove("babayka_deadline_ms");
                    serverPlayer.getPersistentData().putLong("babayka_immunity_until", System.currentTimeMillis() + 120_000L);
                    BabaykaNetwork.sendTimer(serverPlayer, 0);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
