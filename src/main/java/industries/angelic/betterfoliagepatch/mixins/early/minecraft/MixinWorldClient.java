package industries.angelic.betterfoliagepatch.mixins.early.minecraft;

import net.minecraft.block.Block;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.betterfoliagepatch.Compat;
import industries.angelic.betterfoliagepatch.client.LeafEffects;

/** Block changes from the server, before they apply: leaf blocks turning into air burst into leaves. */
@Mixin(WorldClient.class)
public abstract class MixinWorldClient {

    @Inject(method = "func_147492_c", at = @At("HEAD"))
    private void bfp$leafBurst(int x, int y, int z, Block block, int meta, CallbackInfoReturnable<Boolean> cir) {
        if (Compat.betterFoliage()) LeafEffects.onServerBlockChange((World) (Object) this, x, y, z, block);
    }
}
