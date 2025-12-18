package states;

import com.jme3.app.Application;
import com.jme3.app.state.AbstractAppState;
import com.jme3.app.state.AppStateManager;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.math.*;
import com.jme3.scene.Spatial;
import com.simsilica.lemur.event.*;
import org.data.Buildings;
import org.data.Main;

/**
 * <h1>BuildState</h1>
 * The {@code BuildState} manages the graphical building selection menu (inventory).
 * It provides a 3D interface within the GUI node where players can view available
 * blueprints and select them for placement in the game world.
 * <p><b>Key Features:</b></p>
 * <ul>
 * <li><b>Dynamic Inventory:</b> Only displays buildings that have a count > 0 in the master inventory.</li>
 * <li><b>Interactive Previews:</b> Renders 3D models directly in the GUI layer with custom rotations.</li>
 * <li><b>Event Handling:</b> Utilizes Lemur's {@link CursorEventControl} for mouse interaction on 3D Spatials.</li>
 * </ul>
 * <p><b>State Transitions:</b></p>
 * <ul>
 * <li><b>To Placement:</b> Triggered when a 3D preview is left-clicked.</li>
 * <li><b>To Game:</b> Triggered by pressing the {@code KEY_B} mapping.</li>
 * </ul>
 * @author Alex Silverman
 * @version 1.0
 * @see PlacementState
 * @see org.data.Main#inventoryCounts
 */
public class BuildState extends AbstractAppState {

    /** Reference to the main application for global state and inventory access. */
    private Main app;

    /** The internal registry of building keys to be checked against the inventory. */
    private String[] buildingKeys = {"r1c1", "r1c2", "r1c3", "r1c4"};

    /**
     * Default constructor for AppState.
     */
    public BuildState() {
        // Required for AppState
    }

    /**
     * Initializes the build menu. This method:
     * <ol>
     * <li>Iterates through the {@code buildingKeys}.</li>
     * <li>Queries the {@code inventoryCounts} from {@link Main}.</li>
     * <li>Clones and positions 3D Spatials in the {@code guiNode} for valid items.</li>
     * <li>Attaches mouse listeners to each preview.</li>
     * </ol>
     * @param stateManager The AppStateManager.
     * @param app The Application instance, cast to {@link Main}.
     */
    @Override
    public void initialize(AppStateManager stateManager, Application app) {
        super.initialize(stateManager, app);
        this.app = (Main) app;

        int UI_Index = 0;
        for (String key : buildingKeys) {
            int count = this.app.inventoryCounts.getOrDefault(key, 0);

            if (count > 0) {
                Spatial visual = getModelByKey(key).clone();
                visual.setLocalScale(2f);

                // Offset buildings horizontally based on their index in the available list
                visual.setLocalTranslation(150 + (UI_Index * 100), 100, 0);
                visual.setLocalRotation(Quaternion.IDENTITY);

                // Set a consistent "gallery" rotation for all previews
                visual.rotate(FastMath.DEG_TO_RAD * 45, FastMath.DEG_TO_RAD * 30, FastMath.DEG_TO_RAD * 45);

                // Register mouse pick events
                visual.addControl(new CursorEventControl(new InventoryBuildingMouseListener(visual, key)));
                this.app.getGuiNode().attachChild(visual);
                UI_Index++;
            }
        }

        // Configuration of input and camera
        this.app.getFlyByCamera().setEnabled(false);
        this.app.getInputManager().addMapping("game", new KeyTrigger(KeyInput.KEY_B));
        this.app.getInputManager().addListener(gameListener, "game");

        this.app.getInputManager().setCursorVisible(true);
    }

    /**
     * Listener for returning to the game state via keyboard input.
     */
    public ActionListener gameListener = new ActionListener() {
        @Override
        public void onAction(String name, boolean isPressed, float tpf) {
            if(name.equals("game") && isPressed) {
                app.game();
            }
        }
    };

    /**
     * Maps a building key string to its corresponding static Spatial in {@link Buildings}.
     * @param key The unique identifier for the building type.
     * @return The raw Spatial blueprint to be cloned.
     */
    private Spatial getModelByKey(String key) {
        switch(key) {
            case "r1c1": return Buildings.r1c1;
            case "r1c2": return Buildings.r1c2;
            case "r1c3": return Buildings.r1c3;
            case "r1c4": return Buildings.r1c4;
            default: return Buildings.r1c1;
        }
    }

    /**
     * Cleans up the GUI node and removes input listeners.
     * Resets the UI state for the next time the menu is opened.
     */
    @Override
    public void cleanup() {
        super.cleanup();

        app.getGuiNode().detachAllChildren();
        app.getInputManager().removeListener(gameListener);
    }

    /**
     * <h2>InventoryBuildingMouseListener</h2>
     * Internal listener class that bridges Lemur {@link CursorListener} events
     * with the game's placement logic.
     */
    private class InventoryBuildingMouseListener implements CursorListener {
        private Spatial spatial;
        private String key;

        /**
         * @param spatial The preview spatial associated with this listener.
         * @param key The inventory key associated with this preview.
         */
        public InventoryBuildingMouseListener(Spatial spatial, String key) {
            this.spatial = spatial;
            this.key = key;
        }

        /**
         * Detects a left-click on the 3D preview to initiate the placement transition.
         */
        public void cursorButtonEvent(CursorButtonEvent event, Spatial target, Spatial capture) {
            if (event.getButtonIndex() == MouseInput.BUTTON_LEFT && event.isPressed()) {
                event.setConsumed();
                startPlacement(spatial, key);
            }
        }

        @Override public void cursorEntered(CursorMotionEvent cursorMotionEvent, Spatial spatial, Spatial spatial1) {}
        @Override public void cursorExited(CursorMotionEvent cursorMotionEvent, Spatial spatial, Spatial spatial1) {}
        @Override public void cursorMoved(CursorMotionEvent cursorMotionEvent, Spatial spatial, Spatial spatial1) {}
    }

    /**
     * Instantiates a new {@link PlacementState} and transitions the application.
     * @param building The spatial selected for placement.
     * @param key The identifier for the building type.
     */
    private void startPlacement(Spatial building, String key) {
        PlacementState newPlacementState = new PlacementState(building, key);
        app.startPlacement(newPlacementState);
    }
}