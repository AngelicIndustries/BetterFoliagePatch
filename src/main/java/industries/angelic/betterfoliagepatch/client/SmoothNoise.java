package industries.angelic.betterfoliagepatch.client;

/** A value that moves smoothly from one random sample to the next. From Fallingleaves (MIT). */
public class SmoothNoise {

    public interface Next {

        float apply(float previous);
    }

    private float leftNoise;
    private float rightNoise;
    private int ticks;
    private float t;
    private final int tickInterval;
    private final Next nextNoise;

    public SmoothNoise(int tickInterval, float initial, Next nextNoise) {
        if (tickInterval < 1) throw new IllegalArgumentException("tickInterval " + tickInterval + " < 1");
        this.tickInterval = tickInterval;
        this.nextNoise = nextNoise;
        this.leftNoise = initial;
        this.rightNoise = nextNoise.apply(leftNoise);
    }

    public static float smoothstep(float t) {
        return t * t * (3 - 2 * t);
    }

    public void tick() {
        if (++ticks == tickInterval) {
            ticks = 0;
            leftNoise = rightNoise;
            rightNoise = nextNoise.apply(leftNoise);
        }
        t = ticks / (float) tickInterval;
    }

    public float getLerp() {
        return leftNoise + t * (rightNoise - leftNoise);
    }

    public float getNoise() {
        return leftNoise + smoothstep(t) * (rightNoise - leftNoise);
    }
}
