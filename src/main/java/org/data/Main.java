package org.data;

import com.jme3.app.SimpleApplication;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.post.FilterPostProcessor;
import com.jme3.post.filters.FXAAFilter;
import com.jme3.scene.Spatial;
import com.jme3.system.AppSettings;
import com.simsilica.lemur.GuiGlobals;
import com.simsilica.lemur.style.BaseStyles;
import jme3.FlyByCamera;
import states.BuildState;
import states.GameState;
import states.MainMenuState;
import states.PlacementState;

import java.util.HashMap;
import java.util.Map;

/**
 * <h1>Sigma City - Main Entry Point</h1>
 * The {@code Main} class serves as the central hub for the city-building simulation.
 * It extends {@link SimpleApplication} to leverage the jMonkeyEngine 3 framework for
 * 3D rendering, input handling, and state management.
 * <p><b>Core Responsibilities:</b></p>
 * <ul>
 * <li>Engine initialization and graphical settings configuration.</li>
 * <li>Management of global game states (Menu, Game, Build, Placement).</li>
 * <li>Inventory tracking via a {@link HashMap}.</li>
 * <li>Undo functionality powered by a custom {@link ArrayStack}.</li>
 * </ul>
 * @author Alex Silverman
 * @version 1.0
 */
public class Main extends SimpleApplication {

    /** The state representing the main menu overlay. */
    private MainMenuState menuState;
    /** The state representing the active simulation and world navigation. */
    private GameState gameState;
    /** The state representing the building selection inventory UI. */
    private BuildState buildState;
    /** The active state for positioning a specific building in the 3D world. */
    private PlacementState placementState;

    /** A custom wrapper for camera movement and navigation logic. */
    public FlyByCamera custom;

    /** Maps building identifiers (String) to their available stock (Integer).
     * Used to restrict the number of buildings a player can place.
     */
    public Map<String, Integer> inventoryCounts = new HashMap<>();

    /** Internal stack history of placed buildings.
     * Enables Last-In-First-Out (LIFO) undo functionality.
     */
    private ArrayStack<PlacementRecord> undoStack = new ArrayStack<>();

    /** Boundary constants for world navigation. */
    private final int MAX_X = 200;
    private final int MAX_Z = 200;
    private final int MIN_X = -200;
    private final int MIN_Z = -200;

    /**
     * Main execution method. Sets up {@link AppSettings} and launches the application.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        Main app = new Main();

        AppSettings settings = new AppSettings(true);
        settings.setTitle("Sigma City");
        settings.setFullscreen(false);
        settings.setSamples(4); // Multi-sampling anti-aliasing

        app.setSettings(settings);
        app.start();
    }

    /**
     * Initializes the engine, loads assets, configures lighting, and establishes
     * the initial game state. Called once by the JME3 framework.
     */
    @Override
    public void simpleInitApp() {
        setDisplayStatView(false);
        setDisplayFps(false);

        // Initialize building models
        Buildings b = new Buildings(assetManager);

        // Populate starting inventory
        inventoryCounts.put("r1c1", 5);
        inventoryCounts.put("r1c2", 5);
        inventoryCounts.put("r1c3", 5);
        inventoryCounts.put("r1c4", 5);

        flyCam.unregisterInput(); // Disable default JME flycam

        // Setup custom navigation
        custom = new FlyByCamera(cam);
        custom.setMoveSpeed(30f);
        custom.setEnabled(true);
        custom.registerWithInput(inputManager);

        // Initialize Lemur UI
        GuiGlobals.initialize(this);
        BaseStyles.loadGlassStyle();
        GuiGlobals.getInstance().getStyles().setDefaultStyle("glass");

        // Setup Post-Processing (FXAA)
        try {
            FilterPostProcessor fpp = new FilterPostProcessor(assetManager);
            FXAAFilter fxaa = new FXAAFilter();
            fpp.addFilter(fxaa);
            viewPort.addProcessor(fpp);
        } catch (Exception e) {
            System.err.println("Failed to initialize Anti-Aliasing filters: " + e.getMessage());
        }

        setupLighting();

        menuState = new MainMenuState();
        gameState = new GameState();
        buildState = new BuildState();

        stateManager.attach(menuState);

        // Fullscreen toggle mapping
        inputManager.addMapping("fullscreen", new KeyTrigger(KeyInput.KEY_F));
        inputManager.addListener(fullscreen, "fullscreen");
    }

    /**
     * Internal helper to configure Ambient and Directional lighting for the scene.
     */
    private void setupLighting() {
        guiNode.addLight(new DirectionalLight(new Vector3f(1, -1, -1)));

        DirectionalLight sun1 = new DirectionalLight(new Vector3f(1, -1, -1));
        DirectionalLight sun2 = new DirectionalLight(new Vector3f(-1, -1, -1));
        DirectionalLight sun3 = new DirectionalLight(new Vector3f(-1, -1, 1));
        AmbientLight ambient = new AmbientLight(ColorRGBA.White.mult(0.3f));

        rootNode.addLight(sun1);
        rootNode.addLight(sun2);
        rootNode.addLight(sun3);
        rootNode.addLight(ambient);
    }

