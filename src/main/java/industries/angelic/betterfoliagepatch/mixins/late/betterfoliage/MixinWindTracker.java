package industries.angelic.betterfoliagepatch.mixins.late.betterfoliage;

import net.minecraft.client.Minecraft;
import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import cpw.mods.fml.common.gameevent.TickEvent;
import industries.angelic.betterfoliagepatch.client.Wind;
import industries.angelic.betterfoliagepatch.config.Config;
import mods.betterfoliage.client.WindTracker;
import mods.betterfoliage.config.Configs;

/** Drives Better Foliage's wind values from the weather based wind, so its own leaf motion follows it too. */
@Mixin(value = WindTracker.class, remap = false)
public abstract class MixinWindTracker {

    @Inject(method = "handleWorldTick", at = @At("HEAD"), cancellable = true)
    private void bfp$tickWind(TickEvent.ClientTickEvent event, CallbackInfo ci) {
        if (!Config.wind) return;
        ci.cancel();

        if (event.phase != TickEvent.Phase.START) return;
        if (!(Configs.enabled && Configs.FallingLeaves.enabled)) return;
        final World world = Minecraft.getMinecraft().theWorld;
        if (world == null) return;

        Wind.tick(world);
        WindTracker.currentX = Wind.windX;
        WindTracker.currentZ = Wind.windZ;
    }

    @Inject(method = "handleWorldLoad", at = @At("HEAD"))
    private void bfp$resetWind(WorldEvent.Load event, CallbackInfo ci) {
        if (event.world.isRemote) Wind.reset();
    }
}
