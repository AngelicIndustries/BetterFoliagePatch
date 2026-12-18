package industries.angelic.betterfoliagepatch.mixins.early.minecraft;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerControllerMP;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.betterfoliagepatch.Compat;
import industries.angelic.betterfoliagepatch.client.LeafEffects;

/** Leaves fall when a leaf block is hit. */
@Mixin(PlayerControllerMP.class)
public abstract class MixinPlayerControllerMP {

    @Shadow
    @Final
    private Minecraft mc;

    @Inject(method = "clickBlock", at = @At("HEAD"))
    private void bfp$shakeLeaves(int x, int y, int z, int side, CallbackInfo ci) {
        if (Compat.betterFoliage()) LeafEffects.onBlockClicked(mc.theWorld, x, y, z);
    }
}
