package industries.angelic.betterfoliagepatch.mixins.late.betterfoliage;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.betterfoliagepatch.client.FallingParticle;
import industries.angelic.betterfoliagepatch.client.Fluids;
import industries.angelic.betterfoliagepatch.client.Wind;
import industries.angelic.betterfoliagepatch.config.Config;
import mods.betterfoliage.client.render.particles.ParticleRenderer;
import mods.betterfoliage.config.Configs;

/**
 * Falling physics for leaves and snowflakes, ported from Fallingleaves (MIT). Replaces the whole tick, including
 * EntityFX's, for particles switched over with bfp$initFalling.
 */
@Mixin(value = ParticleRenderer.class, remap = false)
public abstract class MixinParticleRenderer extends EntityFX implements FallingParticle {

    @Unique
    private static final float bfp$TAU = (float) (2 * Math.PI);
    @Unique
    private static final double bfp$WATER_FRICTION = 0.075;
    // Better Foliage's default fall speed, which leaves Fallingleaves' gravity as it is
    @Unique
    private static final double bfp$DEFAULT_SPEED = 0.05;

    @Shadow
    protected float rotationRadians;
    @Shadow
    private float previousTickRotation;

    @Unique
    private int bfp$kind;
    @Unique
    private float bfp$gravity;
    @Unique
    private float bfp$windCoefficient;
    @Unique
    private float bfp$maxRotateSpeed;
    @Unique
    private int bfp$maxRotateTime;
    @Unique
    private int bfp$rotateTime;
    @Unique
    private boolean bfp$inWater;
    @Unique
    private boolean bfp$stuckInGround;
    @Unique
    private boolean bfp$fadingFromGroundHit;

    protected MixinParticleRenderer(World world, double x, double y, double z) {
        super(world, x, y, z);
    }

    @Override
    public void bfp$initFalling(int kind) {
        bfp$kind = kind;

        if (kind == SNOWFLAKE) {
            bfp$gravity = 0.0125f + rand.nextFloat() * 0.0125f;
            bfp$windCoefficient = 0.1f + rand.nextFloat() * 0.1f;
            // up to 0.5 turns per second, reached after 3 to 7 seconds
            bfp$maxRotateSpeed = (rand.nextBoolean() ? -1 : 1) * (0.1f + 0.4f * rand.nextFloat()) * bfp$TAU / 20f;
        } else {
            bfp$gravity = 0.08f + rand.nextFloat() * 0.04f;
            bfp$windCoefficient = 0.6f + rand.nextFloat() * 0.4f;
            // up to 2.5 turns per second, reached after 3 to 7 seconds
            bfp$maxRotateSpeed = (rand.nextBoolean() ? -1 : 1) * (0.1f + 2.4f * rand.nextFloat()) * bfp$TAU / 20f;
        }
        bfp$maxRotateSpeed *= Configs.FallingLeaves.rotationSpeed;
        bfp$maxRotateTime = (3 + rand.nextInt(5)) * 20;

        rotationRadians = previousTickRotation = rand.nextFloat() * bfp$TAU;
        if (rand.nextBoolean()) particleScale *= 1.5f;

        motionX = motionY = motionZ = 0;
    }

