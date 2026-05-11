package pepse.world.trees;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.components.ScheduledTask;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;
import pepse.world.Avatar;

import java.awt.Color;

/**
 * Represents a collectible fruit that provides energy to the avatar and respawns after a delay.
 */
public class Fruit extends GameObject {
    private static final float ENERGY_BOOST = 10f;
    private static final float RESPAWN_TIME = 30f;
    private static final Vector2 FRUIT_SIZE = new Vector2(20, 20);
    private static final Color FRUIT_COLOR = new Color(200, 0, 0);

    private final Avatar avatar;
    private boolean isEaten = false;

    /**
     * Constructs a new Fruit object.
     * @param topLeftCorner The position where the fruit will be created.
     * @param avatar The avatar that can collect this fruit.
     */
    public Fruit(Vector2 topLeftCorner, Avatar avatar) {
        super(topLeftCorner, FRUIT_SIZE, new OvalRenderable(FRUIT_COLOR));
        this.avatar = avatar;
        setTag("fruit");
    }

    /**
     * Defines the fruit's behavior upon collision with the avatar.
     * @param other The other GameObject involved in the collision.
     * @param collision Information about the collision.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        if (isEaten) {
            return;
        }

        if (other.equals(avatar)) {
            isEaten = true;
            avatar.addEnergy(ENERGY_BOOST);
            renderer().setOpaqueness(0); // Make fruit invisible

            new ScheduledTask(
                    this,
                    RESPAWN_TIME,
                    false,
                    this::reappear
            );
        }
    }

    /**
     * Resets the fruit to be visible and collectible again after the respawn timer.
     */
    private void reappear() {
        this.isEaten = false;
        renderer().setOpaqueness(1);
    }
}