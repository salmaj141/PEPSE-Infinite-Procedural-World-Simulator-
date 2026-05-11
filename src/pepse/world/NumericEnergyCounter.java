package pepse.world;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;

import java.awt.Color;
import java.util.function.Supplier;

/**
 * A UI element that displays a numeric value, such as an energy counter.
 * It updates its value every frame by polling a supplier.
 */
public class NumericEnergyCounter extends GameObject {
    private final Supplier<Float> energySupplier;
    private final TextRenderable textRenderable;

    /**
     * Constructs a new NumericEnergyCounter instance.
     * @param topLeftCorner The position of the top-left corner of the counter.
     * @param dimensions The dimensions of the counter text object.
     * @param energySupplier A supplier function that provides the current energy value.
     */
    public NumericEnergyCounter(Vector2 topLeftCorner,
                                Vector2 dimensions,
                                Supplier<Float> energySupplier) {
        super(topLeftCorner, dimensions, null);
        this.energySupplier = energySupplier;
        this.textRenderable = new TextRenderable("", "Arial", false, false);
        this.textRenderable.setColor(Color.BLACK);
        renderer().setRenderable(this.textRenderable);

        // Ensure the counter stays on screen even when the camera moves
        setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
    }

    /**
     * Called once per frame to update the displayed text with the current energy value.
     * @param deltaTime The time elapsed, in seconds, since the last frame.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        // Update the displayed text with the current energy value
        float currentEnergy = energySupplier.get();
        textRenderable.setString(String.format("Energy: %.0f%%", currentEnergy));
    }
}