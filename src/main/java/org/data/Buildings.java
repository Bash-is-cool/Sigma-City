package org.data;

import com.jme3.asset.AssetManager;
import com.jme3.bounding.BoundingBox;
import com.jme3.math.Vector3f;
import com.jme3.scene.Spatial;

/**
 * The {@code Buildings} class is responsible for loading, managing, and
 * pre-configuring all building assets used in the application.
 * <p>
 * It provides static references to {@link Spatial} objects representing
 * various building models arranged in a row-column grid format.
 * </p>
 */
public class Buildings {

    /** The asset manager used to load 3D models from the assets folder. */
    AssetManager assetManager;

    // --- Row 1 Buildings ---
    public static Spatial r1c1;
    public static Spatial r1c2;
    public static Spatial r1c3;
    public static Spatial r1c4;

    // --- Row 2 Buildings ---
    public static Spatial r2c1;
    public static Spatial r2c2;
    public static Spatial r2c3;
    public static Spatial r2c4;

    // --- Row 3 Buildings ---
    public static Spatial r3c1;
    public static Spatial r3c2;
    public static Spatial r3c3;
    public static Spatial r3c4;

    // --- Row 4 Buildings ---
    public static Spatial r4c1;
    public static Spatial r4c2;
    public static Spatial r4c3;
    public static Spatial r4c4;

    // --- Row 5 Buildings ---
    public static Spatial r5c1;
    public static Spatial r5c2;
    public static Spatial r5c3;
    public static Spatial r5c4;

    /**
     * Constructs a new {@code Buildings} instance and initializes all static building assets.
     * Each model is loaded from the "Buildings/" directory and processed via
     * {@link #placeOnFloor(Spatial)} to ensure correct vertical alignment.
     *
     * @param am the {@link AssetManager} provided by the application
     */
    public Buildings(AssetManager am) {
        assetManager = am;

        // Load Row 1
        r1c1 = assetManager.loadModel("Buildings/r1c1.j3o");
        r1c2 = assetManager.loadModel("Buildings/r1c2.j3o");
        r1c3 = assetManager.loadModel("Buildings/r1c3.j3o");
        r1c4 = assetManager.loadModel("Buildings/r1c4.j3o");

        // Load Row 2
        r2c1 = assetManager.loadModel("Buildings/r2c1.j3o");
        r2c2 = assetManager.loadModel("Buildings/r2c2.j3o");
        r2c3 = assetManager.loadModel("Buildings/r2c3.j3o");
        r2c4 = assetManager.loadModel("Buildings/r2c4.j3o");

        // Load Row 3
        r3c1 = assetManager.loadModel("Buildings/r3c1.j3o");
        r3c2 = assetManager.loadModel("Buildings/r3c2.j3o");
        r3c3 = assetManager.loadModel("Buildings/r3c3.j3o");
        r3c4 = assetManager.loadModel("Buildings/r3c4.j3o");

        // Load Row 4
        r4c1 = assetManager.loadModel("Buildings/r4c1.j3o");
        r4c2 = assetManager.loadModel("Buildings/r4c2.j3o");
        r4c3 = assetManager.loadModel("Buildings/r4c3.j3o");
        r4c4 = assetManager.loadModel("Buildings/r4c4.j3o");

        // Load Row 5
        r5c1 = assetManager.loadModel("Buildings/r5c1.j3o");
        r5c2 = assetManager.loadModel("Buildings/r5c2.j3o");
        r5c3 = assetManager.loadModel("Buildings/r5c3.j3o");
        r5c4 = assetManager.loadModel("Buildings/r5c4.j3o");

        // Run alignment on all loaded models
        placeOnFloor(r1c1);
        placeOnFloor(r1c2);
        placeOnFloor(r1c3);
        placeOnFloor(r1c4);
        placeOnFloor(r2c1);
        placeOnFloor(r2c2);
        placeOnFloor(r2c3);
        placeOnFloor(r2c4);
        placeOnFloor(r3c1);
        placeOnFloor(r3c2);
        placeOnFloor(r3c3);
        placeOnFloor(r3c4);
        placeOnFloor(r4c1);
        placeOnFloor(r4c2);
        placeOnFloor(r4c3);
        placeOnFloor(r4c4);
        placeOnFloor(r5c1);
        placeOnFloor(r5c2);
        placeOnFloor(r5c3);
        placeOnFloor(r5c4);
    }

    /**
     * Utility method that adjusts a Spatial's local translation so that its
     * bottom-most point is aligned with the Y=0 plane (the floor).
     * <p>
     * This method calculates the {@link BoundingBox} of the object and applies
     * a vertical offset based on the box's extent and center.
     * </p>
     *
     * @param s the {@link Spatial} object to be aligned on the floor
     */
    public static void placeOnFloor(Spatial s) {
        s.updateModelBound();
        BoundingBox bb = (BoundingBox) s.getWorldBound();

        Vector3f extent = new Vector3f();
        Vector3f center = new Vector3f();

        bb.getExtent(extent);
        bb.getCenter(center);

        // Calculate the bottom point of the bounding box
        float minY = center.y - extent.y;

        // Calculate the necessary offset to bring minY to 0
        float offset = -minY;

        // Set the translation so the model bottom is exactly at y=0
        s.setLocalTranslation(0, offset, 0);
    }
}