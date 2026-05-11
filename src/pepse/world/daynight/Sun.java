package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;

import java.awt.Color;

/**
 * Creates and manages the sun, including its circular movement across the sky.
 */
public class Sun {
    /**
     * Creates a GameObject representing the sun, with a transition for movement.
     * @param windowDimensions The dimensions of the game window.
     * @param cycleLength The time in seconds for the sun to complete one revolution.
     * @return A configured GameObject representing the sun.
     */
    public static GameObject create(Vector2 windowDimensions, float cycleLength) {
        GameObject sun = new GameObject(
                Vector2.ZERO,
                new Vector2(100, 100),
                new OvalRenderable(Color.YELLOW));
        sun.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        sun.setTag("sun");

        Vector2 cycleCenter = new Vector2(windowDimensions.x() / 2, windowDimensions.y() * 2 / 3);
        Vector2 initialSunPos = new Vector2(windowDimensions.x() / 2, windowDimensions.y() / 4);
        sun.setCenter(initialSunPos);

        new Transition<>(
                sun,
                (Float angle) -> sun.setCenter(
                        initialSunPos.subtract(cycleCenter).rotated(angle).add(cycleCenter)),
                0f,
                360f,
                Transition.LINEAR_INTERPOLATOR_FLOAT,
                cycleLength,
                Transition.TransitionType.TRANSITION_LOOP,
                null);

        return sun;
    }
}