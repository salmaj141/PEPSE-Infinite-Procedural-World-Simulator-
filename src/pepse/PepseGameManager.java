

package pepse;

import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.gui.ImageReader;
import danogl.gui.SoundReader;
import danogl.gui.UserInputListener;
import danogl.gui.WindowController;
import danogl.gui.rendering.Camera;
import danogl.util.Vector2;
import pepse.world.*;
import pepse.world.daynight.Night;
import pepse.world.daynight.Sun;
import pepse.world.daynight.SunHalo;
import pepse.world.trees.Flora;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The main game manager class for the PEPSE simulation.
 * Manages the initialization of all game elements including the sky, day-night cycle,
 * terrain, flora, avatar, and UI. It also handles the core game logic for the
 * chunk-based infinite world generation.
 */
public class PepseGameManager extends GameManager {

    // --- Layer Definitions ---
    /** The layer for the static sky background. */
    private static final int SKY_LAYER = Layer.BACKGROUND;
    /** The layer for the moving cloud. */
    private static final int CLOUD_LAYER = Layer.BACKGROUND + 5;
    /** The layer for the sun. */
    private static final int SUN_LAYER = Layer.BACKGROUND + 10;
    /** The layer for the sun's halo effect. */
    private static final int SUN_HALO_LAYER = Layer.BACKGROUND + 11;
    /** The layer for solid ground blocks and tree trunks. */
    private static final int TERRAIN_LAYER = Layer.STATIC_OBJECTS;
    /** The layer for non-collidable leaves. */
    private static final int LEAF_LAYER = Layer.STATIC_OBJECTS + 2;
    /** The default layer for the avatar and collectible fruits. */
    private static final int AVATAR_LAYER = Layer.DEFAULT;
    /** The layer for the night overlay effect. */
    private static final int NIGHT_LAYER = Layer.FOREGROUND;
    /** The layer for UI elements like the energy counter. */
    private static final int UI_LAYER = Layer.UI;

    // --- Infinite World Constants ---
    /** The seed for procedural generation to ensure a reproducible world. */
    private static final int SEED = 42;
    /** The width of a single world chunk in pixels. */
    private static final int CHUNK_SIZE = Block.SIZE * 20;
    /** The number of chunks to render on each side of the avatar's current chunk. */
    private static final int RENDER_DISTANCE_IN_CHUNKS = 2;

    private Avatar avatar;
    private int currentAvatarChunk;
    private final Map<Integer, List<GameObject>> generatedChunks = new HashMap<>();

    /**
     * Called once at the beginning of the game. Initializes all game objects,
     * sets up the camera, and generates the initial state of the world.
     * @param imageReader      For loading images from disk.
     * @param soundReader      For loading sounds from disk.
     * @param inputListener    For reading user input.
     * @param windowController For controlling the game window.
     */
    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader,
                               UserInputListener inputListener, WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        Vector2 windowDimensions = windowController.getWindowDimensions();

        // Create static, screen-space objects
        GameObject sky = Sky.create(windowDimensions);
        gameObjects().addGameObject(sky, SKY_LAYER);

        // Day-night visual overlay
        GameObject night = Night.create(windowDimensions, 30f);
        gameObjects().addGameObject(night, NIGHT_LAYER);

        // Sun and halo
        GameObject sun = Sun.create(windowDimensions, 30f);
        gameObjects().addGameObject(sun, SUN_LAYER);
        GameObject sunHalo = SunHalo.create(sun);
        gameObjects().addGameObject(sunHalo, SUN_HALO_LAYER);

        // Create world generators and the avatar
        Terrain terrain = new Terrain(windowDimensions, SEED);
        this.avatar = new Avatar(Vector2.ZERO, inputListener, imageReader);
        Flora flora = new Flora(terrain::groundHeightAt, this.avatar);

        // Place avatar and set initial chunk position
        float initialAvatarX = windowDimensions.x() / 2f;
        avatar.setTopLeftCorner(new Vector2(initialAvatarX,
                terrain.groundHeightAt(initialAvatarX) - 100));
        gameObjects().addGameObject(avatar, AVATAR_LAYER);
        this.currentAvatarChunk = (int)Math.floor(initialAvatarX / CHUNK_SIZE);

        setCamera(new Camera(avatar, Vector2.ZERO, windowDimensions,
                windowController.getWindowDimensions()));

