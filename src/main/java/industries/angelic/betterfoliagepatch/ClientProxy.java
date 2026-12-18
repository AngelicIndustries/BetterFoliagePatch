package industries.angelic.betterfoliagepatch;

import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.client.event.ConfigChangedEvent;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.betterfoliagepatch.client.ClientEvents;
import industries.angelic.betterfoliagepatch.client.LeafRates;
import industries.angelic.betterfoliagepatch.config.Config;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        Config.init(event.getModConfigurationDirectory());
        FMLCommonHandler.instance()
            .bus()
            .register(this);

        if (Compat.betterFoliage()) {
            MinecraftForge.EVENT_BUS.register(new ClientEvents());
        } else {
            BetterFoliagePatch.LOG.warn("Better Foliage - Legacy Edition is not installed; nothing to patch");
        }
    }

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (!BetterFoliagePatch.MODID.equals(event.modID)) return;
        Config.load();
        if (Compat.betterFoliage()) LeafRates.clear();
    }
}
