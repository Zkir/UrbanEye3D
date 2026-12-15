package ru.zkir.urbaneye3d;

import org.openstreetmap.josm.data.validation.OsmValidator;
import org.openstreetmap.josm.plugins.Plugin;
import org.openstreetmap.josm.plugins.PluginInformation;
import org.openstreetmap.josm.gui.MainApplication;
import org.openstreetmap.josm.gui.MapFrame;
import org.openstreetmap.josm.gui.Notification;
import org.openstreetmap.josm.gui.preferences.PreferenceSetting;
import ru.zkir.urbaneye3d.josmactions.OpenF4MapAction;
import ru.zkir.urbaneye3d.josmactions.OpenFelisEditorAction;
import ru.zkir.urbaneye3d.validator.OverlappingWallsCheck;
import ru.zkir.urbaneye3d.validator.SpatialConsistencyChecks;
import ru.zkir.urbaneye3d.validator.TagChecks;
import org.openstreetmap.josm.tools.Logging;

import javax.swing.JOptionPane;

import static org.openstreetmap.josm.tools.I18n.tr;

/**
 * This is the main class for the 3D Viewer plugin.
 */
public class UrbanEye3dPlugin extends Plugin {

    private static DialogWindow3D dialog;

    public static final double DEFAULT_LEVELS_NUMBER = 2;
    public static final double DEFAULT_LEVEL_HEIGHT = 3;
    public static final double DEFAULT_CHIMNEY_HEIGHT = 20.0;
    public static final double DEFAULT_WIND_GENERATOR_HEIGHT = 20.0;
    public static final double DEFAULT_ROOF_THICKNESS = 0.25;
    public static final double DEFAULT_STEP_HEIGHT = 0.16;
    public static final boolean INHERIT_HEIGHT_FROM_PARENT = false;
    public static final double DEFAULT_TREE_HEIGHT = 9;
    public static final double MAX_FOREST_DENSITY = 0.05;  // trees per square meter.

    private static boolean f4mapMenuInitialized = false;
    private static boolean glFailureNotified = false;

    public UrbanEye3dPlugin(PluginInformation info) {
        super(info);

        OsmValidator.addTest(SpatialConsistencyChecks.class);
        OsmValidator.addTest(TagChecks.class);
        OsmValidator.addTest(OverlappingWallsCheck.class);
    }
    
    public static DialogWindow3D get3DWindow() {
        return dialog;
    }

    public static void debugMsg(String s) {
        //System.out.println("[" + java.time.Instant.now() + "][UrbanEye3D] "+s);
        System.out.println("[UrbanEye3D] "+s);
    }

    @Override
    public PreferenceSetting getPreferenceSetting() {
        return new UrbanEye3dPreferences();
    }

    @Override
    public void mapFrameInitialized(MapFrame oldFrame, MapFrame newFrame) {
        if (oldFrame!=null && dialog!=null) {
            dialog.destroy();
            dialog = null;
        }
        if (newFrame != null) {
            // The 3D window creates an OpenGL component, so it is created only once OpenGL is initialized.
            // whenReady starts that initialization in the background on the first map frame (never on the event
            // thread: on macOS that can deadlock JOSM, see GLInitializer).
            GLInitializer.jogl().whenReady(() -> {
                // The map frame may have been closed or replaced meanwhile.
                if (MainApplication.getMap() == newFrame && dialog == null) {
                    attach3DWindow(newFrame);
                }
            }, this::onGLInitFailed);
        }
    }

    private void attach3DWindow(MapFrame frame) {
        dialog = new DialogWindow3D(this);
        frame.addToggleDialog(dialog);

        if (!f4mapMenuInitialized) {
            // Add "Open in F4Map" to the "View" menu
            OpenF4MapAction openF4MapAction = new OpenF4MapAction();
            MainApplication.getMenu().viewMenu.add(openF4MapAction);

            //Add "Open in Felis Editor" to the "View" menu
            OpenFelisEditorAction openFelisEditorAction = new OpenFelisEditorAction();
            MainApplication.getMenu().viewMenu.add(openFelisEditorAction);

            //make record that menu(s) added
            f4mapMenuInitialized = true;
        }
    }

    private void onGLInitFailed(Throwable e) {
        debugMsg("OpenGL initialization failed: " + e);
        if (!glFailureNotified) {
            glFailureNotified = true;
            Logging.error(e);
            new Notification(tr("Urban Eye 3D: OpenGL could not be initialized. The 3D window is disabled."))
                    .setIcon(JOptionPane.WARNING_MESSAGE)
                    .show();
        }
    }
}
