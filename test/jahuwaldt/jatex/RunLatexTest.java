package jahuwaldt.jatex;

import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Tests of running latex and dvipng.
 */
class RunLatexTest {

    private AppPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = TestSupport.start();
    }

    private void assumeLatex() {
        assumeTrue(prefs.hasLatex(), "needs LaTeX");
    }

    private int width(int pointSize) throws Exception {
        prefs.setPointSize(pointSize);
        return new RunLatex(prefs).exec("x^2+\\frac{abcdefgh}{2}").getBufferedImage().getWidth();
    }

    @Test
    void imageRecordsWhatWasRendered() throws Exception {
        assumeLatex();
        prefs.setPointSize(18);
        PNGImage image = new RunLatex(prefs).exec("e^{i\\pi}+1=0");
        assertEquals("e^{i\\pi}+1=0", image.getLatexEquation());
        assertEquals(18, image.getPointSize());
        assertEquals(prefs.getLatexPreamble(), image.getLatexPreamble());
    }

    @Test
    void sizeIncreasesWithPointSize() throws Exception {
        assumeLatex();
        int nine = width(9), ten = width(10), eleven = width(11);
        assertTrue(nine < ten && ten < eleven, nine + " " + ten + " " + eleven);
    }

    @Test
    void acceptsAccentedCharacters() throws Exception {
        assumeLatex();
        assertNotNull(new RunLatex(prefs).exec("\\text{caf\u00e9}"));
    }

    @Test
    void reportsLatexErrors() {
        assumeLatex();
        IOException ex = assertThrows(IOException.class, () -> new RunLatex(prefs).exec("\\nosuchmacro"));
        assertTrue(ex.getMessage().contains("Undefined control sequence"), ex.getMessage());
    }

    @Test
    @Timeout(60)
    void stopsRunawayMacros() {
        assumeLatex();
        RunLatex runner = new RunLatex(prefs);
        runner.setTimeout(3000);
        IOException ex = assertThrows(IOException.class, () -> runner.exec("\\def\\a{\\a}\\a"));
        assertTrue(ex.getMessage().contains("did not finish"), ex.getMessage());
    }

    @Test
    void worksWithNoDvipngOptions() throws Exception {
        assumeLatex();
        prefs.setDviPngOptions("");
        assertNotNull(new RunLatex(prefs).exec("x"));
    }

    @Test
    void missingLatexIsAnErrorNotACrash() {
        prefs.setLatexApplication("no-such-latex");
        RunLatex runner = new RunLatex(prefs);
        IOException ex = assertThrows(IOException.class, () -> runner.exec("x"));
        assertTrue(ex.getMessage().contains("no-such-latex"), ex.getMessage());
    }
}
