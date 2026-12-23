package jahuwaldt.jatex;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Tests of the preferences and of locating the LaTeX programs.
 */
class AppPreferencesTest {

    private AppPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = TestSupport.start();
    }

    @Test
    void findsProgramsByNameOrPath() {
        File java = new File(System.getProperty("java.home"), "bin/java");
        assumeTrue(java.isFile());
        assertEquals(java, AppPreferences.findExecutable(java.getPath()));
        assertNull(AppPreferences.findExecutable("no-such-program-anywhere"));
        assertNull(AppPreferences.findExecutable(""));
        assertNull(AppPreferences.findExecutable(new File(java.getParentFile(), "missing").getPath()));
    }

    @Test
    void detectsInstalledLatex() {
        File latex = AppPreferences.findExecutable("latex");
        File dvipng = AppPreferences.findExecutable("dvipng");
        assumeTrue(latex != null && dvipng != null, "needs LaTeX");

        //  By name and by full path (dvipng prints the path in its version message).
        prefs.setLatexApplication("latex");
        prefs.setDviPngApplication("dvipng");
        assertTrue(prefs.hasLatex());
        prefs.setLatexApplication(latex.getPath());
        prefs.setDviPngApplication(dvipng.getPath());
        assertTrue(prefs.hasLatex());
    }

    @Test
    void detectsMissingLatex() {
        prefs.setLatexApplication("no-such-latex");
        assertFalse(prefs.hasLatex());
    }

    @Test
    void blankDvipngOptionsGiveNoArguments() {
        prefs.setDviPngOptions("  ");
        assertEquals(Collections.emptyList(), prefs.getDviPngOptionsList());
        prefs.setDviPngOptions(" -T  tight ");
        assertEquals(Arrays.asList("-T", "tight"), prefs.getDviPngOptionsList());
    }
}
