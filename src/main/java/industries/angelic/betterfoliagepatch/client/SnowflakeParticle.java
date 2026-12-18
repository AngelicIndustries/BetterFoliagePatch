package industries.angelic.betterfoliagepatch.client;

import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import org.lwjgl.opengl.GL11;

import mods.betterfoliage.client.render.particles.ParticleRenderer;
import mods.betterfoliage.config.Configs;
import mods.betterfoliage.utils.MathUtils;

/** A snowflake on Better Foliage's particle base; it moves with the falling physics. */
public class SnowflakeParticle extends ParticleRenderer {

    public static IIcon sprite;

    public SnowflakeParticle(World world, double x, double y, double z) {
        super(sprite, world, x, y, z);
        particleMaxAge = MathUtils
            .randomBetween(rand, Configs.FallingLeaves.minLifetimeTicks, Configs.FallingLeaves.maxLifetimeTicks);
        particleScale = Configs.FallingLeaves.size;
        particleRed = particleGreen = particleBlue = 1f;
        particleAlpha = 1f;
        quadMirrorHorizontally = rand.nextBoolean();
        ((FallingParticle) this).bfp$initFalling(FallingParticle.SNOWFLAKE);
    }

    @Override
    protected void update() {}

    @Override
    protected void render() {
        if (Configs.FallingLeaves.opacityHack) {
            GL11.glDepthMask(true);
        }
        calculateQuadCenter(posX, posY, posZ, prevPosX, prevPosY, prevPosZ);
        renderBillboardQuad();
    }
}