    /**
     * Transitions the application from the Main Menu to the active Game world.
     */
    public void startGame() {
        stateManager.detach(menuState);
        getCamera().setLocation(new Vector3f(0, 100, 0));
        getCamera().lookAt(new Vector3f(0, 0, -1), Vector3f.UNIT_Y);
        stateManager.attach(gameState);
    }

    /**
     * Detaches the game view and attaches the Build menu state.
     */
    public void build() {
        stateManager.detach(gameState);
        stateManager.attach(buildState);
    }

    /**
     * Cleans up transient states (Build/Placement) and returns focus to the main Game state.
     */
    public void game() {
        stateManager.detach(buildState);

        if (placementState != null) {
            stateManager.detach(placementState);
            this.placementState = null;
        }

        stateManager.attach(gameState);

        if (custom != null) {
            custom.setEnabled(true);
        }
    }

    /**
     * Enters the Placement mode for a specific building.
     * @param state The pre-configured {@link PlacementState} for the selected building.
     */
    public void startPlacement(PlacementState state) {
        stateManager.detach(buildState);
        this.placementState = state;
        stateManager.attach(placementState);
    }

    /**
     * Finalizes the placement of a building, records it in the undo history,
     * and transitions back to the game view.
     * @param placedBuilding The physical {@link Spatial} now existing in the world.
     * @param key The inventory key associated with this building type.
     */
    public void place(Spatial placedBuilding, String key) {
        if (placementState != null) {
            stateManager.detach(placementState);
            this.placementState = null;
        }

        // Push to undo stack before returning to game
        undoStack.push(new PlacementRecord(placedBuilding, key));

        gameFromPlace();
    }

    /** Transitions state management back to GameState after a placement. */
    public void gameFromPlace() {
        stateManager.attach(gameState);
    }

    /**
     * Core update loop. Handles camera constraints, FOV clamping, and
     * state-dependent camera rotations.
     * @param tpf Time Per Frame (seconds since last update).
     */
    @Override
    public void simpleUpdate(float tpf) {
        Vector3f loc = cam.getLocation();

        // Enforce top-down view for Build/Placement modes
        if(stateManager.hasState(placementState) || stateManager.hasState(buildState)) {
            Quaternion q = new Quaternion();
            q.fromAngles(FastMath.HALF_PI, FastMath.DEG_TO_RAD * 180, 0);
            cam.setRotation(q);
        } else if(stateManager.hasState(gameState)) {
            float[] angles = cam.getRotation().toAngles(null);

            float yaw = angles[1];

            float pitch = FastMath.HALF_PI;

            Quaternion q = new Quaternion();
            q.fromAngles(pitch, yaw, 0);
            cam.setRotation(q);

            if(cam.getFov() <= 13f) {
                cam.setFov(13f);
            } else if(cam.getFov() >= 110f) {
                cam.setFov(110f);
            }
        }

        // Handle FOV logic and Map Boundaries
        clampCamera(loc);
    }

    /**
     * Prevents the camera from traveling outside the defined world bounds.
     * @param loc The current camera location vector.
     */
    private void clampCamera(Vector3f loc) {
        if(cam.getFov() <= 13f) cam.setFov(13f);
        if(cam.getFov() >= 110f) cam.setFov(110f);

        if(loc.x >= MAX_X) cam.setLocation(new Vector3f(MAX_X, loc.y, loc.z));
        if(loc.x <= MIN_X) cam.setLocation(new Vector3f(MIN_X, loc.y, loc.z));
        if(loc.z >= MAX_Z) cam.setLocation(new Vector3f(loc.x, loc.y, MAX_Z));
        if(loc.z <= MIN_Z) cam.setLocation(new Vector3f(loc.x, loc.y, MIN_Z));
    }

    /** Listener for toggling fullscreen mode via the 'F' key. */
    public ActionListener fullscreen = new ActionListener() {
        @Override
        public void onAction(String name, boolean isPressed, float tpf) {
            if(name.equals("fullscreen") && isPressed) {
                settings.setFullscreen(!settings.isFullscreen());
                restart();
            }
        }
    };

    /**
     * Reduces the count of a specific building in the inventory.
     * @param name The unique identifier of the building.
     */
    public void decrementInventory(String name) {
        int current = inventoryCounts.getOrDefault(name, 0);
        if (current > 0) {
            inventoryCounts.put(name, current - 1);
        }
    }

    /**
     * Reverts the most recent building placement.
     * <p>This method performs three actions:</p>
     * <ol>
     * <li>Pops the last {@link PlacementRecord} from the {@link ArrayStack}.</li>
     * <li>Removes the building's {@link Spatial} from the scene graph.</li>
     * <li>Increments the inventory count for that building type.</li>
     * </ol>
     */
    public void undoLastPlacement() {
        if (!undoStack.empty()) {
            try {
                PlacementRecord last = undoStack.pop();

                last.spatial.removeFromParent(); // Remove from world

                // Restore inventory stock
                int current = inventoryCounts.getOrDefault(last.key, 0);
                inventoryCounts.put(last.key, current + 1);

                System.out.println("Undo: Restored " + last.key);
            } catch (Exception e) {
                System.err.println("Undo error: " + e.getMessage());
            }
        }
    }
}