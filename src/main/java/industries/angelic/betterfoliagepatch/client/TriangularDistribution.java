package industries.angelic.betterfoliagepatch.client;

import java.util.Random;

/** Samples between min and max, most often near mode. From Fallingleaves (MIT). */
public class TriangularDistribution {

    public final float min, max, mode;
    private final float split;
    private final Random rng;

    public TriangularDistribution(float min, float max, float mode, Random rng) {
        if (!(min < max) || !(min <= mode && mode <= max))
            throw new IllegalArgumentException("not " + min + " <= " + mode + " <= " + max);
        this.min = min;
        this.max = max;
        this.mode = mode;
        this.split = (mode - min) / (max - min);
        this.rng = rng;
    }

    public float sample() {
        float u = rng.nextFloat();
        if (u < split) return min + (float) Math.sqrt(u * (max - min) * (mode - min));
        return max - (float) Math.sqrt((1f - u) * (max - min) * (max - mode));
    }
}
