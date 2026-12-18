package industries.angelic.betterfoliagepatch.client;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameData;
import industries.angelic.betterfoliagepatch.BetterFoliagePatch;
import industries.angelic.betterfoliagepatch.config.Config;
import mods.betterfoliage.client.registries.LeafInfo;
import mods.betterfoliage.client.registries.LeafRegistry;

/** Leaf chance multipliers per block and metadata, from the block list or Better Foliage's particle type. */
public final class LeafRates {

    private static final Map<Block, float[]> cache = new IdentityHashMap<>();
    private static Map<Block, float[]> blockRates;
    private static Map<String, Float> typeRates;

    private LeafRates() {}

    public static void clear() {
        cache.clear();
        blockRates = null;
        typeRates = null;
    }

    public static float factor(Block block, World world, int x, int y, int z) {
        final int meta = world.getBlockMetadata(x, y, z) & 15;
        float[] byMeta = cache.get(block);
        if (byMeta == null) {
            byMeta = new float[16];
            java.util.Arrays.fill(byMeta, Float.NaN);
            cache.put(block, byMeta);
        }
        float factor = byMeta[meta];
        if (Float.isNaN(factor)) {
            factor = compute(block, meta, world, x, y, z);
            byMeta[meta] = factor;
        }
        return factor;
    }

    private static float compute(Block block, int meta, World world, int x, int y, int z) {
        if (blockRates == null) parse();

        final float[] explicit = blockRates.get(block);
        if (explicit != null && !Float.isNaN(explicit[meta])) return explicit[meta];

        if (typeRates.isEmpty()) return 1;
        final LeafInfo leaf = LeafRegistry.getInstance()
            .getLeafForBlock(world, x, y, z);
        if (leaf == null) return 1;
        final Float typeRate = typeRates.get(leaf.particleType);
        return typeRate != null ? typeRate : 1;
    }

    private static void parse() {
        blockRates = new IdentityHashMap<>();
        typeRates = new HashMap<>();

        for (String entry : Config.typeRates) {
            final int eq = entry.lastIndexOf('=');
            final Float rate = eq > 0 ? parseRate(entry, entry.substring(eq + 1)) : null;
            if (rate == null) continue;
            typeRates.put(
                entry.substring(0, eq)
                    .trim(),
                rate);
        }

        for (String entry : Config.blockRates) {
            final int eq = entry.lastIndexOf('=');
            final Float rate = eq > 0 ? parseRate(entry, entry.substring(eq + 1)) : null;
            if (rate == null) continue;

            String name = entry.substring(0, eq)
                .trim();
            int meta = -1;
            final int lastColon = name.lastIndexOf(':');
            if (lastColon > 0 && name.indexOf(':') != lastColon) {
                try {
                    meta = Integer.parseInt(name.substring(lastColon + 1));
                    name = name.substring(0, lastColon);
                } catch (NumberFormatException e) {
                    BetterFoliagePatch.LOG.warn("Bad metadata in leaf rate '{}'", entry);
                    continue;
                }
            }

            final Block block = GameData.getBlockRegistry()
                .getObject(name);
            if (block == null || !name.equals(
                GameData.getBlockRegistry()
                    .getNameForObject(block))) {
                BetterFoliagePatch.LOG.warn("Unknown block in leaf rate '{}'", entry);
                continue;
            }

            final float[] byMeta = blockRates.computeIfAbsent(block, b -> {
                float[] array = new float[16];
                java.util.Arrays.fill(array, Float.NaN);
                return array;
            });
            if (meta < 0) {
                for (int i = 0; i < 16; i++) if (Float.isNaN(byMeta[i])) byMeta[i] = rate;
            } else if (meta < 16) {
                byMeta[meta] = rate;
            }
        }
    }

    private static Float parseRate(String entry, String value) {
        try {
            return Math.max(0f, Float.parseFloat(value.trim()));
        } catch (NumberFormatException e) {
            BetterFoliagePatch.LOG.warn("Bad multiplier in leaf rate '{}'", entry);
            return null;
        }
    }
}
