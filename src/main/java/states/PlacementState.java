package states;

import com.jme3.app.Application;
import com.jme3.app.state.AbstractAppState;
import com.jme3.app.state.AppStateManager;
import com.jme3.collision.CollisionResult;
import com.jme3.collision.CollisionResults;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.math.FastMath;
import com.jme3.math.Ray;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.simsilica.lemur.GuiGlobals;
import org.data.Buildings;
import org.data.Main;

/**
 * <h1>PlacementState</h1>
 * The {@code PlacementState} class handles the interactive logic for positioning
 * buildings within the 3D environment. It serves as a transient state between
 * the {@link BuildState} and the final placement in the world.
 * <p><b>Core Mechanics:</b></p>
 * <ul>
 * <li><b>Ray Casting:</b> Projects a ray from the camera through the mouse cursor to determine
 * intersection points on the "Floor" geometry.</li>
 * <li><b>Transformation:</b> Updates the spatial's translation in real-time to follow the cursor
 * while maintaining correct vertical alignment.</li>
 * <li><b>Input Handling:</b> Manages rotation (Q/E), confirmation (Left Click), and cancellation (Tab).</li>
 * <li><b>Material Integrity:</b> Clones materials to ensure that individual instances do not
 * share state-based visual properties.</li>
 * </ul>
 *
 * @author Alex Silverman
 * @version 1.0
 * @see GameState
 * @see org.data.Buildings#placeOnFloor(Spatial)
 */
public class PlacementState extends AbstractAppState implements ActionListener {

    /** The actual building model being moved by the user. */
    private final Spatial buildingToPlace;

    /** Flag used to prevent automatic cleanup if the building was confirmed. */
    private boolean placedSuccessfully = false;

    /** Cached vertical offset to ensure the building sits on top of the ground. */
    private float buildingHalfHeight = 0f;

    private Node rootNode;
    private Camera cam;
    private InputManager inputManager;
    private Main app;

    /** The inventory identifier for the building type. */
    private String key;

    /** Reference to the ground geometry used for collision detection. */
    private Spatial ground;

    /**
     * Constructs a new PlacementState for a specific building.
     * @param building The blueprint spatial selected from the menu.
     * @param key The unique identifier for this building type.
     */
    public PlacementState(Spatial building, String key) {
        this.buildingToPlace = building.clone();
        this.key = key;
    }

    /**
     * Initializes the placement mode. Prepares the building model, configures the
     * cursor, and maps input triggers for placement and rotation.
     */
    @Override
    public void initialize(AppStateManager stateManager, Application app) {
        super.initialize(stateManager, app);
        this.app = (Main) app;
        rootNode = this.app.getRootNode();
        cam = this.app.getCamera();
        inputManager = this.app.getInputManager();

        ground = rootNode.getChild("Floor");

        // Reset building properties for a fresh placement
        buildingToPlace.setLocalScale(1f);
        buildingToPlace.setLocalRotation(com.jme3.math.Quaternion.IDENTITY);
        buildingToPlace.setLocalTranslation(0, 0, 0);

        // Calculate initial vertical alignment
        Buildings.placeOnFloor(buildingToPlace);
        buildingHalfHeight = buildingToPlace.getLocalTranslation().y;

        rootNode.attachChild(buildingToPlace);
        cloneMaterialForPlacement(buildingToPlace);

        // Map inputs
        inputManager.addMapping("Place", new MouseButtonTrigger(MouseInput.BUTTON_LEFT));
        inputManager.addMapping("Cancel", new KeyTrigger(KeyInput.KEY_TAB));
        inputManager.addMapping("Rotate Left", new KeyTrigger(KeyInput.KEY_Q));
        inputManager.addMapping("Rotate Right", new KeyTrigger(KeyInput.KEY_E));
        inputManager.addListener(this, "Place", "Cancel", "Rotate Left", "Rotate Right");

        // Configure environment interaction
        this.app.getFlyByCamera().setEnabled(false);
        inputManager.setCursorVisible(true);
        GuiGlobals.getInstance().setCursorEventsEnabled(false);
    }

    /**
     * Per-frame update logic. Executes a ray cast from the viewport to the floor
     * to update the building's position in 3D space.
     * @param tpf Time per frame.
     */
    @Override
    public void update(float tpf) {
        Vector2f click2d = inputManager.getCursorPosition();

        // Convert 2D screen coordinates to 3D world vectors
        Vector3f origin = cam.getWorldCoordinates(click2d, 0f).clone();
        Vector3f direction = cam.getWorldCoordinates(click2d, 1f).subtractLocal(origin).normalizeLocal();

        Ray ray = new Ray(origin, direction);
        CollisionResults results = new CollisionResults();

        if(ground != null) {
            ground.collideWith(ray, results);
        }

        // If the cursor is over the floor, update building location
        if (results.size() > 0) {
            CollisionResult closest = results.getClosestCollision();
            Vector3f intersectionPoint = closest.getContactPoint();

            buildingToPlace.setLocalTranslation(
                    intersectionPoint.x,
                    buildingHalfHeight,
                    intersectionPoint.z
            );
        }
    }

    /**
     * Handles discrete input actions such as clicks and key presses.
     */
    @Override
    public void onAction(String name, boolean isPressed, float tpf) {
        if (!isPressed) return;

        switch (name) {
            case "Place":
                finalizePlacement();
                break;
            case "Cancel":
                cancelPlacement();
                break;
            case "Rotate Left":
                buildingToPlace.rotate(0, FastMath.DEG_TO_RAD * -90, 0);
                break;
            case "Rotate Right":
                buildingToPlace.rotate(0, FastMath.DEG_TO_RAD * 90, 0);
                break;
        }
    }

    /**
     * Confirms the building position, decrements the player inventory,
     * and adds the building to the global undo stack.
     */
    private void finalizePlacement() {
        placedSuccessfully = true;
        app.decrementInventory(key);
        app.place(buildingToPlace, key);
    }

    /**
     * Aborts the placement process and returns the user to the build menu.
     */
    private void cancelPlacement() {
        buildingToPlace.removeFromParent();
        app.build();
    }

    /**
     * Cleans up input mappings, restores cursor events, and removes the
     * ghost building from the scene if placement was not finalized.
     */
    @Override
    public void cleanup() {
        super.cleanup();

        inputManager.removeListener(this);
        inputManager.deleteMapping("Place");
        inputManager.deleteMapping("Cancel");
        inputManager.deleteMapping("Rotate Right");
        inputManager.deleteMapping("Rotate Left");

        if (GuiGlobals.getInstance() != null) {
            GuiGlobals.getInstance().setCursorEventsEnabled(true);
        }

        if (!placedSuccessfully && buildingToPlace.getParent() == rootNode) {
            buildingToPlace.removeFromParent();
        }
    }

    /**
     * Recursively clones materials for the given spatial.
     * This prevents material sharing between the placement "ghost"
     * and existing world objects.
     * @param spatial The spatial whose materials should be cloned.
     */
    private void cloneMaterialForPlacement(Spatial spatial) {
        if (spatial instanceof Geometry) {
            Geometry geo = (Geometry) spatial;
            if (geo.getMaterial() != null) {
                geo.setMaterial(geo.getMaterial().clone());
            }
        } else if (spatial instanceof Node) {
            Node node = (Node) spatial;
            for (Spatial child : node.getChildren()) {
                cloneMaterialForPlacement(child);
            }
        }
    }
}