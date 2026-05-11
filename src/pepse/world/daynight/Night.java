package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;

import java.awt.Color;

/**
 * Creates and manages the visual effect of night by fading a black overlay.
 */
public class Night {
    private static final Float MIDNIGHT_OPACITY = 0.5f;

    /**
     * Creates a GameObject that simulates the darkness of night.
     * Its opacity cycles to create a day-night effect.
     * @param windowDimensions The dimensions of the game window.
     * @param cycleLength The total time in seconds for a full day-night cycle.
     * @return A configured GameObject representing the night overlay.
     */
    public static GameObject create(Vector2 windowDimensions, float cycleLength) {
        GameObject night = new GameObject(
                Vector2.ZERO,
                windowDimensions,
                new RectangleRenderable(Color.BLACK));
        night.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        night.setTag("night");

        new Transition<>(
                night,
                night.renderer()::setOpaqueness,
                0f,
                MIDNIGHT_OPACITY,
                Transition.CUBIC_INTERPOLATOR_FLOAT,
                cycleLength / 2,
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                null);

        return night;
    }
}