package industries.angelic.betterfoliagepatch.mixins.early.minecraft;

import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.betterfoliagepatch.Compat;
import industries.angelic.betterfoliagepatch.client.LeafEffects;

/** Notes block break effects, so blocks players break don't also burst into leaves. */
@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal {

    @Inject(method = "playAuxSFX", at = @At("HEAD"))
    private void bfp$noteBreak(EntityPlayer player, int type, int x, int y, int z, int data, CallbackInfo ci) {
        if (type == 2001 && Compat.betterFoliage()) LeafEffects.onBreakEffect(x, y, z);
    }
}
