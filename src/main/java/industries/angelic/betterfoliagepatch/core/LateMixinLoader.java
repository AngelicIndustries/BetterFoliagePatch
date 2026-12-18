package industries.angelic.betterfoliagepatch.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.FMLLaunchHandler;
import industries.angelic.betterfoliagepatch.BetterFoliagePatch;

@SuppressWarnings("unused")
@LateMixin
public class LateMixinLoader implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.betterfoliagepatch.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        List<String> mixins = new ArrayList<>();
        if (FMLLaunchHandler.side()
            .isClient() && Loader.isModLoaded(BetterFoliagePatch.BETTER_FOLIAGE)) {
            mixins.add("betterfoliage.MixinParticleRenderer");
            mixins.add("betterfoliage.MixinLeafParticleRenderer");
            mixins.add("betterfoliage.MixinWindTracker");
            mixins.add("betterfoliage.MixinHooks");
        }
        return mixins;
    }
}
