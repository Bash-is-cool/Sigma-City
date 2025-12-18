package states;

import com.jme3.app.Application;
import com.jme3.app.state.AbstractAppState;
import com.jme3.app.state.AppStateManager;
import com.jme3.math.Vector3f;
import com.jme3.system.AppSettings;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.Label;
import org.data.Main;

/**
 * <h1>MainMenuState</h1>
 * The {@code MainMenuState} class handles the primary landing screen for <b>Sigma City</b>.
 * It manages the initial user interface, provides entry points into the simulation,
 * and configures the cinematic menu camera.
 * <p><b>UI Architecture:</b></p>
 * <ul>
 * <li>Built using the <b>Lemur UI</b> library for JME3.</li>
 * <li>Uses a centered {@link Container} to hold the title and navigation buttons.</li>
 * <li>Dynamic centering logic based on current {@link AppSettings} resolution.</li>
 * </ul>
 * <p><b>Menu Interactions:</b></p>
 * <ul>
 * <li><b>Start New City:</b> Detaches the menu and initializes world generation.</li>
 * <li><b>Quit:</b> Safely terminates the JVM and engine context.</li>
 * </ul>
 * @author Alex Silverman
 * @version 1.0
 * @see org.data.Main#startGame()
 * @see com.simsilica.lemur.Container
 */
public class MainMenuState extends AbstractAppState {

    /** Reference to the main application context. */
    private Main app;

    /** The root Lemur container for menu UI elements. */
    private Container menuContainer;

    /** The cinematic camera coordinates for the menu backdrop. */
    private final Vector3f menuCamLocation = new Vector3f(12.0f, 6.0f, 15.0f);

    /** The target focal point for the menu camera. */
    private final Vector3f menuCamLookAt = new Vector3f(0.0f, 5.0f, 0.0f);

    /**
     * Required default constructor for {@link AbstractAppState}.
     */
    public MainMenuState() {
        // Required for AppState
    }

    /**
     * Initializes the menu interface.
     * Sets up the 3D camera perspective, builds the UI button tree, and
     * calculates the screen-center translation for the GUI node.
     * @param stateManager The state manager for the application.
     * @param app The application instance.
     */
    @Override
    public void initialize(AppStateManager stateManager, Application app) {
        super.initialize(stateManager, app);
        this.app = (Main) app;

        // --- Camera Setup ---
        this.app.getFlyByCamera().setEnabled(false);
        this.app.getCamera().setLocation(menuCamLocation);
        this.app.getCamera().lookAt(menuCamLookAt, Vector3f.UNIT_Y);

        // --- UI Construction ---
        menuContainer = new Container();

        // Title Section
        Label title = new Label("SIGMA CITY");
        title.setFontSize(36f);
        menuContainer.addChild(title);

        menuContainer.addChild(new Label(" ")); // Spacer

        // Navigation Buttons
        Button startButton = menuContainer.addChild(new Button("Start New City"));
        startButton.addClickCommands(source -> this.app.startGame());

        Button quitButton = menuContainer.addChild(new Button("Quit"));
        quitButton.addClickCommands(source -> this.app.stop());

        // --- Centering Logic ---
        AppSettings settings = this.app.getContext().getSettings();
        float x = (settings.getWidth() - menuContainer.getPreferredSize().x) / 2;
        float y = (settings.getHeight() + menuContainer.getPreferredSize().y) / 2;
        menuContainer.setLocalTranslation(x, y, 0);

        // Attach to GUI scene graph
        this.app.getGuiNode().attachChild(menuContainer);
    }

    /**
     * Cleans up the menu UI and restores default camera settings.
     * This is called automatically when the state is detached during game start.
     */
    @Override
    public void cleanup() {
        this.app.getFlyByCamera().setEnabled(true);
        this.app.getGuiNode().detachChild(menuContainer);
        super.cleanup();
    }
}