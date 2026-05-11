package pepse.world.trees;

import danogl.GameObject;
import pepse.world.Avatar;
import pepse.world.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

/**
 * Manages the creation and placement of all vegetation (trees and fruits) in the game world.
 * This class determines where and if trees should be planted.
 */
public class Flora {
    private final Function<Float, Float> groundHeightAt;
    private final Avatar avatar;

    /**
     * Constructs a Flora instance.
     * @param groundHeightAt A function that returns the ground height at a given x-coordinate.
     * @param avatar A reference to the game's avatar, needed for fruit creation.
     */
    public Flora(Function<Float, Float> groundHeightAt, Avatar avatar) {
        this.groundHeightAt = groundHeightAt;
        this.avatar = avatar;
    }

    /**
     * Creates trees and their associated fruits within a specified horizontal range.
     * @param minX The minimum x-coordinate of the range.
     * @param maxX The maximum x-coordinate of the range.
     * @return A list of all created GameObjects for the vegetation.
     */
    public List<GameObject> createInRange(int minX, int maxX) {
        List<GameObject> floraObjects = new ArrayList<>();
        for (int x = minX; x < maxX; x += Block.SIZE * 5) {
            if (new Random().nextFloat() < 0.2) {
                float groundHeight = groundHeightAt.apply((float) x);
                Tree tree = new Tree();
                floraObjects.addAll(tree.create(x, groundHeight, avatar));
            }
        }
        return floraObjects;
    }
}