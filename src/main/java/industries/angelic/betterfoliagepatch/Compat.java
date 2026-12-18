package industries.angelic.betterfoliagepatch;

import cpw.mods.fml.common.Loader;

/** Guards the vanilla hooks: classes that touch Better Foliage only load when it is installed. */
public final class Compat {

    private static Boolean betterFoliage;

    private Compat() {}

    public static boolean betterFoliage() {
        if (betterFoliage == null) {
            betterFoliage = Loader.isModLoaded(BetterFoliagePatch.BETTER_FOLIAGE);
        }
        return betterFoliage;
    }
}
