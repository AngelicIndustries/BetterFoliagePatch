package industries.angelic.betterfoliagepatch.mixins.late.betterfoliage;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.betterfoliagepatch.client.LeafEffects;
import mods.betterfoliage.client.Hooks;

/** Leaf chance per block, and snowflakes, in Better Foliage's random display tick. */
@Mixin(value = Hooks.class, remap = false)
public abstract class MixinHooks {

    @Inject(method = "onRandomDisplayTick", at = @At("HEAD"))
    private static void bfp$captureBlock(Block block, World world, int x, int y, int z, CallbackInfo ci) {
        LeafEffects.onDisplayTick(block, world, x, y, z);
    }

    @Redirect(
        method = "onRandomDisplayTick",
        at = @At(
            value = "FIELD",
            target = "Lmods/betterfoliage/config/Configs$FallingLeaves;chance:D",
            opcode = Opcodes.GETSTATIC))
    private static double bfp$leafChance() {
        return LeafEffects.leafChance();
    }

    @Inject(method = "onRandomDisplayTick", at = @At("TAIL"))
    private static void bfp$snowflakes(Block block, World world, int x, int y, int z, CallbackInfo ci) {
        LeafEffects.afterDisplayTick(block, world, x, y, z);
    }
}
