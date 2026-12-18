package industries.angelic.betterfoliagepatch.client;

/** Added to Better Foliage's particles: switches one over to the falling physics. */
public interface FallingParticle {

    int LEAF = 1;
    int SNOWFLAKE = 2;

    void bfp$initFalling(int kind);
}
