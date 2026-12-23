package jahuwaldt.jatex;

import jahuwaldt.jatex.latexeditor.LatexEditorPane;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.File;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/**
 * Tests of drag-and-drop and copy-and-paste of equation images.
 */
class PNGTransferTest {

    private PNGPanel panel;
    private LatexEditorPane editor;
    private PNGTransferHandler handler;

    @BeforeEach
    void setUp() throws Exception {
        assumeFalse(java.awt.GraphicsEnvironment.isHeadless(), "needs a display");
        AppPreferences prefs = TestSupport.start();
        panel = new PNGPanel();
        editor = new LatexEditorPane();
        panel.setPNGMetaDataHandler(new PNGMetaDataHandler(panel, editor, prefs));
        handler = (PNGTransferHandler)panel.getTransferHandler();
    }

    private static Transferable only(DataFlavor flavor, Object data) {
        return new Transferable() {
            @Override
            public DataFlavor[] getTransferDataFlavors() {
                return new DataFlavor[]{flavor};
            }

            @Override
            public boolean isDataFlavorSupported(DataFlavor f) {
                return flavor.equals(f);
            }

            @Override
            public Object getTransferData(DataFlavor f) throws UnsupportedFlavorException {
                return data;
            }
        };
    }

    private File saved(File dir, String equation) throws Exception {
        File file = new File(dir, equation + ".png");
        TestSupport.equationPNG(equation).writeTo(file);
        return file;
    }

    @Test
    void importsFileList(@TempDir File dir) throws Exception {
        assertTrue(handler.importData(panel, only(DataFlavor.javaFileListFlavor,
                Collections.singletonList(saved(dir, "fromFile")))));
        assertEquals("fromFile", editor.getText());
    }

    @Test
    void importsUriList(@TempDir File dir) throws Exception {
        DataFlavor uriList = new DataFlavor("text/uri-list; class=java.lang.String");
        String uri = saved(dir, "fromURI").toURI() + "\r\n";
        assertTrue(handler.importData(panel, only(uriList, uri)));
        assertEquals("fromURI", editor.getText());

        //  Some Linux programs end the list with a NUL character.
        assertTrue(handler.importData(panel, only(uriList, saved(dir, "nul").toURI() + "\r\n\0")));
        assertEquals("nul", editor.getText());
    }

    @Test
    void copiedImageDoesNotChangeLater() throws Exception {
        panel.setPNGImage(TestSupport.equationPNG("first"));
        Transferable copy = (Transferable)TestSupport.call(handler, "createTransferable", panel);

        panel.setPNGImage(TestSupport.equationPNG("second"));
        TestSupport.call(handler, "createTransferable", panel);

        @SuppressWarnings("unchecked")
        java.util.List<File> files = (java.util.List<File>)copy.getTransferData(DataFlavor.javaFileListFlavor);
        assertEquals("first", new PNGImage(files.get(0)).getLatexEquation());
    }
}
