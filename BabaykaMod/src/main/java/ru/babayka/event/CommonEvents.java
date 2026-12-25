package ru.babayka.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.babayka.BabaykaMod;
import ru.babayka.entity.BabaykaEntity;
import ru.babayka.network.BabaykaNetwork;
import ru.babayka.registry.ModEntities;
import ru.babayka.registry.ModSounds;
import ru.babayka.world.BabaykaDimension;
import ru.babayka.world.MazeBuilder;

import java.util.Set;

@Mod.EventBusSubscriber(modid = BabaykaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CommonEvents {
    private static final String ENTER_AFTER_RESPAWN = "babayka_enter_after_respawn";
    private static final String DIED_ONCE = "babayka_died_once";
    private static final String DEADLINE_MS = "babayka_deadline_ms";
    private static final String OVERWORLD_TICKS = "babayka_overworld_ticks";
    private static final long TEN_MINUTES_MS = 600_000L;

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!player.level().dimension().equals(BabaykaDimension.NIGHTMARE)
                && !player.getPersistentData().getBoolean(DIED_ONCE)) {
            player.getPersistentData().putBoolean(ENTER_AFTER_RESPAWN, true);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        var oldTag = event.getOriginal().getPersistentData();
        var newTag = event.getEntity().getPersistentData();
        boolean diedInNightmare = event.getOriginal().level().dimension().equals(BabaykaDimension.NIGHTMARE);
        for (String key : new String[]{ENTER_AFTER_RESPAWN, DIED_ONCE, OVERWORLD_TICKS}) {
            if (oldTag.contains(key)) newTag.put(key, oldTag.get(key).copy());
        }
        // Смерть внутри кошмара завершает забег: не переносим просроченный дедлайн
        // на нового игрока, который уже возродится в обычном мире.
        if (!diedInNightmare && oldTag.contains(DEADLINE_MS)) {
            newTag.putLong(DEADLINE_MS, oldTag.getLong(DEADLINE_MS));
        } else {
            newTag.remove(DEADLINE_MS);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var data = player.getPersistentData();
        if (!data.getBoolean(ENTER_AFTER_RESPAWN)) return;

        MinecraftServer server = player.getServer();
        if (server == null) return;
        ServerLevel nightmare = server.getLevel(BabaykaDimension.NIGHTMARE);
        // Не сбрасываем флаг: если измерение недоступно, следующая смерть сможет
        // повторить попытку вместо того, чтобы навсегда потерять первое вхождение.
        if (nightmare == null) return;

        MazeBuilder.ensureBuilt(nightmare);
        double startX = MazeBuilder.BASE_X + MazeBuilder.CELL_SIZE / 2.0D;
        double startZ = MazeBuilder.BASE_Z + MazeBuilder.CELL_SIZE / 2.0D;
        boolean teleported = player.teleportTo(nightmare, startX, MazeBuilder.BASE_Y + 1.0D, startZ,
                Set.of(), player.getYRot(), player.getXRot());
        if (!teleported) return;

        data.remove(ENTER_AFTER_RESPAWN);
        data.putBoolean(DIED_ONCE, true);
        data.putLong(DEADLINE_MS, System.currentTimeMillis() + TEN_MINUTES_MS);
        spawnBabayka(nightmare, player, 1, 13.0D);
        BabaykaNetwork.sendTimer(player, 600);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;

        if (player.level().dimension().equals(BabaykaDimension.NIGHTMARE)) {
            // Кошмарное измерение всегда остаётся ночью, даже после команд /time set.
            ServerLevel nightmareLevel = (ServerLevel) player.level();
            if (nightmareLevel.getDayTime() != 18_000L) nightmareLevel.setDayTime(18_000L);
            long deadline = player.getPersistentData().getLong(DEADLINE_MS);
            if (deadline == 0L) {
                deadline = System.currentTimeMillis() + TEN_MINUTES_MS;
                player.getPersistentData().putLong(DEADLINE_MS, deadline);
            }
            long msLeft = deadline - System.currentTimeMillis();
            int secondsLeft = (int)Math.max(0L, (msLeft + 999L) / 1000L);
            if (player.tickCount % 20 == 0) BabaykaNetwork.sendTimer(player, secondsLeft);
            if (player.tickCount % 300 == 0) {
                // Шёпот появляется позади игрока, чтобы звук ощущался пространственным.
                var behind = player.position().subtract(player.getLookAngle().scale(4.0D));
                BlockPos whisperPos = BlockPos.containing(behind.x, behind.y + 0.5D, behind.z);
                player.level().playSound(null, whisperPos, ModSounds.WHISPER.get(), SoundSource.AMBIENT,
                        0.8F, 0.78F + player.getRandom().nextFloat() * 0.32F);
            }
            if (secondsLeft <= 0 && player.tickCount % 20 == 0 && !player.isDeadOrDying()) {
                // die(DamageSource) — резервный путь, если hurt() не снял здоровье
                // из-за режима/защиты. Если сторонний мод отменит смерть, повторим попытку.
                DamageSource timeoutSource = player.damageSources().fellOutOfWorld();
                player.hurt(timeoutSource, Float.MAX_VALUE);
                if (!player.isDeadOrDying()) player.die(timeoutSource);
            }

            if (player.tickCount % 100 == 0) {
                long elapsed = TEN_MINUTES_MS - Math.max(0L, msLeft);
                int stage = elapsed < 120_000L ? 1 : (elapsed < 360_000L ? 2 : 3);
                var nearby = ((ServerLevel) player.level()).getEntitiesOfClass(BabaykaEntity.class,
                        player.getBoundingBox().inflate(64.0D));
                if (nearby.isEmpty()) {
                    spawnBabayka((ServerLevel)player.level(), player, stage, 18.0D);
                } else {
                    // Стадия преследования монотонна: игрок с более свежим таймером
                    // не должен случайно ослабить общую сущность в мультиплеере.
                    for (BabaykaEntity entity : nearby) {
                        if (stage > entity.getStage()) entity.setStage(stage);
                        if (entity.getTarget() == null || !entity.getTarget().isAlive()) {
                            entity.setTarget(player);
                        }
                    }
                }
            }
        } else if (player.level().dimension().equals(Level.OVERWORLD)) {
            if (player.tickCount % 1200 != 0) return;
            long immunityUntil = player.getPersistentData().getLong("babayka_immunity_until");
            if (System.currentTimeMillis() < immunityUntil) return;

            long played = player.getPersistentData().getLong(OVERWORLD_TICKS) + 1200L;
            player.getPersistentData().putLong(OVERWORLD_TICKS, played);
            int day = (int)(played / 24_000L);
            if (day < 2) return;

            ServerLevel level = (ServerLevel)player.level();
            int stage = day >= 8 ? 3 : (day >= 5 ? 2 : 1);
            var nearby = level.getEntitiesOfClass(BabaykaEntity.class,
                    player.getBoundingBox().inflate(64.0D));
            if (!nearby.isEmpty()) {
                // В обычном мире уже появившаяся Бабайка тоже переходит на новые стадии
                // по мере игровых дней; раньше стадия менялась только в кошмаре.
                for (BabaykaEntity entity : nearby) {
                    if (stage > entity.getStage()) entity.setStage(stage);
                    if (entity.getTarget() == null || !entity.getTarget().isAlive()) {
                        entity.setTarget(player);
                    }
                }
                return;
            }

            if (!level.isNight() && player.getY() > 48.0D) return;
            int chanceDenominator = Math.max(3, 18 - day * 2);
            if (level.getRandom().nextInt(chanceDenominator) != 0) return;
            spawnBabayka(level, player, stage, 22.0D);
        }
    }

    private static void spawnBabayka(ServerLevel level, ServerPlayer player, int stage, double radius) {
        if (!level.getEntitiesOfClass(BabaykaEntity.class, player.getBoundingBox().inflate(36.0D)).isEmpty()) return;
        for (int attempt = 0; attempt < 8; attempt++) {
            double angle = level.getRandom().nextDouble() * Math.PI * 2.0D;
            int x = (int)Math.floor(player.getX() + Math.cos(angle) * radius);
            int z = (int)Math.floor(player.getZ() + Math.sin(angle) * radius);
            int y;
            if (level.dimension().equals(BabaykaDimension.NIGHTMARE)) {
                // Внутри лабиринта карта высот видит крышу на Y=9.
                // Спавнимся на полу особняка, а не поверх его потолка.
                y = MazeBuilder.BASE_Y + 1;
            } else {
                y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (Math.abs(y - player.getY()) > 8.0D) y = player.blockPosition().getY();
            }
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) continue;
            if (!level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) continue;
            if (!level.getBlockState(pos.above(2)).getCollisionShape(level, pos.above(2)).isEmpty()) continue;
            if (level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty()) continue;
            if (level.getBrightness(LightLayer.BLOCK, pos) > 8 && stage == 1) continue;
            BabaykaEntity entity = ModEntities.BABAYKA.get().create(level);
            if (entity == null) return;
            entity.moveTo(x + 0.5D, y, z + 0.5D, level.getRandom().nextFloat() * 360.0F, 0.0F);
            entity.setStage(stage);
            entity.setTarget(player);
            level.addFreshEntity(entity);
            return;
        }
    }

    private CommonEvents() {}
}
