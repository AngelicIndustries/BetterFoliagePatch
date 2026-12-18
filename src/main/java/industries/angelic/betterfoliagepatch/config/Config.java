package industries.angelic.betterfoliagepatch.config;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import industries.angelic.betterfoliagepatch.BetterFoliagePatch;

public final class Config {

    public static Configuration configuration;

    public static final class Categories {

        public static final String GENERAL = Configuration.CATEGORY_GENERAL;
        public static final String PHYSICS = "physics";
        public static final String WIND = "wind";
        public static final String SPAWNING = "spawning";
        public static final String SNOWFLAKES = "snowflakes";
        public static final String RATES = "rates";

        public static final String[] ALL = { GENERAL, PHYSICS, WIND, SPAWNING, SNOWFLAKES, RATES };
    }

    public static boolean debugMode;

    public static boolean physics = true;

    public static boolean wind = true;
    public static Set<Integer> calmDimensions = new HashSet<>();

    public static boolean spreadSpawns = true;
    public static boolean leavesOnHit = true;
    public static boolean decayBursts = true;
    public static int decayBurstLeaves = 9;
    public static int decayBurstRange = 48;
    public static int decayBurstsPerTick = 8;

    public static boolean snowflakes = true;
    public static double snowflakeRate = 1.5;

    public static String[] typeRates = { "spruce=0.3", "jungle=0.5" };
    public static String[] blockRates = {};

    private Config() {}

    public static void init(File configDir) {
        configuration = new Configuration(new File(configDir, BetterFoliagePatch.MODID + ".cfg"));
        load();
    }

    public static void load() {
        Configuration c = configuration;

        debugMode = bool(c, Categories.GENERAL, "debugMode", false, "Log debug output.");

        physics = bool(
            c,
            Categories.PHYSICS,
            "enabled",
            true,
            "Falling leaves speed up as they fall, catch the wind at their own pace, spin up, float and drift on water, burn up in lava and stay where they land. Better Foliage's speed, rotation speed, size, lifetime and fadeout settings still apply. Its perturb and ground dampening settings do not.");

        wind = bool(
            c,
            Categories.WIND,
            "enabled",
            true,
            "Replace Better Foliage's wind: calm, windy and stormy spells that follow the weather, gusts every few seconds and a slowly turning direction. Better Foliage's wind strength scales calm and windy spells, its storm strength scales thunderstorms.");
        Property calm = c.get(
            Categories.WIND,
            "calmDimensions",
            new int[] { -1, 1 },
            "Dimension IDs where the wind always stays calm.");
        calm.setLanguageKey(key(Categories.WIND, "calmDimensions"));
        calmDimensions = new HashSet<>();
        for (int id : calm.getIntList()) {
            calmDimensions.add(id);
        }

        spreadSpawns = bool(
            c,
            Categories.SPAWNING,
            "spreadSpawns",
            true,
            "Leaves fall from anywhere under a leaf block instead of from its center.");
        leavesOnHit = bool(
            c,
            Categories.SPAWNING,
            "leavesOnHit",
            true,
            "Punching a leaf block shakes a few leaves loose.");
        decayBursts = bool(
            c,
            Categories.SPAWNING,
            "decayBursts",
            true,
            "Leaves burst from leaf blocks the server removes, such as decaying leaves. Blocks broken by players show their usual break particles instead.");
        decayBurstLeaves = integer(
            c,
            Categories.SPAWNING,
            "decayBurstLeaves",
            9,
            0,
            32,
            "Most leaves in one burst. Half of this on average.");
        decayBurstRange = integer(
            c,
            Categories.SPAWNING,
            "decayBurstRange",
            48,
            8,
            256,
            "Leaf blocks further away than this many blocks never burst.");
        decayBurstsPerTick = integer(
            c,
            Categories.SPAWNING,
            "decayBurstsPerTick",
            8,
            1,
            256,
            "Most bursts in one tick, for when a whole tree goes at once.");

        snowflakes = bool(
            c,
            Categories.SNOWFLAKES,
            "enabled",
            true,
            "Snowflakes fall from leaves where it snows or where snow lies on top.");
        snowflakeRate = dbl(
            c,
            Categories.SNOWFLAKES,
            "rate",
            1.5,
            0.0,
            10.0,
            "Snowflake chance as a multiple of Better Foliage's falling leaf chance.");

        typeRates = list(
            c,
            Categories.RATES,
            "particleTypes",
            new String[] { "spruce=0.3", "jungle=0.5" },
            "Leaf chance multipliers by Better Foliage particle type (see its leafParticleTextureMappings.cfg), as type=multiplier. Types not listed use 1.");
        blockRates = list(
            c,
            Categories.RATES,
            "blocks",
            new String[] {},
            "Leaf chance multipliers for single blocks, as modid:block=multiplier or modid:block:meta=multiplier. These win over particle types. 0 stops a block from dropping leaves.");

        if (c.hasChanged()) {
            c.save();
        }
    }

    private static String key(String category, String name) {
        return BetterFoliagePatch.MODID + ".config." + category + "." + name;
    }

    private static boolean bool(Configuration c, String category, String name, boolean def, String comment) {
        Property p = c.get(category, name, def, comment);
        p.setLanguageKey(key(category, name));
        return p.getBoolean();
    }

    private static int integer(Configuration c, String category, String name, int def, int min, int max,
        String comment) {
        Property p = c.get(category, name, def, comment + " [range: " + min + " ~ " + max + ", default: " + def + "]");
        p.setMinValue(min);
        p.setMaxValue(max);
        p.setLanguageKey(key(category, name));
        return Math.max(min, Math.min(max, p.getInt()));
    }

    private static double dbl(Configuration c, String category, String name, double def, double min, double max,
        String comment) {
        Property p = c.get(category, name, def, comment + " [range: " + min + " ~ " + max + ", default: " + def + "]");
        p.setMinValue(min);
        p.setMaxValue(max);
        p.setLanguageKey(key(category, name));
        return Math.max(min, Math.min(max, p.getDouble()));
    }

    private static String[] list(Configuration c, String category, String name, String[] def, String comment) {
        Property p = c.get(category, name, def, comment);
        p.setLanguageKey(key(category, name));
        return p.getStringList();
    }
}
