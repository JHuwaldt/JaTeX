package jahuwaldt.jatex;

import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.beans.PropertyChangeSupport;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/**
 * Tests of the main windows: opening files and closing windows.
 */
class MainWindowTest {

    private AppPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "needs a display");
        prefs = TestSupport.start();
    }

    @AfterEach
    void closeWindows() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (Window window : Window.getWindows())
                window.dispose();
        });
    }

    private static List<MainWindow> windows() {
        List<MainWindow> list = new ArrayList<>();
        for (Window window : Window.getWindows()) {
            if (window instanceof MainWindow && window.isVisible())
                list.add((MainWindow)window);
        }
        return list;
    }

    @Test
    void filesOpenInBlankWindows(@TempDir File dir) throws Exception {
        File a = new File(dir, "a.png"), b = new File(dir, "b.png");
        TestSupport.equationPNG("a").writeTo(a);
        TestSupport.equationPNG("b").writeTo(b);
        AppGUI app = (AppGUI)jahuwaldt.swing.MDIApplication.getInstance();

        SwingUtilities.invokeAndWait(() -> app.handleNew(null));
        SwingUtilities.invokeAndWait(() -> app.openFile(a));
        assertEquals(1, windows().size(), "the blank window is used");
        SwingUtilities.invokeAndWait(() -> app.openFile(b));
        assertEquals(2, windows().size(), "a second file gets its own window");
        for (MainWindow window : windows())
            assertFalse(window.isBlank());
    }

    @Test
    void closedWindowsStopListening() throws Exception {
        PropertyChangeSupport support = (PropertyChangeSupport)TestSupport.field(prefs, "propertyChange");
        int before = support.getPropertyChangeListeners().length;
        SwingUtilities.invokeAndWait(() -> {
            try {
                MainWindow window = new MainWindow("test");
                JDialog hidden = new JDialog();     //  Like the closed preferences dialog.
                hidden.pack();
                window.setVisible(true);
                window.dispose();
            } catch (NoSuchMethodException e) {
                throw new AssertionError(e);
            }
        });
        SwingUtilities.invokeAndWait(() -> {
        });     //  Let the window events be delivered.
        assertEquals(before, support.getPropertyChangeListeners().length);
        for (Window window : Window.getWindows())
            assertFalse(window.isDisplayable(), "a hidden window would keep the program running");
    }

    @Test
    void largeImagesScroll() throws Exception {
        PNGPanel panel = new PNGPanel();
        javax.swing.JScrollPane pane = new javax.swing.JScrollPane(panel);
        pane.setSize(200, 100);
        panel.setPNGImage(new PNGImage(new java.io.ByteArrayInputStream(TestSupport.plainPNG(900, 500))));
        pane.doLayout();
        pane.getViewport().doLayout();
        assertEquals(900, panel.getWidth());
        assertEquals(500, panel.getHeight());

        panel.setPNGImage(new PNGImage(new java.io.ByteArrayInputStream(TestSupport.plainPNG(20, 10))));
        pane.doLayout();
        pane.getViewport().doLayout();
        assertEquals(pane.getViewport().getWidth(), panel.getWidth(), "small images stay centered");
    }
}