    @Inject(method = { "onUpdate", "func_70071_h_" }, at = @At("HEAD"), cancellable = true)
    private void bfp$fall(CallbackInfo ci) {
        if (bfp$kind == 0 || (bfp$kind == LEAF && !Config.physics)) return;
        ci.cancel();

        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
        previousTickRotation = rotationRadians;

        boolean enabled = Configs.enabled && Configs.FallingLeaves.enabled
            && (bfp$kind != SNOWFLAKE || Config.snowflakes);
        if (!enabled || ++particleAge >= particleMaxAge) {
            setDead();
            return;
        }

        final int fadeoutAge = particleMaxAge - Math.min(Configs.FallingLeaves.maxFadeoutTicks, particleMaxAge);
        if (particleAge > fadeoutAge) {
            particleAlpha = (particleMaxAge - particleAge) / (float) (particleMaxAge - fadeoutAge);
        }

        final int x = MathHelper.floor_double(posX);
        final int y = MathHelper.floor_double(posY);
        final int z = MathHelper.floor_double(posZ);
        final Block block = worldObj.getBlock(x, y, z);
        final Material material = block.getMaterial();

        if (material == Material.lava && Fluids.surface(worldObj, block, x, y, z) >= posY) {
            worldObj.spawnParticle("lava", posX, posY, posZ, 0, 0, 0);
            setDead();
            return;
        }

        // gravity, plus the weight of rain
        final double gravityScale = Configs.FallingLeaves.speed / bfp$DEFAULT_SPEED;
        final boolean rainedOn = worldObj.isRaining() && worldObj.canBlockSeeTheSky(x, y, z);
        motionY -= 0.04 * gravityScale * (bfp$gravity + (rainedOn ? 0.04 : 0));

        if (material == Material.water) {
            final double waterY = Fluids.surface(worldObj, block, x, y, z);
            if (waterY >= posY - 0.1) {
                if (!bfp$inWater) {
                    // landed on the water
                    bfp$inWater = true;
                    if (Math.abs(waterY - posY) < 0.2) bfp$moveTo(waterY);
                    motionX *= 0.5;
                    motionY *= 0.1;
                    motionZ *= 0.5;
                    bfp$rotateTime = 0;
                } else {
                    // buoyancy: stay at the surface
                    final double depth = Math.max(waterY + 0.1 - posY, 0);
                    motionY += depth * bfp$windCoefficient / 30.0;
                }

                if (worldObj.getBlockMetadata(x, y, z) != 0) {
                    final Vec3 flow = Fluids.flow(worldObj, block, x, y, z, this);
                    motionX += (flow.xCoord * 0.4 - motionX) * bfp$windCoefficient / 60.0;
                    motionZ += (flow.zCoord * 0.4 - motionZ) * bfp$windCoefficient / 60.0;
                }

                motionX *= 1 - bfp$WATER_FRICTION;
                motionY *= 1 - bfp$WATER_FRICTION;
                motionZ *= 1 - bfp$WATER_FRICTION;
            }
        } else {
            // a little slack, so leaves don't keep switching between the wind and the water
            bfp$inWater = false;

            if (!onGround) {
                bfp$rotateTime = Math.min(bfp$rotateTime + 1, bfp$maxRotateTime);
                rotationRadians += (bfp$rotateTime / (float) bfp$maxRotateTime) * bfp$maxRotateSpeed;
            } else {
                bfp$rotateTime = 0;
            }

            // close in on the wind speed; lighter leaves faster
            motionX += (Wind.windX - motionX) * bfp$windCoefficient / 60.0;
            motionZ += (Wind.windZ - motionZ) * bfp$windCoefficient / 60.0;
        }

        bfp$move(motionX, motionY, motionZ);

        if (onGround && Configs.FallingLeaves.fadeoutOnGroundHit && !bfp$fadingFromGroundHit) {
            particleAge = Math.max(particleAge, fadeoutAge);
            bfp$fadingFromGroundHit = true;
        }
    }

    /** Fallingleaves' move: collide with blocks only, and stay put once settled on the ground. */
    @Unique
    private void bfp$move(double dx, double dy, double dz) {
        if (dx == 0 && dy == 0 && dz == 0) return;

        final double oldDx = dx, oldDy = dy, oldDz = dz;

        final List<AxisAlignedBB> boxes = worldObj.getCollidingBoundingBoxes(this, boundingBox.addCoord(dx, dy, dz));
        for (AxisAlignedBB box : boxes) dy = box.calculateYOffset(boundingBox, dy);
        final AxisAlignedBB moved = boundingBox.getOffsetBoundingBox(0, dy, 0);
        for (AxisAlignedBB box : boxes) dx = box.calculateXOffset(moved, dx);
        moved.offset(dx, 0, 0);
        for (AxisAlignedBB box : boxes) dz = box.calculateZOffset(moved, dz);
        moved.offset(0, 0, dz);

        // lose horizontal speed on collision
        if (oldDx != dx) motionX = 0;
        if (oldDz != dz) motionZ = 0;

        onGround = oldDy != dy && oldDy < 0;
        if (!onGround) {
            bfp$stuckInGround = false;
        } else if (!bfp$stuckInGround && Math.abs(dy) < 1e-5) {
            bfp$stuckInGround = true;
        }

        if (bfp$stuckInGround) {
            motionX = motionY = motionZ = 0;
            return;
        }

        boundingBox.setBB(moved);
        posX = (boundingBox.minX + boundingBox.maxX) / 2.0;
        posY = boundingBox.minY + yOffset - ySize;
        posZ = (boundingBox.minZ + boundingBox.maxZ) / 2.0;
    }

    @Unique
    private void bfp$moveTo(double newY) {
        boundingBox.offset(0, newY - posY, 0);
        posY = newY;
    }
}
