package industries.angelic.betterfoliagepatch.client;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import industries.angelic.betterfoliagepatch.BetterFoliagePatch;
import industries.angelic.betterfoliagepatch.config.Config;
import mods.betterfoliage.client.render.particles.LeafParticleRenderer;
import mods.betterfoliage.config.Configs;

/** Where falling leaves and snowflakes come from: random display ticks, hits and blocks the server removes. */
public final class LeafEffects {

    private static final Random rand = new Random();

    // Set while spawning leaves inside a block that is going away, read by the leaf particle's constructor
    private static boolean spawnInside;

    // The block of the random display tick Better Foliage is handling
    private static Block tickBlock;
    private static World tickWorld;
    private static int tickX, tickY, tickZ;

    // Positions that just played a block break effect: a player broke them
    private static final Map<Long, Long> recentBreaks = new HashMap<>();
    private static long burstTick = Long.MIN_VALUE;
    private static int burstsThisTick;

    private LeafEffects() {}

    private static boolean fallingLeavesOn() {
        return Configs.enabled && Configs.FallingLeaves.enabled;
    }

    private static boolean isFallingLeafBlock(Block block, World world, int x, int y, int z) {
        return Configs.Blocks.fallingLeaves != null && Configs.Blocks.fallingLeaves.matches(block, world, x, y, z);
    }

    /** Moves a new leaf particle from the block's center to a random spot under it, or inside it. */
    public static void placeNewLeaf(EntityFX leaf, int x, int y, int z) {
        double py;
        if (spawnInside) {
            py = y + rand.nextDouble();
        } else if (Config.spreadSpawns) {
            py = y - 0.1;
        } else {
            return;
        }
        leaf.setPosition(x + rand.nextDouble(), py, z + rand.nextDouble());
        leaf.prevPosX = leaf.lastTickPosX = leaf.posX;
        leaf.prevPosY = leaf.lastTickPosY = leaf.posY;
        leaf.prevPosZ = leaf.lastTickPosZ = leaf.posZ;
    }

    // Random display ticks

    public static void onDisplayTick(Block block, World world, int x, int y, int z) {
        if (!Configs.enabled) {
            // Better Foliage returns early, so afterDisplayTick won't clear these
            tickBlock = null;
            tickWorld = null;
            return;
        }
        tickBlock = block;
        tickWorld = world;
        tickX = x;
        tickY = y;
        tickZ = z;
    }

    /** Better Foliage's leaf chance for the block of the current display tick. */
    public static double leafChance() {
        if (tickBlock == null) return Configs.FallingLeaves.chance;
        return Configs.FallingLeaves.chance * LeafRates.factor(tickBlock, tickWorld, tickX, tickY, tickZ);
    }

    public static void afterDisplayTick(Block block, World world, int x, int y, int z) {
        tickBlock = null;
        tickWorld = null;

        if (!Config.snowflakes || !fallingLeavesOn()) return;
        if (rand.nextDouble() >= Configs.FallingLeaves.chance * Config.snowflakeRate) return;
        if (!world.isAirBlock(x, y - 1, z) || !isFallingLeafBlock(block, world, x, y, z)) return;
        if (!isSnowy(world, x, y, z)) return;
        spawnSnowflakes(world, x, y, z, 1, false);
    }

    // Hits

    public static void onBlockClicked(World world, int x, int y, int z) {
        if (!Config.leavesOnHit || !fallingLeavesOn() || world == null) return;
        final Block block = world.getBlock(x, y, z);
        if (!isFallingLeafBlock(block, world, x, y, z) || !world.isAirBlock(x, y - 1, z)) return;

        final int leaves = binomial(3);
        spawnLeaves(world, x, y, z, leaves, false);
        if (Config.snowflakes && isSnowy(world, x, y, z)) {
            spawnSnowflakes(world, x, y, z, binomial(6), false);
        }
        if (Config.debugMode) BetterFoliagePatch.LOG.info("{} leaves shaken from {} {} {}", leaves, x, y, z);
    }

    // Blocks the server removes

    public static void onBreakEffect(int x, int y, int z) {
        final World world = Minecraft.getMinecraft().theWorld;
        if (world == null) return;
        final long now = world.getTotalWorldTime();
        if (recentBreaks.size() > 256) {
            for (Iterator<Long> it = recentBreaks.values()
                .iterator(); it.hasNext();) {
                if (now - it.next() > 40) it.remove();
            }
        }
        recentBreaks.put(pack(x, y, z), now);
    }

    public static void onServerBlockChange(World world, int x, int y, int z, Block newBlock) {
        if (newBlock.getMaterial() != Material.air || !Config.decayBursts || !fallingLeavesOn()) return;

        final Block old = world.getBlock(x, y, z);
        if (old.getMaterial() == Material.air || !isFallingLeafBlock(old, world, x, y, z)) return;

        final EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || player.getDistanceSq(x + 0.5, y + 0.5, z + 0.5)
            > (double) Config.decayBurstRange * Config.decayBurstRange) return;

        final long now = world.getTotalWorldTime();
        final Long broken = recentBreaks.remove(pack(x, y, z));
        if (broken != null && now - broken <= 20) return;

        if (now != burstTick) {
            burstTick = now;
            burstsThisTick = 0;
        }
        if (burstsThisTick >= Config.decayBurstsPerTick) return;
        burstsThisTick++;

        spawnLeaves(world, x, y, z, binomial(Config.decayBurstLeaves), true);
        if (Config.snowflakes && isSnowy(world, x, y, z)) {
            spawnSnowflakes(world, x, y, z, binomial(2 * Config.decayBurstLeaves), true);
        }
        if (Config.debugMode) BetterFoliagePatch.LOG.info("Leaf burst at {} {} {}", x, y, z);
    }

    // Spawning

    private static void spawnLeaves(World world, int x, int y, int z, int count, boolean inside) {
        spawnInside = inside;
        try {
            for (int i = 0; i < count; i++) {
                LeafParticleRenderer.spawnLeafParticle(world, x, y, z);
            }
        } finally {
            spawnInside = false;
        }
    }

    private static void spawnSnowflakes(World world, int x, int y, int z, int count, boolean inside) {
        if (SnowflakeParticle.sprite == null) return;
        for (int i = 0; i < count; i++) {
            new SnowflakeParticle(
                world,
                x + rand.nextDouble(),
                inside ? y + rand.nextDouble() : y - 0.1,
                z + rand.nextDouble());
        }
    }

    /** Snow falls here, or snow lies on top of the column. */
    public static boolean isSnowy(World world, int x, int y, int z) {
        if (world.getBiomeGenForCoords(x, z)
            .getFloatTemperature(x, y, z) < 0.15F) return true;
        final int top = world.getPrecipitationHeight(x, z);
        return world.getBlock(x, top, z) == Blocks.snow_layer || world.getBlock(x, top - 1, z) == Blocks.snow;
    }

    /** Successes in n fair coin flips: the middle more likely than the ends. */
    private static int binomial(int n) {
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (rand.nextBoolean()) count++;
        }
        return count;
    }

    private static long pack(int x, int y, int z) {
        return ((long) x & 0x3FFFFFFL) << 38 | ((long) z & 0x3FFFFFFL) << 12 | (y & 0xFFFL);
    }
}
