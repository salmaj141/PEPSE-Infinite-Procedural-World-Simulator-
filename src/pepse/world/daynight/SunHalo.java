package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;

import java.awt.Color;

/**
 * Creates a halo effect that follows a given GameObject (typically the sun).
 */
public class SunHalo {
    private static final Color HALO_COLOR = new Color(255, 255, 0, 20);

    /**
     * Creates a halo GameObject that is attached to another GameObject.
     * @param sun The GameObject for the halo to follow.
     * @return A configured GameObject representing the sun's halo.
     */
    public static GameObject create(GameObject sun) {
        GameObject sunHalo = new GameObject(
                Vector2.ZERO,
                new Vector2(250, 250),
                new OvalRenderable(HALO_COLOR));
        sunHalo.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        sunHalo.setTag("sunHalo");

        sunHalo.addComponent(deltaTime -> sunHalo.setCenter(sun.getCenter()));

        return sunHalo;
    }
}