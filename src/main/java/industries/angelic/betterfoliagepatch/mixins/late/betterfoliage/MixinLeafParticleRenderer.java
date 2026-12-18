package industries.angelic.betterfoliagepatch.mixins.late.betterfoliage;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.betterfoliagepatch.client.FallingParticle;
import industries.angelic.betterfoliagepatch.client.LeafEffects;
import industries.angelic.betterfoliagepatch.config.Config;
import mods.betterfoliage.client.registries.LeafInfo;
import mods.betterfoliage.client.render.particles.LeafParticleRenderer;

@Mixin(value = LeafParticleRenderer.class, remap = false)
public abstract class MixinLeafParticleRenderer {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void bfp$setUp(LeafInfo leafInfo, World world, int x, int y, int z, CallbackInfo ci) {
        LeafEffects.placeNewLeaf((EntityFX) (Object) this, x, y, z);
        if (Config.physics) {
            ((FallingParticle) this).bfp$initFalling(FallingParticle.LEAF);
        }
    }
}
