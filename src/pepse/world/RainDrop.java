package pepse.world;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;
import danogl.components.CoordinateSpace;

import java.awt.*;

/**
 * Represents a falling rain drop in the game world.
 * The drop falls vertically at a constant speed and is removed once it leaves the screen.
 */
public class RainDrop extends GameObject {

    /** Reference to the global game object collection to allow removing this drop. */
    private final GameObjectCollection gameObjects;

    /** Vertical position threshold after which the drop will be removed from the game. */
    private static final float MAX_Y = 1000f;

    /**
     * Constructs a RainDrop object with the specified position, size, speed, and gameObjects.
     *
     * @param topLeftCorner The initial position of the drop.
     * @param dimensions    The width and height of the drop.
     * @param speed         Vertical falling speed in pixels per second.
     * @param gameObjects   Reference to the game’s object collection to remove the drop later.
     */
    public RainDrop(Vector2 topLeftCorner,
                    Vector2 dimensions,
                    float speed,
                    GameObjectCollection gameObjects) {
        super(topLeftCorner, dimensions,
                new RectangleRenderable(new Color(100, 100, 255)));
        this.gameObjects = gameObjects;
        this.transform().setVelocityY(speed);

        setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);

    }

    /**
     * Called once per frame. Moves the drop and removes it from the game when it exits the screen.
     *
     * @param deltaTime Time elapsed since the last frame, in seconds.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (getTopLeftCorner().y() > MAX_Y) {
            gameObjects.removeGameObject(this);
        }
    }
}