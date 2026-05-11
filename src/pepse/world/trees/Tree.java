package pepse.world.trees;

import danogl.GameObject;
import danogl.components.ScheduledTask;
import danogl.components.Transition;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;
import pepse.util.ColorSupplier;
import pepse.world.Avatar;
import pepse.world.Block;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Responsible for creating a single tree, including its trunk, leaves, and fruits.
 * This class also manages the animations for the leaves.
 */
public class Tree {
    private static final Color TRUNK_COLOR = new Color(100, 50, 20);
    private static final Color LEAF_COLOR = new Color(50, 200, 30);
    private static final float LEAF_SPAWN_CHANCE = 0.6f;
    private static final float FRUIT_SPAWN_CHANCE = 0.25f;

    /**
     * Creates all the GameObject components that form a single tree at a specific location.
     * @param x The x-coordinate of the tree's base.
     * @param groundHeight The ground height at the specified x-coordinate.
     * @param avatar A reference to the avatar, which is passed to the fruits for interaction.
     * @return A list containing all GameObjects of the created tree.
     */
    public List<GameObject> create(float x, float groundHeight, Avatar avatar) {
        Random random = new Random(Objects.hash(x, groundHeight));
        List<GameObject> treeParts = new ArrayList<>();
        int trunkHeight = 4 + (int)(Math.random() * 3); // between 4 and 6 blocks

        for (int i = 0; i < trunkHeight; i++) {
            Block trunkBlock = new Block(new Vector2(x, groundHeight - (i + 1) * Block.SIZE),
                    new RectangleRenderable(ColorSupplier.approximateColor(TRUNK_COLOR)));
            trunkBlock.setTag("trunk");
            treeParts.add(trunkBlock);
        }

        float canopyTopY = groundHeight - trunkHeight * Block.SIZE;
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                if (random.nextFloat() < LEAF_SPAWN_CHANCE) {
                    Vector2 leafPos = new Vector2(x + i * Block.SIZE, canopyTopY + j * Block.SIZE);
                    GameObject leaf = new GameObject(leafPos, Vector2.ONES.mult(Block.SIZE),
                            new RectangleRenderable(ColorSupplier.approximateColor(LEAF_COLOR)));
                    leaf.setTag("leaf");
                    animateLeaf(leaf, random);
                    treeParts.add(leaf);

                    if (random.nextFloat() < FRUIT_SPAWN_CHANCE) {
                        treeParts.add(new Fruit(leafPos, avatar));
                    }
                }
            }
        }
        return treeParts;
    }

    /**
     * Applies swaying animations to a single leaf with a random delay.
     * @param leaf The leaf GameObject to be animated.
     * @param random The Random instance to use for the animation delay.
     */
    private void animateLeaf(GameObject leaf, Random random) {
        new ScheduledTask(leaf, random.nextFloat(), false,
                () -> {
                    new Transition<>(
                            leaf,
                            leaf.renderer()::setRenderableAngle,
                            -5f,
                            5f,
                            Transition.CUBIC_INTERPOLATOR_FLOAT,
                            1.5f,
                            Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                            null);

                    new Transition<>(
                            leaf,
                            (size) -> leaf.setDimensions(new Vector2(size, size)),
                            (float)Block.SIZE,
                            (float)Block.SIZE - 3,
                            Transition.CUBIC_INTERPOLATOR_FLOAT,
                            2f,
                            Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                            null);
                }
        );
    }
}