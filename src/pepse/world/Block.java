package pepse.world;

import danogl.GameObject;
import danogl.components.GameObjectPhysics;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Represents a single, static, collidable block in the game world.
 * This class serves as the basic building unit for the terrain and tree trunks.
 */
public class Block extends GameObject {
    /**
     * The fixed size of a single block in pixels.
     */
    public static final int SIZE = 30;
    /**
     * The tag assigned to all ground-like blocks for collision detection.
     */
    public static final String GROUND_TAG = "ground";

    /**
     * Constructs a new Block instance.
     * @param topLeftCorner The position of the block's top-left corner in the game world.
     * @param renderable The visual representation of the block.
     */
    public Block(Vector2 topLeftCorner, Renderable renderable) {
        super(topLeftCorner, Vector2.ONES.mult(SIZE), renderable);
        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        physics().setMass(GameObjectPhysics.IMMOVABLE_MASS);
        setTag(GROUND_TAG);
    }
}