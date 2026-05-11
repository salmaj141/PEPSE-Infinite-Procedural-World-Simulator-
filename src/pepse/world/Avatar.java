package pepse.world;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.ImageReader;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.AnimationRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the player-controlled character in the game.
 * This class manages the avatar's movement, physics, energy mechanics,
 * and state-based animations.
 */
public class Avatar extends GameObject {
    private static final float MOVE_SPEED = 200;
    private static final float GRAVITY = 500;
    private static final float JUMP_SPEED = -450f;
    private static final float MAX_ENERGY = 100f;
    private static final float JUMP_ENERGY_COST = 10f;
    private static final float RUN_ENERGY_COST_PER_SEC = 10f;
    private static final float IDLE_ENERGY_GAIN_PER_SEC = 20f;

    private final UserInputListener inputListener;
    private float currentEnergy;
    private boolean isJumping = false;

    private final AnimationRenderable idleAnimation;
    private final AnimationRenderable runAnimation;
    private final AnimationRenderable jumpAnimation;

    private final List<Runnable> jumpObservers = new ArrayList<>();

    /**
     * Constructs a new Avatar instance.
     * @param topLeftCorner The initial position of the avatar in the game world.
     * @param inputListener The input listener for handling keyboard events.
     * @param imageReader The image reader used to load the animation assets.
     */
    public Avatar(Vector2 topLeftCorner,
                  UserInputListener inputListener,
                  ImageReader imageReader) {
        super(topLeftCorner, Vector2.ONES.mult(50), null);
        this.inputListener = inputListener;
        this.currentEnergy = MAX_ENERGY;

        physics().setMass(50);
        transform().setAccelerationY(GRAVITY);
        physics().preventIntersectionsFromDirection(Vector2.ZERO);

        this.idleAnimation = new AnimationRenderable(
                new String[]{"assets/idle_0.png",
                        "assets/idle_1.png",
                        "assets/idle_2.png",
                        "assets/idle_3.png"},
                imageReader, true, 0.25);
        this.runAnimation = new AnimationRenderable(
                new String[]{"assets/run_0.png",
                        "assets/run_1.png",
                        "assets/run_2.png",
                        "assets/run_3.png",
                        "assets/run_4.png",
                        "assets/run_5.png"},
                imageReader, true, 0.1);
        this.jumpAnimation = new AnimationRenderable(
                new String[]{"assets/jump_0.png",
                        "assets/jump_1.png",
                        "assets/jump_2.png",
                        "assets/jump_3.png"},
                imageReader, true, 0.2);

        renderer().setRenderable(idleAnimation);
    }

    /**
     * Called by the engine on collision. Used here to ensure smooth interaction with the ground.
     * @param other The other GameObject involved in the collision.
     * @param collision Information about the collision.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        if (other.getTag().equals(Block.GROUND_TAG)) {
            transform().setVelocityY(0);
        }
    }

    /**
     * Called once per frame. Handles user input, updates energy, and sets the current animation.
     * @param deltaTime The time elapsed, in seconds, since the last frame.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);

        if (getVelocity().y() == 0) {
            isJumping = false;
        }

        float xVel = 0;
        boolean isRunning = false;
        if (inputListener.isKeyPressed(KeyEvent.VK_LEFT) &&
                !inputListener.isKeyPressed(KeyEvent.VK_RIGHT)) {
            if (currentEnergy >= RUN_ENERGY_COST_PER_SEC * deltaTime) {
                xVel -= MOVE_SPEED;
                isRunning = true;
                renderer().setIsFlippedHorizontally(true);
            }
        }
        if (inputListener.isKeyPressed(KeyEvent.VK_RIGHT) &&
                !inputListener.isKeyPressed(KeyEvent.VK_LEFT)) {
            if (currentEnergy >= RUN_ENERGY_COST_PER_SEC * deltaTime) {
                xVel += MOVE_SPEED;
                isRunning = true;
                renderer().setIsFlippedHorizontally(false);
            }
        }
        transform().setVelocityX(xVel);

        if (!isJumping && inputListener.isKeyPressed(KeyEvent.VK_SPACE) &&
                currentEnergy >= JUMP_ENERGY_COST) {
            handleJump();
        }

        if (isRunning) {
            currentEnergy -= RUN_ENERGY_COST_PER_SEC * deltaTime;
            setAnimation(runAnimation);
        } else if (!isJumping) {
            currentEnergy = Math.min(currentEnergy + IDLE_ENERGY_GAIN_PER_SEC, MAX_ENERGY);
            setAnimation(idleAnimation);
        }
    }

    private void handleJump() {
        isJumping = true;
        currentEnergy -= JUMP_ENERGY_COST;
        transform().setVelocityY(JUMP_SPEED);
        setAnimation(jumpAnimation);
        for (Runnable observer : jumpObservers) {
            observer.run();
        }
    }

    private void setAnimation(Renderable animation) {
        if (renderer().getRenderable() != animation) {
            renderer().setRenderable(animation);
        }
    }

    /**
     * Increases the avatar's energy by a given amount, up to the maximum.
     * @param amount The amount of energy to add.
     */
    public void addEnergy(float amount) {
        currentEnergy = Math.min(currentEnergy + amount, MAX_ENERGY);
    }

    /**
     * Returns the avatar's current energy level.
     * @return The current energy, from 0 to 100.
     */
    public float getEnergy() {
        return currentEnergy;
    }

    /**
     * Allows other objects to register as observers for the jump event.
     * @param observer The Runnable to be executed when the avatar jumps.
     */
    public void addJumpObserver(Runnable observer) {
        jumpObservers.add(observer);
    }
}