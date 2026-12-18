package industries.angelic.betterfoliagepatch.client;

import java.util.Random;

import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import industries.angelic.betterfoliagepatch.BetterFoliagePatch;
import industries.angelic.betterfoliagepatch.config.Config;
import mods.betterfoliage.config.Configs;

/**
 * Weather driven wind, in blocks per tick. Calm, windy and stormy spells last 6 minutes or until the weather changes;
 * strength is redrawn every 2 seconds and the direction turns slowly. From Fallingleaves (MIT).
 */
public final class Wind {

    private static final float TAU = (float) (2 * Math.PI);
    private static final Random rng = new Random();

    // Better Foliage's default wind and storm strengths, which leave the speeds below as they are
    private static final double DEFAULT_WIND_STRENGTH = 0.5;
    private static final double DEFAULT_STORM_STRENGTH = 0.8;

    public enum State {

        CALM(0.05f, 0.05f, 0.2f),
        WINDY(0.05f, 0.3f, 0.7f),
        STORMY(0.05f, 0.6f, 1.1f);

        final TriangularDistribution speed;

        State(float min, float likely, float max) {
            this.speed = new TriangularDistribution(min, max, likely, rng);
        }

        float sample() {
            double strength = this == STORMY ? Configs.FallingLeaves.stormStrength / DEFAULT_STORM_STRENGTH
                : Configs.FallingLeaves.windStrength / DEFAULT_WIND_STRENGTH;
            return (float) (speed.sample() * strength);
        }
    }

    public static float windX;
    public static float windZ;

    private static SmoothNoise velocityNoise;
    private static SmoothNoise directionTrendNoise;
    private static SmoothNoise directionNoise;

    private static boolean wasRaining;
    private static boolean wasThundering;
    private static State state;
    private static State overriddenState;
    private static int stateDuration;

    private Wind() {}

    public static void reset() {
        wasRaining = false;
        wasThundering = false;
        state = State.CALM;
        overriddenState = null;
        stateDuration = 0;
        windX = windZ = 0;

        velocityNoise = new SmoothNoise(2 * 20, 0, previous -> state.sample());
        directionTrendNoise = new SmoothNoise(30 * 60 * 20, rng.nextFloat() * TAU, previous -> rng.nextFloat() * TAU);
        directionNoise = new SmoothNoise(10 * 20, 0, previous -> (2f * rng.nextFloat() - 1f) * TAU / 8f);
    }

    private static void tickState(World world) {
        --stateDuration;

        if (Config.calmDimensions.contains(world.provider.dimensionId)) {
            if (overriddenState == null) overriddenState = state;
            state = State.CALM;
            return;
        }

        if (overriddenState != null) {
            state = overriddenState;
            overriddenState = null;
        }

        boolean raining = world.isRaining();
        boolean thundering = world.isThundering();

        if (raining != wasRaining || thundering != wasThundering || stateDuration <= 0) {
            if (thundering) {
                state = State.STORMY;
            } else {
                // windy or stormy in rain, calm or windy otherwise
                int index = rng.nextInt(2);
                state = State.values()[raining ? index + 1 : index];
            }
            stateDuration = 6 * 60 * 20;
            if (Config.debugMode) BetterFoliagePatch.LOG.info("Wind is now {}", state);
        }

        wasRaining = raining;
        wasThundering = thundering;
    }

    public static void tick(World world) {
        if (velocityNoise == null) reset();

        tickState(world);

        velocityNoise.tick();
        directionTrendNoise.tick();
        directionNoise.tick();

        float strength = velocityNoise.getNoise();
        float direction = directionTrendNoise.getLerp() + directionNoise.getNoise();

        windX = strength * MathHelper.cos(direction);
        windZ = strength * MathHelper.sin(direction);
    }
}
