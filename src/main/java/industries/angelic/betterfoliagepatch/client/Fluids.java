package industries.angelic.betterfoliagepatch.client;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidBase;

public final class Fluids {

    private Fluids() {}

    /** Height of the fluid's surface in the block at x, y, z. */
    public static double surface(World world, Block block, int x, int y, int z) {
        if (world.getBlock(x, y + 1, z)
            .getMaterial() == block.getMaterial()) {
            return y + 1;
        }
        if (block instanceof BlockLiquid) {
            return y + 1 - BlockLiquid.getLiquidHeightPercent(world.getBlockMetadata(x, y, z));
        }
        if (block instanceof BlockFluidBase fluid) {
            return y + Math.max(0, Math.min(1, fluid.getFilledPercentage(world, x, y, z)));
        }
        return y + block.getBlockBoundsMaxY();
    }

    /** Direction the fluid flows in, unit length or zero. */
    public static Vec3 flow(World world, Block block, int x, int y, int z, Entity entity) {
        Vec3 flow = Vec3.createVectorHelper(0, 0, 0);
        block.velocityToAddToEntity(world, x, y, z, entity, flow);
        double length = flow.lengthVector();
        if (length > 1e-4) {
            flow.xCoord /= length;
            flow.yCoord /= length;
            flow.zCoord /= length;
        }
        return flow;
    }
}
