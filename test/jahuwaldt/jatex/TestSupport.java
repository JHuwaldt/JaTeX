package jahuwaldt.jatex;

import jahuwaldt.swing.MDIApplication;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ResourceBundle;
import java.util.prefs.Preferences;
import javax.imageio.ImageIO;

/**
 * Shared set up and helpers for the JaTeX tests.
 */
final class TestSupport {

    private static AppPreferences prefs;

    private TestSupport() {
    }

    /**
     * Start the application (only one can ever exist per Java VM) and return its
     * preferences, reset to their default values.
     */
    static synchronized AppPreferences start() throws Exception {
        if (!Preferences.userRoot().getClass().getName().startsWith(MemoryPreferencesFactory.class.getName()))
            throw new IllegalStateException("Run the tests with \"ant test\" so that your preferences are not changed.");

        ResourceBundle bundle = ResourceBundle.getBundle("appStrings");
        if (prefs == null) {
            if (GraphicsEnvironment.isHeadless())
                MDIApplication.setResourceBundle(bundle);
            else
                new AppGUI(bundle);
            prefs = new AppPreferences();
            MDIApplication.setPreferences(prefs);
        }
        Preferences.userNodeForPackage(AppPreferences.class).clear();
        return prefs;
    }

    /**
     * Return the bytes of a small, plain PNG image with no JaTeX data in it.
     */
    static byte[] plainPNG(int width, int height) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB), "png", out);
        return out.toByteArray();
    }

    /**
     * Return a PNG image that holds the specified equation, like one made by JaTeX.
     */
    static PNGImage equationPNG(String equation) throws IOException {
        PNGImage image = new PNGImage(new ByteArrayInputStream(plainPNG(20, 10)));
        image.setLatexPreamble("preamble");
        image.setLatexPostamble("postamble");
        image.setDvipngOptions("-T tight");
        image.setLatexEquation(equation);
        image.setPointSize(12);
        return image;
    }

    static Object field(Object o, String name) throws Exception {
        for (Class<?> c = o instanceof Class ? (Class<?>)o : o.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(o);
            } catch (NoSuchFieldException e) {
                //  Try the super class.
            }
        }
        throw new NoSuchFieldException(name);
    }

    static Object call(Object o, String name, Object... args) throws Exception {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == args.length) {
                    m.setAccessible(true);
                    return m.invoke(o, args);
                }
            }
        }
        throw new NoSuchMethodException(name);
    }
}
