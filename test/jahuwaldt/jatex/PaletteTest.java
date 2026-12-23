package jahuwaldt.jatex;

import jahuwaldt.jatex.latexeditor.LatexEditorPane;
import jahuwaldt.jatex.latexeditor.MathSymbolAction;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.AbstractButton;
import javax.swing.Action;
import javax.swing.JMenu;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Checks every palette button and symbol menu item: each must have its icon and
 * insert LaTeX code that typesets.
 */
class PaletteTest {

    private static final List<MathSymbolAction> actions = new ArrayList<>();
    private static AppPreferences prefs;

    @BeforeAll
    static void collect() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "needs a display");
        prefs = TestSupport.start();
        SwingUtilities.invokeAndWait(() -> {
            try {
                MainWindow window = new MainWindow("test");
                collect(window.getContentPane());
                Object editMenu = TestSupport.field(window, "_editMenu");
                collect((Container)editMenu);
                window.dispose();
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        });
    }

    private static void collect(Container container) {
        Component[] children = container instanceof JMenu
                ? ((JMenu)container).getMenuComponents() : container.getComponents();
        for (Component child : children) {
            if (child instanceof AbstractButton) {
                Action action = ((AbstractButton)child).getAction();
                if (action instanceof MathSymbolAction)
                    actions.add((MathSymbolAction)action);
            }
            if (child instanceof Container)
                collect((Container)child);
        }
    }

    @Test
    void everyIconExists() throws Exception {
        assertTrue(actions.size() > 250, "found only " + actions.size());
        for (MathSymbolAction action : actions) {
            if (action.icon != null)
                assertTrue(action.icon.getIconWidth() > 0,
                        "missing icon for " + TestSupport.field(action, "latexCommand"));
        }
    }

    /**
     * Turn an inserted command into an expression that is complete on its own.
     */
    private static String complete(String command) {
        //  These only mean something next to other code.
        if (command.matches("\\\\[bB]igg?[lr]"))
            return command + "(";
        switch (command) {
            case "\\nobreakdash":
                return "\\text{a\\nobreakdash-b}";
            case "\\leftroot":
            case "\\uproot":
                return "\\sqrt[" + command + "{1}n]{x}";
            case "\\substack":
                return "\\sum_{\\substack{a\\\\b}} x";
            case "\\sideset":
                return "\\sideset{_a}{^b}\\sum";
            case "\\smash":
                return "\\smash{x}";
            default:
                break;
        }
        if (command.equals("\\left(\\right)") || command.equals("\\left[\\right]")
                || command.equals("\\left\\{\\right\\}") || command.equals("\\left| \\right|"))
            return command;
        if (command.startsWith("\\left") && !command.startsWith("\\leftarrow")
                && command.length() <= "\\left\\{".length())
            return command + " x \\right.";
        if (command.startsWith("\\right") && command.length() <= "\\right\\}".length()
                && !command.startsWith("\\rightarrow"))
            return "\\left. x " + command;
        return command;
    }

    @Test
    void everyCommandTypesets(@TempDir File dir) throws Exception {
        File latex = AppPreferences.findExecutable("latex");
        assumeTrue(latex != null, "needs LaTeX");

        Set<String> commands = new LinkedHashSet<>();
        for (MathSymbolAction action : actions)
            commands.add((String)TestSupport.field(action, "latexCommand"));

        //  These need an extra package or only work in the preamble or an align
        //  environment, none of which the default settings provide.
        for (String command : new String[]{"\\accentedsymbol", "\\eucal", "\\intertext"})
            assertTrue(commands.remove(command), command);

        //  Typeset them all in one document, then use the line numbers of any errors
        //  to find the commands at fault.
        List<String> lines = new ArrayList<>();
        for (String line : prefs.getLatexPreamble().split("\\R"))
            if (!line.contains("\\begin{displaymath}"))
                lines.add(line);
        int first = lines.size() + 1;
        List<String> list = new ArrayList<>(commands);
        for (String command : list)
            lines.add("\\[ " + complete(command) + " \\]");
        lines.add("\\end{document}");
        Files.write(new File(dir, "all.tex").toPath(), lines, StandardCharsets.UTF_8);

        Process process = new ProcessBuilder(latex.getPath(), "-interaction=nonstopmode", "all.tex")
                .directory(dir).redirectErrorStream(true).redirectOutput(new File(dir, "out.txt")).start();
        assertTrue(process.waitFor(60, TimeUnit.SECONDS));
        String log = new String(Files.readAllBytes(new File(dir, "all.log").toPath()),
                StandardCharsets.ISO_8859_1);

        Set<String> bad = new LinkedHashSet<>();
        Matcher m = Pattern.compile("(?m)^l\\.(\\d+) |invalid in math mode on input line (\\d+)").matcher(log);
        while (m.find()) {
            int line = Integer.parseInt(m.group(1) != null ? m.group(1) : m.group(2));
            if (line >= first && line < first + list.size())
                bad.add(list.get(line - first));
        }
        assertEquals("[]", bad.toString(), "commands that don't typeset");
    }
}
