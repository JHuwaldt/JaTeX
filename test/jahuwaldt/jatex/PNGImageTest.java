package jahuwaldt.jatex;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests of reading and writing the equation data stored in PNG files.
 */
class PNGImageTest {

    private AppPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = TestSupport.start();
    }

    private static PNGImage reread(PNGImage image) throws IOException {
        return new PNGImage(new ByteArrayInputStream(image.getBytes()));
    }

    @Test
    void equationDataRoundTrips() throws IOException {
        PNGImage copy = reread(TestSupport.equationPNG("x^2 +\n\\frac{1}{2}"));
        assertEquals("x^2 +\n\\frac{1}{2}", copy.getLatexEquation());
        assertEquals("preamble", copy.getLatexPreamble());
        assertEquals("postamble", copy.getLatexPostamble());
        assertEquals("-T tight", copy.getDvipngOptions());
        assertEquals(12, copy.getPointSize());
    }

    @Test
    void charactersOutsideLatin1RoundTrip() throws IOException {
        String equation = "\\text{\u00e9 \u03b1\u03b2 \u2264 \u65e5}";
        PNGImage copy = reread(TestSupport.equationPNG(equation));
        assertEquals(equation, copy.getLatexEquation());
        assertEquals(equation, reread(copy).getLatexEquation(), "must survive a second save");

        //  Replacing it with plain text must not leave the old Unicode text behind.
        copy.setLatexEquation("y");
        assertEquals("y", reread(copy).getLatexEquation());
    }

    @Test
    void readsLaeqedImages() throws Exception {
        PNGImage image = new PNGImage(new ByteArrayInputStream(TestSupport.plainPNG(4, 4)));
        TestSupport.call(image, "settEXtEntry", "LaeqedEquation", "a+b");
        assertEquals("a+b", reread(image).getLatexEquation());
    }

    @Test
    void inputIsClosedAfterReading() throws IOException {
        boolean[] closed = {false};
        new PNGImage(new ByteArrayInputStream(TestSupport.plainPNG(4, 4)) {
            @Override
            public void close() {
                closed[0] = true;
            }
        });
        assertTrue(closed[0]);
    }

    @Test
    void overwritingALargerFile(@TempDir File dir) throws IOException {
        File file = new File(dir, "a.png");
        Files.write(file.toPath(), new byte[100_000]);
        PNGImage image = TestSupport.equationPNG("x");
        image.writeTo(file);
        assertEquals(image.getBytes().length, file.length());
        assertArrayEquals(new String[]{"a.png"}, dir.list(), "no temporary files left behind");
    }

    @Test
    void unwritableLocationThrowsIOException(@TempDir File dir) throws IOException {
        PNGImage image = TestSupport.equationPNG("x");
        assertThrows(IOException.class, () -> image.writeTo(new File(dir, "missing/a.png")));
    }

    @Test
    void incompleteDataChangesNoSettings() throws Exception {
        PNGImage image = new PNGImage(new ByteArrayInputStream(TestSupport.plainPNG(4, 4)));
        image.setLatexPreamble("partial preamble");
        image.setLatexPostamble("partial postamble");
        image.setPointSize(48);

        String before = prefs.getLatexPreamble();
        PNGMetaDataHandler handler = new QuietHandler(prefs);
        assertFalse(handler.updateMetaData(reread(image)));
        assertEquals(before, prefs.getLatexPreamble());
        assertEquals(10, prefs.getPointSize());
    }

    /** A handler that records errors rather than showing dialogs. */
    private static class QuietHandler extends PNGMetaDataHandler {
        QuietHandler(AppPreferences prefs) {
            super(null, null, prefs);
        }

        @Override
        void showUnrecognizedImage() {
        }
    }
}
