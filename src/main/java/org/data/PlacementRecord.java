package org.data;

/**
 * <h1>PlacementRecord</h1>
 * A lightweight data container used to track building instances for the
 * <b>Undo System</b>.
 * * <p>Each {@code PlacementRecord} acts as a "snapshot" of a successful placement
 * operation. When stored in an {@link ArrayStack}, these records allow the
 * application to revert changes in <b>Last-In-First-Out (LIFO)</b> order.</p>
 * <p><b>Technical Role:</b></p>
 * <ul>
 * <li><b>Spatial:</b> Keeps a reference to the actual 3D object in the scene graph so it can be removed.</li>
 * <li><b>Key:</b> Stores the inventory ID so the building can be returned to the player's stock.</li>
 * </ul>
 *
 * @author Alex Silverman
 * @version 1.0
 * @see ArrayStack
 * @see Main#undoLastPlacement()
 */
public class PlacementRecord {

    /** The physical 3D representation of the building.
     * This is used to call {@code spatial.removeFromParent()} during an undo operation.
     */
    public final com.jme3.scene.Spatial spatial;

    /** The unique inventory identifier (e.g., "r1c1").
     * This is used to increment the building count in the {@code HashMap} during an undo operation.
     */
    public final String key;

    /**
     * Constructs a new record for a building placement.
     * @param s   The {@link com.jme3.scene.Spatial} building instance placed in the world.
     * @param key The {@link String} identifier used to track this building type in the inventory.
     */
    public PlacementRecord(com.jme3.scene.Spatial s, String key) {
        this.spatial = s;
        this.key = key;
    }
}