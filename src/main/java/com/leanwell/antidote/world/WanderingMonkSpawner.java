package com.leanwell.antidote.world;

import com.leanwell.antidote.Antidote;
import com.leanwell.antidote.config.AntidoteConfig;
import com.leanwell.antidote.config.AntidoteConfigManager;
import com.leanwell.antidote.entity.ModEntities;
import com.leanwell.antidote.entity.WanderingMonkEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WanderingMonkSpawner {
    private static final int CHECK_INTERVAL_TICKS = 1200; // Check every 1 minute (2.4s at 500 tick rate)

    private static class CycleState {
        int elapsedTicks = 0;
        float threshold = -1.0F;
    }

    private static final Map<ResourceKey<Level>, CycleState> DIMENSION_CYCLES = new HashMap<>();

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(WanderingMonkSpawner::onWorldTick);
    }

    private static CycleState getState(ResourceKey<Level> dim) {
        return DIMENSION_CYCLES.computeIfAbsent(dim, k -> new CycleState());
    }

    private static void onWorldTick(ServerLevel level) {
        ResourceKey<Level> dim = level.dimension();
        if (!isDimensionEnabled(dim)) {
            return;
        }

        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return;
        }

        double rateMultiplier = getSpawnRateMultiplier(dim);
        if (rateMultiplier <= 0.0) {
            return;
        }

        RandomSource random = level.getRandom();
        CycleState state = getState(dim);
        if (state.threshold < 0.0F) {
            state.threshold = random.nextFloat();
        }

        state.elapsedTicks++;
        if (state.elapsedTicks % CHECK_INTERVAL_TICKS != 0) {
            return;
        }

        // Only scan for nearby active monks once every interval (every 60s / 1,200 ticks)
        for (ServerPlayer player : players) {
            List<WanderingMonkEntity> nearby = level.getEntitiesOfClass(
                WanderingMonkEntity.class,
                player.getBoundingBox().inflate(128.0)
            );
            if (!nearby.isEmpty()) {
                return; // A monk is already active nearby; pause until he departs
            }
        }

        float cumulativeChance = getEffectiveCumulativeChance(dim);
        if (state.threshold > cumulativeChance) {
            return;
        }

        // Pick a random online player in this dimension
        ServerPlayer targetPlayer = players.get(random.nextInt(players.size()));
        if (spawnMonkNear(targetPlayer, false)) {
            // Successfully spawned! Reset timer and pick a new random threshold for the next cycle
            resetCycle(dim, random);
        }
    }

    public static boolean isDimensionEnabled(ResourceKey<Level> dim) {
        AntidoteConfig cfg = AntidoteConfigManager.getConfig();
        AntidoteConfig.WanderingMonkConfig monkCfg = cfg != null && cfg.wanderingMonk != null
            ? cfg.wanderingMonk
            : new AntidoteConfig.WanderingMonkConfig();

        if (dim == Level.OVERWORLD) {
            return monkCfg.spawnInOverworld;
        } else if (dim == Level.NETHER) {
            return monkCfg.spawnInNether;
        } else if (dim == Level.END) {
            return monkCfg.spawnInEnd;
        }
        return false;
    }

    public static double getSpawnRateMultiplier() {
        return getSpawnRateMultiplier(Level.OVERWORLD);
    }

    public static double getSpawnRateMultiplier(ResourceKey<Level> dim) {
        AntidoteConfig cfg = AntidoteConfigManager.getConfig();
        AntidoteConfig.WanderingMonkConfig monkCfg = cfg != null && cfg.wanderingMonk != null
            ? cfg.wanderingMonk
            : new AntidoteConfig.WanderingMonkConfig();

        double base = Math.max(0.0, monkCfg.spawnRateMultiplier);
        if (dim == Level.NETHER) {
            return base * Math.max(0.0, monkCfg.netherRateMultiplier);
        } else if (dim == Level.END) {
            return base * Math.max(0.0, monkCfg.endRateMultiplier);
        }
        return base;
    }

    /**
     * Calculates the cumulative spawn probability based on elapsed time:
     * - 2 minutes (2,400 ticks / 0.1 MC days): 0%
     * - 4 minutes (4,800 ticks / 0.2 MC days): 10%
     * - 6 minutes (7,200 ticks / 0.3 MC days): 25%
     * - 10 minutes (12,000 ticks / 0.5 MC days): 35%
     * - 20 minutes (24,000 ticks / 1.0 MC day): 50%
     * - 30 minutes (36,000 ticks / 1.5 MC days): 75%
     * - 40 minutes (48,000 ticks / 2.0 MC days): 80%
     * - 50 minutes (60,000 ticks / 2.5 MC days): 99%
     * - > 50 minutes: 100% (guaranteed)
     */
    public static float getCumulativeChance(int ticks) {
        float mins = ticks / 1200.0F;
        if (mins < 2.0F) {
            return 0.0F;
        } else if (mins < 4.0F) {
            return 0.10F * ((mins - 2.0F) / 2.0F);
        } else if (mins < 6.0F) {
            return 0.10F + 0.15F * ((mins - 4.0F) / 2.0F);
        } else if (mins < 10.0F) {
            return 0.25F + 0.10F * ((mins - 6.0F) / 4.0F);
        } else if (mins < 20.0F) {
            return 0.35F + 0.15F * ((mins - 10.0F) / 10.0F);
        } else if (mins < 30.0F) {
            return 0.50F + 0.25F * ((mins - 20.0F) / 10.0F);
        } else if (mins < 40.0F) {
            return 0.75F + 0.05F * ((mins - 30.0F) / 10.0F);
        } else if (mins < 50.0F) {
            return 0.80F + 0.19F * ((mins - 40.0F) / 10.0F);
        } else {
            return 1.0F;
        }
    }

    public static float getEffectiveCumulativeChance() {
        return getEffectiveCumulativeChance(Level.OVERWORLD);
    }

    public static float getEffectiveCumulativeChance(ResourceKey<Level> dim) {
        double mult = getSpawnRateMultiplier(dim);
        if (mult <= 0.0) {
            return 0.0F;
        }
        int effectiveTicks = (int) Math.round(getState(dim).elapsedTicks * mult);
        return getCumulativeChance(effectiveTicks);
    }

    public static void resetCycle(RandomSource random) {
        for (ResourceKey<Level> dim : List.of(Level.OVERWORLD, Level.NETHER, Level.END)) {
            resetCycle(dim, random);
        }
    }

    public static void resetCycle(ResourceKey<Level> dim, RandomSource random) {
        CycleState state = getState(dim);
        state.elapsedTicks = 0;
        state.threshold = random != null ? random.nextFloat() : 0.5F;
    }

    public static int getElapsedCycleTicks() {
        return getElapsedCycleTicks(Level.OVERWORLD);
    }

    public static int getElapsedCycleTicks(ResourceKey<Level> dim) {
        return getState(dim).elapsedTicks;
    }

    public static float getCycleThreshold() {
        return getCycleThreshold(Level.OVERWORLD);
    }

    public static float getCycleThreshold(ResourceKey<Level> dim) {
        return getState(dim).threshold;
    }

    public static boolean spawnMonkNear(ServerPlayer targetPlayer, boolean force) {
        if (!(targetPlayer.level() instanceof ServerLevel level)) {
            return false;
        }
        RandomSource random = level.getRandom();

        if (!force) {
            List<WanderingMonkEntity> nearbyMonks = level.getEntitiesOfClass(
                WanderingMonkEntity.class,
                targetPlayer.getBoundingBox().inflate(96.0)
            );
            if (!nearbyMonks.isEmpty()) {
                return false;
            }
        }

        // Try up to 20 positions around the player
        for (int attempt = 0; attempt < 20; attempt++) {
            double distance = (force ? 3.0 : 12.0) + random.nextDouble() * (force ? 6.0 : 24.0);
            double angle = random.nextDouble() * 2.0 * Math.PI;
            double targetX = targetPlayer.getX() + distance * Math.cos(angle);
            double targetZ = targetPlayer.getZ() + distance * Math.sin(angle);

            BlockPos targetPos = findSpawnPos(level, targetPlayer, (int) Math.floor(targetX), (int) Math.floor(targetZ));
            if (targetPos != null) {
                WanderingMonkEntity monk = new WanderingMonkEntity(ModEntities.WANDERING_MONK, level);
                monk.snapTo(targetPos.getX() + 0.5, targetPos.getY(), targetPos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);

                if (level.addFreshEntity(monk)) {
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        monk.getX(), monk.getY() + 1.0, monk.getZ(),
                        25, 0.4, 0.6, 0.4, 0.1);
                    level.playSound(null, monk.getX(), monk.getY(), monk.getZ(),
                        SoundEvents.BELL_RESONATE, SoundSource.NEUTRAL, 1.0F, 1.0F);

                    Antidote.LOGGER.info("Wandering Monk spawned near {} in {} at [{}, {}, {}]",
                        targetPlayer.getScoreboardName(), level.dimension().identifier(),
                        targetPos.getX(), targetPos.getY(), targetPos.getZ());
                    return true;
                }
            }
        }
        return false;
    }

    private static BlockPos findSpawnPos(ServerLevel level, ServerPlayer targetPlayer, int x, int z) {
        if (level.dimension() == Level.NETHER || level.dimensionType().hasCeiling()) {
            // Scan around player's Y level, strictly below the Nether bedrock ceiling (Y < 120)
            int minY = Math.max(level.getMinY() + 2, targetPlayer.getBlockY() - 12);
            int maxY = Math.min(118, targetPlayer.getBlockY() + 10);
            for (int y = maxY; y >= minY; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (isValidSpawnSpace(level, pos)) {
                    return pos;
                }
            }
            return null;
        }

        BlockPos topPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
        return isValidSpawnSpace(level, topPos) ? topPos : null;
    }

    private static boolean isValidSpawnSpace(ServerLevel level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return below.isSolid()
            && below.getFluidState().isEmpty()
            && level.getBlockState(pos).isAir()
            && level.getBlockState(pos.above()).isAir();
    }
}