        // Generate the initial world chunks around the avatar
        for (int i = currentAvatarChunk - RENDER_DISTANCE_IN_CHUNKS;
             i <= currentAvatarChunk + RENDER_DISTANCE_IN_CHUNKS;
             i++) {
            generateChunk(i, terrain, flora);
        }

        // Create cloud and connect its rain function to the avatar's jump event
        List<CloudBlock> cloudBlocks = Cloud.create(new Vector2(100, 100),
                windowDimensions, gameObjects());
        for (CloudBlock block : cloudBlocks) {
            gameObjects().addGameObject(block, CLOUD_LAYER);
            avatar.addJumpObserver(block::makeItRain);
        }

        // Create UI and set layer collision rules
        NumericEnergyCounter energyCounter = new NumericEnergyCounter(
                new Vector2(20, 20),
                new Vector2(150, 30),
                avatar::getEnergy
        );
        gameObjects().addGameObject(energyCounter, UI_LAYER);
        gameObjects().layers().shouldLayersCollide(LEAF_LAYER, AVATAR_LAYER, false);
    }

    /**
     * Called once per frame. Checks the avatar's position to trigger world generation updates.
     * @param deltaTime The time elapsed, in seconds, since the last frame.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        int newAvatarChunk = (int)Math.floor(avatar.getCenter().x() / CHUNK_SIZE);
        if (newAvatarChunk != currentAvatarChunk) {
            updateWorldChunks(newAvatarChunk);
            currentAvatarChunk = newAvatarChunk;
        }
    }

    /**
     * Manages the "sliding window" of chunks by generating new chunks in front of the
     * avatar and removing old chunks that are too far away.
     * @param newCenterChunk The new chunk index the avatar has entered.
     */
    private void updateWorldChunks(int newCenterChunk) {
        int minChunk = newCenterChunk - RENDER_DISTANCE_IN_CHUNKS;
        int maxChunk = newCenterChunk + RENDER_DISTANCE_IN_CHUNKS;


        List<Integer> chunksToRemove = new ArrayList<>();
        for (Integer chunkIndex : generatedChunks.keySet()) {
            if (chunkIndex < minChunk || chunkIndex > maxChunk) {
                chunksToRemove.add(chunkIndex);
            }
        }
        chunksToRemove.forEach(this::removeChunk);
    }

    /**
     * Generates all game objects for a single chunk of the world.
     * @param chunkIndex The horizontal index of the chunk to generate.
     * @param terrain The terrain generator.
     * @param flora The flora generator.
     */
    private void generateChunk(int chunkIndex, Terrain terrain, Flora flora) {
        int minX = chunkIndex * CHUNK_SIZE;
        int maxX = minX + CHUNK_SIZE;
        List<GameObject> chunkObjects = new ArrayList<>();

        List<Block> terrainBlocks = terrain.createInRange(minX, maxX);
        chunkObjects.addAll(terrainBlocks);
        terrainBlocks.forEach(block -> gameObjects().addGameObject(block, TERRAIN_LAYER));

        List<GameObject> floraObjects = flora.createInRange(minX, maxX);
        chunkObjects.addAll(floraObjects);
        for (GameObject obj : floraObjects) {
            switch (obj.getTag()) {
                case "leaf":
                    gameObjects().addGameObject(obj, LEAF_LAYER);
                    break;
                case "trunk":
                    gameObjects().addGameObject(obj, TERRAIN_LAYER);
                    break;
                case "fruit":
                    gameObjects().addGameObject(obj, Layer.DEFAULT);
                    break;
            }
        }
        generatedChunks.put(chunkIndex, chunkObjects);
    }

    /**
     * Removes all objects within a given chunk from the game.
     * @param chunkIndex Index of the chunk to remove.
     */
    private void removeChunk(int chunkIndex) {
        if (generatedChunks.containsKey(chunkIndex)) {
            generatedChunks.get(chunkIndex).forEach(obj -> {
                int layer;
                switch (obj.getTag()) {
                    case "leaf": layer = LEAF_LAYER; break;
                    case "fruit": layer = AVATAR_LAYER; break;
                    default: layer = TERRAIN_LAYER;
                }
                gameObjects().removeGameObject(obj, layer);
            });
            generatedChunks.remove(chunkIndex);
        }
    }

    /**
     * The main entry point for the application.
     * @param args Command-line arguments (not used).
     */
    public static void main(String[] args) {
        new PepseGameManager().run();
    }
}