package industries.angelic.betterfoliagepatch.client;

import net.minecraftforge.client.event.TextureStitchEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.betterfoliagepatch.BetterFoliagePatch;

public class ClientEvents {

    @SubscribeEvent
    public void onTextureStitchPre(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        SnowflakeParticle.sprite = event.map.registerIcon(BetterFoliagePatch.MODID + ":falling_snow");
    }

    @SubscribeEvent
    public void onTextureStitchPost(TextureStitchEvent.Post event) {
        // Better Foliage's leaf particle types can change with resource packs
        if (event.map.getTextureType() == 0) LeafRates.clear();
    }
}
