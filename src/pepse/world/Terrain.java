package pepse.world;

import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;
import pepse.util.ColorSupplier;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the terrain generation for the game world using a combination of sine waves.
 */
public class Terrain {
    private static final Color BASE_GROUND_COLOR = new Color(212, 123, 74);
    private static final int TERRAIN_DEPTH = 20;
    private final float groundHeightAtX0;
    private final int seed;

    /**
     * Constructs a Terrain object.
     * @param windowDimensions The dimensions of the game window.
     * @param seed The seed to make the terrain generation reproducible.
     */
    public Terrain(Vector2 windowDimensions, int seed) {
        this.groundHeightAtX0 = windowDimensions.y() * 2 / 3f;
        this.seed = seed;
    }

    /**
     * Calculates the ground height at a given x-coordinate using a combination of sine waves.
     * This creates a smooth, non-flat, and interesting landscape.
     * @param x The x-coordinate.
     * @return The ground height at that coordinate.
     */
    public float groundHeightAt(float x) {
        // Use the seed to create a phase shift, making each world's terrain unique
        double phaseShift = this.seed;

        double wave1 = 75 * Math.sin((x + phaseShift) / 100f);
        double wave2 = 25 * Math.sin(x / 35f);

        return groundHeightAtX0 + (float)(wave1 + wave2);
    }

    /**
     * Creates a list of terrain blocks within a given horizontal range.
     * @param minX The starting x-coordinate.
     * @param maxX The ending x-coordinate.
     * @return A list of Block objects representing the terrain.
     */
    public List<Block> createInRange(int minX, int maxX) {
        List<Block> blocks = new ArrayList<>();
        minX = (int) (Math.floor((double) minX / Block.SIZE) * Block.SIZE);
        maxX = (int) (Math.ceil((double) maxX / Block.SIZE) * Block.SIZE);

        for (int x = minX; x < maxX; x += Block.SIZE) {
            float groundHeight = (float) (Math.floor(groundHeightAt(x) / Block.SIZE) * Block.SIZE);
            for (int i = 0; i < TERRAIN_DEPTH; i++) {
                Block block = new Block(new Vector2(x, groundHeight + i * Block.SIZE),
                        new RectangleRenderable(ColorSupplier.approximateColor(BASE_GROUND_COLOR)));
                blocks.add(block);
            }
        }
        return blocks;
    }
}