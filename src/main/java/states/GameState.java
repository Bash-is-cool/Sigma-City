package states;

import com.jme3.app.Application;
import com.jme3.app.state.AbstractAppState;
import com.jme3.app.state.AppStateManager;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import com.jme3.util.SkyFactory;
import org.data.Main;

/**
 * <h1>GameState</h1>
 * The {@code GameState} serves as the primary simulation environment for the city builder.
 * It is responsible for initializing the world geometry, environment effects, and
 * managing active gameplay input listeners.
 * * <p><b>World Construction:</b></p>
 * <ul>
 * <li><b>Terrain:</b> Generates a large-scale {@link Box} geometry to serve as the building plane.</li>
 * <li><b>Atmosphere:</b> Utilizes {@link SkyFactory} to generate a CubeMap environment for the horizon.</li>
 * <li><b>Materials:</b> Implements a Lighting-based shader for the terrain to react to scene lights.</li>
 * </ul>
 * <p><b>User Input Mapping:</b></p>
 * <ul>
 * <li><b>Build Menu (B):</b> Detaches current state and transitions to {@link BuildState}.</li>
 * <li><b>Undo (Z):</b> Triggers the {@link Main#undoLastPlacement()} logic via the inventory stack.</li>
 * </ul>
 * @author Alex Silverman
 * @version 1.0
 * @see BuildState
 * @see org.data.ArrayStack
 */
public class GameState extends AbstractAppState {

    /** Reference to the main application context for engine and data access. */
    private Main app;

    /**
     * Required default constructor for {@link AbstractAppState} implementations.
     */
    public GameState() {
        // Required for AppState
    }

    /**
     * Initializes the game world and input mappings.
     * This method constructs the floor geometry, applies lighting-responsive materials,
     * and attaches the skybox to the root node.
     * @param stateManager The state manager of the application.
     * @param app The main application instance.
     */
    @Override
    public void initialize(AppStateManager stateManager, Application app) {
        super.initialize(stateManager, app);
        this.app = (Main) app;

        // --- Terrain Generation ---
        Box floorBox = new Box(500, 0.1f, 500);
        Geometry floorGeo = new Geometry("Floor", floorBox);

        Material floorMat = new Material(this.app.getAssetManager(), "Common/MatDefs/Light/Lighting.j3md");
        floorMat.setBoolean("UseMaterialColors", true);
        floorMat.setColor("Diffuse", new ColorRGBA(0.28f, 0.42f, 0.33f, 1));
        floorMat.setColor("Specular", ColorRGBA.Green);
        floorMat.setFloat("Shininess", 16f);
        floorGeo.setMaterial(floorMat);

        floorGeo.setLocalTranslation(0, -0.1f, 0);
        this.app.getRootNode().attachChild(floorGeo);

        // --- Scene Graph Setup ---
        Node node = new Node();
        this.app.getRootNode().attachChild(node);

        // --- Environmental Effects ---
        this.app.getRootNode().attachChild(
                SkyFactory.createSky(
                        this.app.getAssetManager(),
                        "Textures/Sky/Bright/BrightSky.dds",
                        SkyFactory.EnvMapType.CubeMap
                )
        );

        // --- Camera & Input Configuration ---
        this.app.getFlyByCamera().setEnabled(false);
        this.app.custom.setMoveSpeed(30);
        this.app.getInputManager().setCursorVisible(false);

        // Map global gameplay keys
        this.app.getInputManager().addMapping("build", new KeyTrigger(KeyInput.KEY_B));
        app.getInputManager().addMapping("Undo", new KeyTrigger(KeyInput.KEY_Z));

        app.getInputManager().addListener(undoListener, "Undo");
        this.app.getInputManager().addListener(buildListener, "build");
    }

    /**
     * Handles the transition from the active game world to the build menu.
     */
    public ActionListener buildListener = new ActionListener() {
        @Override
        public void onAction(String name, boolean isPressed, float tpf) {
            if(name.equals("build") && isPressed) {
                app.build();
            }
        }
    };

    /**
     * Bridges user input with the {@link org.data.ArrayStack} undo logic in {@link Main}.
     */
    private final ActionListener undoListener = new ActionListener() {
        @Override
        public void onAction(String name, boolean isPressed, float tpf) {
            if (name.equals("Undo") && isPressed) {
                app.undoLastPlacement();
            }
        }
    };

    /**
     * Removes input listeners when the state is detached to prevent
     * input bleeding into other application states.
     */
    @Override
    public void cleanup() {
        app.getInputManager().removeListener(buildListener);
        app.getInputManager().removeListener(undoListener);
    }
}