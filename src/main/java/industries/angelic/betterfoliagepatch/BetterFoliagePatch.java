package industries.angelic.betterfoliagepatch;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = BetterFoliagePatch.MODID,
    name = "Better Foliage Patch",
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    acceptableRemoteVersions = "*",
    dependencies = "required-after:unimixins;after:BetterFoliage",
    guiFactory = "industries.angelic.betterfoliagepatch.gui.GuiFactory",
    customProperties = { @Mod.CustomProperty(k = "license", v = "MIT"),
        @Mod.CustomProperty(
            k = "issueTrackerUrl",
            v = "https://github.com/AngelicIndustries/BetterFoliagePatch/issues") })
public class BetterFoliagePatch {

    public static final String MODID = "betterfoliagepatch";
    public static final String MODGROUP = "industries.angelic";
    public static final String BETTER_FOLIAGE = "BetterFoliage";
    public static final Logger LOG = LogManager.getLogger("BetterFoliagePatch");

    @SidedProxy(
        clientSide = "industries.angelic.betterfoliagepatch.ClientProxy",
        serverSide = "industries.angelic.betterfoliagepatch.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }
}
