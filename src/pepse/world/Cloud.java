
package pepse.world;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.gui.rendering.OvalRenderable;
import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.util.ColorSupplier;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates a cloud composed of smaller circular blocks based on a fixed pattern.
 */
public class Cloud {
    private static final Color BASE_CLOUD_COLOR = new Color(255, 255, 255);
    private static final int BLOCK_SIZE = 30;

    private static final List<List<Integer>> CLOUD_PATTERN = List.of(
            List.of(0, 0, 1, 1, 1, 0, 0),
            List.of(0, 1, 1, 1, 1, 1, 0),
            List.of(1, 1, 1, 1, 1, 1, 1),
            List.of(0, 1, 1, 1, 1, 1, 0),
            List.of(0, 0, 1, 1, 1, 0, 0)
    );

    /**
     * Creates a list of GameObjects that together form a single puffy cloud.
     * @param topLeftCorner The position for the top-left corner of the cloud formation.
     * @param windowDimensions The dimensions of the game window.
     * @param gameObjects The collection of all game objects, used to add raindrops.
     * @return A list of CloudBlock objects.
     */
    public static List<CloudBlock> create(Vector2 topLeftCorner, Vector2 windowDimensions,
                                          GameObjectCollection gameObjects) {
        List<CloudBlock> cloudBlocks = new ArrayList<>();
        for (int row = 0; row < CLOUD_PATTERN.size(); row++) {
            for (int col = 0; col < CLOUD_PATTERN.get(row).size(); col++) {
                if (CLOUD_PATTERN.get(row).get(col) == 1) {
                    // Each block is an OvalRenderable for a soft, puffy look
                    Renderable renderable = new RectangleRenderable(
                            ColorSupplier.approximateMonoColor(BASE_CLOUD_COLOR));

                    Vector2 blockPos = topLeftCorner.add(
                            new Vector2(col * BLOCK_SIZE, row * BLOCK_SIZE));

                    CloudBlock block = new CloudBlock(
                            blockPos,
                            new Vector2(BLOCK_SIZE, BLOCK_SIZE),
                            renderable,
                            windowDimensions,
                            gameObjects);
                    cloudBlocks.add(block);
                }
            }
        }
        return cloudBlocks;
    }

}