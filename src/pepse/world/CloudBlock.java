package pepse.world;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.util.Random;


/**
 * Represents a single block (or "puff") within a cloud.
 * Each block moves horizontally across the screen and can generate rain.
 */
public class CloudBlock extends GameObject {
    private static final float CYCLE_LENGTH = 60f; // Slower, more natural cloud speed
    private static final int RAIN_DROPS_ON_JUMP = 3; // Rain drops per block

    private final GameObjectCollection gameObjects;
    private final Random random = new Random();

    /**
     * Constructs a CloudBlock.
     * @param topLeftCorner The top-left position of the block.
     * @param dimensions The size of the block.
     * @param renderable The visual representation of the block.
     * @param windowDimensions The size of the game window, to determine movement range.
     * @param gameObjects The game's object collection, used to add raindrops.
     */
    public CloudBlock(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable,
                      Vector2 windowDimensions, GameObjectCollection gameObjects) {
        super(topLeftCorner, dimensions, renderable);
        this.gameObjects = gameObjects;
        setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        startHorizontalMovement(windowDimensions);
    }

    private void startHorizontalMovement(Vector2 windowDimensions) {


        Float startX = getTopLeftCorner().x();
        Float endX = windowDimensions.x() -150;
        new Transition<>(
                this,
                x -> setTopLeftCorner(new Vector2(x, getTopLeftCorner().y())),
                startX, // Start off-screen
                endX,
                Transition.LINEAR_INTERPOLATOR_FLOAT,
                CYCLE_LENGTH,
                Transition.TransitionType.TRANSITION_LOOP,
                null
        );
    }

    /**
     * Creates a burst of raindrops from this part of the cloud.
     */
    public void makeItRain() {
        for (int i = 0; i < RAIN_DROPS_ON_JUMP; i++) {
            Vector2 dropPosition = getCenter().add(new Vector2(random.nextInt(20) - 10, 10));
            RainDrop drop = new RainDrop(dropPosition, new Vector2(2, 10), 100f, gameObjects);
            gameObjects.addGameObject(drop, Layer.FOREGROUND);
        }
    }
}