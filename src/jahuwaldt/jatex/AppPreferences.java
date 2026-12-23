/*
 *  AppPreferences  -- The preferences of the JaTeX program.
 *
 *  Copyright (C) 2013-2026, Joseph A. Huwaldt.
 *  All rights reserved.
 *
 *  This program is free software; you can redistribute it and/or
 *  modify it under the terms of the GNU General Public License
 *  as published by the Free Software Foundation; either version 3
 *  of the License, or (at your option) any later version.
 *  
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package jahuwaldt.jatex;

import jahuwaldt.io.ExtFilenameFilter;
import jahuwaldt.io.StreamGobbler;
import jahuwaldt.jatex.latexeditor.LatexEditorPane;
import jahuwaldt.swing.AppUtilities;
import jahuwaldt.swing.EscapeJDialog;
import jahuwaldt.swing.MDIApplication;
import jahuwaldt.swing.SpringUtilities;
import java.awt.*;
import java.awt.event.*;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.File;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.List;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import java.util.*;
import java.util.prefs.Preferences;
import javax.swing.*;

/**
 * This class serves as a collection of preferences for this program.
 *
 * <p>
 * Modified by: Joseph A. Huwaldt </p>
 *
 * @author Joseph A. Huwaldt, Date: May 10, 2013
 * @version December 23, 2026
 */
public class AppPreferences implements jahuwaldt.swing.Preferences {

    //  The preferences for this application are stored as a properties list.
    private final Preferences prefs = Preferences.userNodeForPackage(this.getClass());

    //  Use a change-listener system to keep the preferences dialog updated
    private final PropertyChangeSupport propertyChange = new PropertyChangeSupport(this);

    //  A reference to the window containing the application preferences.
    private PrefsDialog prefsDialog = null;

    //  Preference keys
    /**
     * The preference key for the latex application options.
     */
    public static final String LATEX_APP = "latexApp";
    /**
     * The preference key for the dvipng application options.
     */
    public static final String DVIPNG_APP = "dvipngApp";

    private static final String LATEX_PREAMBLE = "latexPreamble";
    private static final String LATEX_POSTAMBLE = "latexPostamble";
    private static final String DVIPNG_OPTIONS = "dvipngOptions";
    private static final String POINTSIZE = "pointSize";
    private static final String LASTPATH = "lastPath";

    private final static String NEWLINE = System.getProperty("line.separator");
    private static final String LATEX_APP_DEFAULT = "latex";
    private static final String DVIPNG_APP_DEFAULT = "dvipng";
    private static final String LATEX_PREAMBLE_DEFAULT
            = "\\documentclass{article}" + NEWLINE
            + "\\usepackage{amssymb,amsmath}" + NEWLINE
            + "\\usepackage{mathptmx}% Times Roman font" + NEWLINE
            + "\\pagestyle{empty}" + NEWLINE
            + "\\begin{document}" + NEWLINE
            + "\\begin{displaymath}";
    private static final String LATEX_POSTAMBLE_DEFAULT
            = "\\end{displaymath}" + NEWLINE
            + "\\newpage" + NEWLINE
            + "\\end{document}" + NEWLINE;
    private static final String DVIPNG_OPTIONS_DEFAULT = "-T tight -z 9 -bg Transparent";
    private static final int POINTSIZE_DEFAULT = 10;

    //  The best guess at the path to the required applications.
    private static String latexApp_default = LATEX_APP_DEFAULT;
    private static String dvipngApp_default = DVIPNG_APP_DEFAULT;

    //  Folders searched for programs in addition to the PATH.  Java applications on
    //  MacOS do not get the user's PATH, so the usual TeX locations are listed here.
    private static final String[] EXTRA_PATHS = {"/Library/TeX/texbin", "/usr/local/bin",
        "/opt/homebrew/bin", "/opt/local/bin", "/sw/bin"};

    static {
        if (!AppUtilities.isWindows()) {
            //  Assume we have a UNIX-like system.
            latexApp_default = defaultPath(LATEX_APP_DEFAULT);
            dvipngApp_default = defaultPath(DVIPNG_APP_DEFAULT);
        }
    }

    //  Text fields used to input paths to required external programs.
    private JTextField _latexApp;
    private JTextField _dviPngApp;

    //  The LaTeX pre and postamble text fields.
    private LatexEditorPane _inputLatexPreamble;
    private LatexEditorPane _inputLatexPostamble;

    //  The dvipng options.
    private JTextField _inputDviPngOptions;

    /**
     * Returns the file options to the parent of the last referenced file. Returns null if
     * no last options could be found.
     */
    @Override
    public String getLastPath() {
        return prefs.get(LASTPATH, null);
    }

    /**
     * Set the last file options referenced by the user. This is the options to the last
     * parent of the last referenced file.
     */
    @Override
    public void setLastPath(String path) {
        String oldPath = prefs.get(LASTPATH, null);
        if ((nonNull(path) && !path.equals(oldPath)) || (isNull(path) && nonNull(oldPath))) {
            prefs.put(LASTPATH, path);
        }
    }

    /**
     * Return the options to the latex application.
     */
    public String getLatexApplication() {
        return prefs.get(LATEX_APP, latexApp_default);
    }

    /**
     * Set the options to the latex application.
     */
    public synchronized void setLatexApplication(String path) {
        String oldPath = prefs.get(LATEX_APP, null);
        if ((nonNull(path) && !path.equals(oldPath)) || (isNull(path) && nonNull(oldPath))) {
            prefs.put(LATEX_APP, path);
        }
    }

    /**
     * Return the dvipng application options.
     */
    public synchronized String getDviPngApplication() {
        return prefs.get(DVIPNG_APP, dvipngApp_default);
    }

    /**
     * Set the options to the dvipng application.
     */
    public synchronized void setDviPngApplication(String path) {
        String oldPath = prefs.get(DVIPNG_APP, null);
        if ((nonNull(path) && !path.equals(oldPath)) || (isNull(path) && nonNull(oldPath))) {
            prefs.put(DVIPNG_APP, path);
        }
    }

    /**
     * Return the latex preamble.
     */
    public synchronized String getLatexPreamble() {
        return prefs.get(LATEX_PREAMBLE, LATEX_PREAMBLE_DEFAULT);
    }

    /**
     * Set the latex preamble.
     */
    public synchronized void setLatexPreamble(String latexPreamble) {
        String oldPreamble = prefs.get(LATEX_PREAMBLE, null);
        if ((nonNull(latexPreamble) && !latexPreamble.equals(oldPreamble)) || (isNull(latexPreamble) && nonNull(oldPreamble))) {
            prefs.put(LATEX_PREAMBLE, latexPreamble);
            propertyChange.firePropertyChange("LatexPreamble", oldPreamble, latexPreamble);
        }
    }

    /**
     * Return the latex postamble.
     */
    public synchronized String getLatexPostamble() {
        return prefs.get(LATEX_POSTAMBLE, LATEX_POSTAMBLE_DEFAULT);
    }

    /**
     * Set the latex preamble.
     */
    public synchronized void setLatexPostamble(String latexPostamble) {
        String oldPostamble = prefs.get(LATEX_POSTAMBLE, null);
        if ((nonNull(latexPostamble) && !latexPostamble.equals(oldPostamble)) || (isNull(latexPostamble) && nonNull(oldPostamble))) {
            prefs.put(LATEX_POSTAMBLE, latexPostamble);
            propertyChange.firePropertyChange("LatexPostamble", oldPostamble, latexPostamble);
        }
    }

    /**
     * Return the dvipng options.
     */
    public synchronized String getDviPngOptions() {
        return prefs.get(DVIPNG_OPTIONS, DVIPNG_OPTIONS_DEFAULT);
    }

    /**
     * Return the dvipng options as a list with a single option in each element.
     */
    public synchronized List<String> getDviPngOptionsList() {
        List<String> opts = new ArrayList<>(Arrays.asList(getDviPngOptions().split("\\s+")));
        opts.removeIf(String::isEmpty);
        return opts;
    }

    /**
     * Set the dvipng dvipngOptions.
     */
    public synchronized void setDviPngOptions(String dvipngOptions) {
        String oldOptions = prefs.get(DVIPNG_OPTIONS, null);
        if ((nonNull(dvipngOptions) && !dvipngOptions.equals(oldOptions)) || (isNull(dvipngOptions) && nonNull(oldOptions))) {
            prefs.put(DVIPNG_OPTIONS, dvipngOptions);
            propertyChange.firePropertyChange("DvipngOptions", oldOptions, dvipngOptions);
        }
    }

    /**
     * Return the base font point size.
     */
    public int getPointSize() {
        return prefs.getInt(POINTSIZE, POINTSIZE_DEFAULT);
    }

    /**
     * Set the base font point size.
     */
    public synchronized void setPointSize(int ptSize) {
        int oldSize = getPointSize();
        if (ptSize != oldSize) {
            prefs.putInt(POINTSIZE, ptSize);
            propertyChange.firePropertyChange("PointSize", oldSize, ptSize);
        }
    }

    /**
     * Return the preference with the specified key String.
     *
     * @param key The key String identifying the preference to be retrieved.
     */
    @Override
    public String get(String key) {
        return prefs.get(key, null);
    }

    /**
     * Set the preference with the specified key String.
     *
     * @param key   The key String identifying the preference to be set.
     * @param value THe String value to store as the preference.
     */
    @Override
    public void set(String key, String value) {
        prefs.put(key, value);
    }

    public synchronized void addPropertyChangeListener(PropertyChangeListener l) {
        propertyChange.addPropertyChangeListener(l);
    }

    public synchronized void addPropertyChangeListener(String propertyName, PropertyChangeListener l) {
        propertyChange.addPropertyChangeListener(propertyName, l);
    }

    public synchronized void removePropertyChangeListener(PropertyChangeListener l) {
        propertyChange.removePropertyChangeListener(l);
    }

    public synchronized void removePropertyChangeListener(String propertyName, PropertyChangeListener l) {
        propertyChange.removePropertyChangeListener(propertyName, l);
    }

    /**
     * Method that displays a dialog that allows the user to change the application
     * preferences.
     */
    @Override
    public void showPreferenceDialog() {
        if (nonNull(prefsDialog))
            prefsDialog.setVisible(true);

        else {
            try {
                prefsDialog = new PrefsDialog();
                prefsDialog.pack();
                AppUtilities.positionWindow(prefsDialog, prefsDialog.getWidth(), prefsDialog.getHeight());
                prefsDialog.setVisible(true);

            } catch (NoSuchMethodException e) {
                e.printStackTrace();    //  Should only happen during development.
            }
        }

    }

    /**
     * This dialog used to allow the user to set the preferences for this program.
     */
    @SuppressWarnings("serial")
    private class PrefsDialog extends EscapeJDialog {

        @SuppressWarnings("OverridableMethodCallInConstructor")
        PrefsDialog() throws NoSuchMethodException {
            super(null, MDIApplication.getInstance().getResourceBundle().getString("prefsPanelTitle"), false);
            ResourceBundle resBundle = MDIApplication.getInstance().getResourceBundle();

            //  Layout the dialog window.
            Container cp = this.getContentPane();
            cp.setLayout(new BorderLayout());

            //  Add a close button to the bottom.
            JButton close = new JButton(resBundle.getString("closeItemText"));
            close.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    PrefsDialog.this.setVisible(false);
                }
            });
            Box box = Box.createHorizontalBox();
            box.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
            box.add(Box.createHorizontalGlue());
            box.add(close);
            cp.add(box, BorderLayout.SOUTH);
            this.getRootPane().setDefaultButton(close); //  Make the default button.

            //  Add executable paths.
            JPanel panel = new JPanel(new SpringLayout());
            panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10),
                    BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.black),
                            resBundle.getString("execPathsLabel"))));
            cp.add(panel, BorderLayout.NORTH);

            //  Add the latex executable options.
            _latexApp = createFileInput(LATEX_APP, latexApp_default, resBundle.getString("latexExecLabel"), 20,
                    resBundle.getString("latexExecToolTipText"), panel);

            //  Add the dvipng executable options.
            _dviPngApp = createFileInput(DVIPNG_APP, dvipngApp_default, resBundle.getString("dvipngExecLabel"), 20,
                    resBundle.getString("dvipngExecToolTipText"), panel);

            //  Configure the spring layout for the panel.
            SpringUtilities.makeCompactGrid(panel, 2, 3, 0, 0, 5, 5);

            //  Add the LaTeX preamble and postamble.
            JPanel centerPanel = new JPanel(new BorderLayout());
            cp.add(centerPanel, BorderLayout.CENTER);

            panel = new JPanel(new BorderLayout());
            centerPanel.add(panel, BorderLayout.NORTH);
            panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10),
                    BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.black),
                            resBundle.getString("latexSettingsLabel"))));
            final JTabbedPane tpane = new JTabbedPane(JTabbedPane.TOP);
            panel.add(tpane, BorderLayout.CENTER);

            //  Set Defaults button for the LaTeX settings.
            JButton defBtn = new JButton(resBundle.getString("defaults"));
            defBtn.setToolTipText(resBundle.getString("defLatexSettignsTTText"));
            defBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    int selected = tpane.getSelectedIndex();
                    if (selected == 0) {
                        setLatexPreamble(LATEX_PREAMBLE_DEFAULT);
                        _inputLatexPreamble.setText(LATEX_PREAMBLE_DEFAULT);
                    } else {
                        setLatexPostamble(LATEX_POSTAMBLE_DEFAULT);
                        _inputLatexPostamble.setText(LATEX_POSTAMBLE_DEFAULT);
                    }
                }
            });
            box = Box.createHorizontalBox();
            box.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
            box.add(Box.createHorizontalGlue());
            box.add(defBtn);
            panel.add(box, BorderLayout.EAST);

            //  The preamble.
            _inputLatexPreamble = new LatexEditorPane();
            _inputLatexPreamble.setFont(new java.awt.Font("Monospaced", 0, 12));
            _inputLatexPreamble.setText(getLatexPreamble());
            _inputLatexPreamble.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent evt) {
                    LatexEditorPane tf = (LatexEditorPane)evt.getSource();
                    String pref = tf.getText();
                    AppPreferences.this.set(LATEX_PREAMBLE, pref);
                }
            });
            JScrollPane sp = new JScrollPane(_inputLatexPreamble);
            sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
            sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
            tpane.add(resBundle.getString("preambleLabel"), sp);

            //  The postamble.
            _inputLatexPostamble = new LatexEditorPane();
            _inputLatexPostamble.setFont(new java.awt.Font("Monospaced", 0, 12));
            _inputLatexPostamble.setText(getLatexPostamble());
            _inputLatexPostamble.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent evt) {
                    LatexEditorPane tf = (LatexEditorPane)evt.getSource();
                    String pref = tf.getText();
                    AppPreferences.this.set(LATEX_POSTAMBLE, pref);
                }
            });
            sp = new JScrollPane(_inputLatexPostamble);
            sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
            sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
            tpane.add(resBundle.getString("postambleLabel"), sp);

            //  Add the dvipng options.
            panel = new JPanel(new SpringLayout());
            panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10),
                    BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.black),
                            resBundle.getString("dvipngSettingsLabel"))));
            centerPanel.add(panel, BorderLayout.SOUTH);

            _inputDviPngOptions = createLabeledInput(DVIPNG_OPTIONS, DVIPNG_OPTIONS_DEFAULT,
                    resBundle.getString("dvipngOptionsLabel"), 20, panel);

            //  Set Defaults button for the LaTeX settings.
            defBtn = new JButton(resBundle.getString("defaults"));
            defBtn.setToolTipText(resBundle.getString("defDVIPNGSettignsTTText"));
            defBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    setDviPngOptions(DVIPNG_OPTIONS_DEFAULT);
                    _inputDviPngOptions.setText(DVIPNG_OPTIONS_DEFAULT);
                }
            });
            panel.add(new JLabel());
            panel.add(defBtn);

            //  Configure the spring layout for the panel.
            SpringUtilities.makeCompactGrid(panel, 1, 4, 0, 0, 5, 5);

            //  Have the text boxes listen for changes to their preferences.
            initPreferencesListener();

            //  Put the caret at the start of the pre and post ambles.
            _inputLatexPreamble.setCaretPosition(0);
            _inputLatexPostamble.setCaretPosition(0);

        }

        /**
         * Listen for changes to preferences and update components.
         */
        private void initPreferencesListener() {
            AppPreferences.this.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
                @Override
                public void propertyChange(java.beans.PropertyChangeEvent evt) {
                    if ("LatexPreamble".equals(evt.getPropertyName())) {
                        String text = (String)evt.getNewValue();
                        if (isNull(text))
                            return;
                        _inputLatexPreamble.setText(text);
                        _inputLatexPreamble.setCaretPosition(0);
                    }
                    if ("LatexPostamble".equals(evt.getPropertyName())) {
                        String text = (String)evt.getNewValue();
                        if (isNull(text))
                            return;
                        _inputLatexPostamble.setText(text);
                        _inputLatexPostamble.setCaretPosition(0);
                    }
                    if ("DvipngOptions".equals(evt.getPropertyName())) {
                        String text = (String)evt.getNewValue();
                        if (isNull(text))
                            return;
                        _inputDviPngOptions.setText(text);
                    }
                }
            });
        }

        /**
         * Construct a new file selection JTextField with an associated label and
         * selection button and add these three items to the specified panel.
         *
         * @param prefKey    The preferences database key used by this file input field.
         * @param defPath    The default path to the file referred to be prefKey.
         * @param label      The label used for this input field.
         * @param columns    The number of columns for the text field.
         * @param btnToolTip The tool-tip to show for the select button.
         * @param panel      The panel that the text field and related items are added to.
         */
        private JTextField createFileInput(final String prefKey, String defPath, String label, int columns, final String btnToolTip,
                JPanel panel) {

            //  Add the editor executable options.
            panel.add(new JLabel(label, SwingConstants.RIGHT));
            final JTextField tf = new JTextField(columns);
            tf.setEditable(true);
            tf.setDragEnabled(true);
            tf.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent evt) {
                    JTextField tf = (JTextField)evt.getSource();
                    String path = tf.getText();
                    if (nonNull(findExecutable(path)))
                        AppPreferences.this.set(prefKey, path);
                    else {
                        ResourceBundle resBundle = MDIApplication.getInstance().getResourceBundle();
                        JOptionPane.showMessageDialog(PrefsDialog.this,
                                MessageFormat.format(resBundle.getString("pathDoesntExit"), prefKey),
                                resBundle.getString("ioErrorTitle"), JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            tf.addFocusListener(new FocusListener() {
                @Override
                public void focusLost(FocusEvent evt) {
                    JTextField tf = (JTextField)evt.getSource();
                    String path = tf.getText();
                    if (nonNull(findExecutable(path)))
                        AppPreferences.this.set(prefKey, path);
                    else {
                        ResourceBundle resBundle = MDIApplication.getInstance().getResourceBundle();
                        JOptionPane.showMessageDialog(PrefsDialog.this,
                                MessageFormat.format(resBundle.getString("pathDoesntExit"), prefKey),
                                resBundle.getString("ioErrorTitle"), JOptionPane.ERROR_MESSAGE);
                    }
                }

                @Override
                public void focusGained(FocusEvent evt) {
                }
            });

            String path = AppPreferences.this.get(prefKey);
            if (path == null)
                path = defPath;
            tf.setText(path);
            tf.setCaretPosition(tf.getDocument().getLength());

            panel.add(tf);
            JButton btn = new JButton("...");
            btn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    doChooseFile(prefKey, tf, btnToolTip, null);
                }
            });
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setToolTipText(btnToolTip);
            panel.add(btn);

            return tf;
        }

        /**
         * Ask the user to select a file using a file chooser dialog. Store the results of
         * the file selection in the specified preferences key and text field.
         *
         * @param pefKey The preferences database key where the file options is to be
         *               stored.
         * @param tf     The text field that is to be filled in with the selected options.
         * @param msg    The message to display to the user in the file chooser dialog.
         * @param filter The file name filter to use or <code>null</code> for none.
         */
        public void doChooseFile(String prefKey, JTextField tf, String msg, ExtFilenameFilter filter) {
            ResourceBundle resBundle = MDIApplication.getInstance().getResourceBundle();

            try {
                String path = AppPreferences.this.get(prefKey);
                String parent = null, name = null;
                if (nonNull(path)) {
                    File theFile = new File(path);
                    parent = theFile.getParent();
                    name = theFile.getName();
                }
                File theFile = AppUtilities.selectFile(prefsDialog, FileDialog.LOAD, msg,
                        parent, name, filter);
                if (isNull(theFile))
                    return;

                String newPath = theFile.getPath();
                if (!newPath.equals(path)) {
                    //  Set the project options text field.
                    tf.setText(newPath);

                    //  Store off the options reference for later use.
                    AppPreferences.this.set(prefKey, newPath);
                }

            } catch (Exception e) {
                AppUtilities.showException(prefsDialog, resBundle.getString("unexpectedTitle"),
                        resBundle.getString("unexpectedMsg"), e);
                e.printStackTrace();
            }
        }

        /**
         * Construct a new JTextField with an associated label and add these 2 items to
         * the specified panel.
         *
         * @param prefKey  The preferences database key used by this file input field.
         * @param defInput The default input to use if prefKey is not found in the
         *                 preferences.
         * @param label    The label used for this input field.
         * @param columns  The number of columns for the text field.
         * @param panel    The panel that the text field and related items are added to.
         */
        private JTextField createLabeledInput(final String prefKey, String defInput, String label, int columns, JPanel panel) {

            //  Add the editor executable options.
            panel.add(new JLabel(label, SwingConstants.RIGHT));
            JTextField tf = new JTextField(columns);
            tf.setEditable(true);
            tf.setDragEnabled(true);
            tf.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent evt) {
                    JTextField tf = (JTextField)evt.getSource();
                    String pref = tf.getText();
                    AppPreferences.this.set(prefKey, pref);
                }
            });
            tf.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent evt) {
                    JTextField tf = (JTextField)evt.getSource();
                    String pref = tf.getText();
                    AppPreferences.this.set(prefKey, pref);
                }
            });
            String pref = AppPreferences.this.get(prefKey);
            if (isNull(pref))
                pref = defInput;
            tf.setText(pref);
            tf.setCaretPosition(tf.getDocument().getLength());

            panel.add(tf);

            return tf;
        }

        //  Add support for Control-W to close the window.
        @Override
        public void keyPressed(KeyEvent e) {
            super.keyPressed(e);

            int accCharMask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
            KeyStroke ks1 = KeyStroke.getKeyStroke('W', accCharMask, false);

            int keyCode = e.getKeyCode();
            int modifiers = e.getModifiersEx();
            KeyStroke ks2 = KeyStroke.getKeyStroke(keyCode, modifiers);

            if (ks1.equals(ks2))
                setVisible(false);

        }
    }

    /**
     * Method that executes the specified command as a separate process and returns a list
     * containing the output to standard out and standard error for that process.
     *
     * @param cmds The array of commands and arguments to run in the system's command
     *             shell (Unix "sh" or DOS cmd.exe shell).
     * @param dir  The working directory for the process to run in.
     * @param wait Wait for the command to complete before returning if true. Return after
     *             a short pause if false.
     * @return A list of strings that represent the combination of standard out and
     *         standard error from the process.
     * @throws IOException if there is any I/O error.
     * @throws InterruptedException if the current thread is interrupted by another thread
     * while it is waiting.
     */
    private static List<String> runCommand(List<String> cmds, File dir, boolean wait) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(cmds);
        pb = pb.redirectErrorStream(true);
        pb = pb.directory(dir);

        if (!AppUtilities.isWindows()) {
            //  Add more directories to the search path where commands might be found.
            //  Java apps on MacOS have only the default system path and not the user path,
            //  so this is necessary on that platform and harmless on other Unix type systems.
            Map<String, String> env = pb.environment();
            String path = env.get("PATH");
            env.put("PATH", path + ":/usr/local/bin:/opt/local/bin:/sw/bin:/Library/TeX/texbin:~/bin:.");
        }

        Process proc = pb.start();          //  Start the process.

        //  Collect the output from the process.
        StreamGobbler stdout = new StreamGobbler(proc.getInputStream(), "OUTPUT");
        stdout.start();
        if (wait)
            proc.waitFor();
        else
            Thread.sleep(1000 * 2);   //  Sleep this thread for a couple of seconds.

        //  Collect the output as a list and return it.
        stdout.join(3000);
        stdout.close();
        List<String> messages = stdout.getLines();

        return messages;
    }

    /**
     * Locate a program.
     *
     * @param name The path to a program or just the name of a program to be searched for
     *             on the search path.
     * @return The program file or null if it can't be found or isn't executable.
     */
    static File findExecutable(String name) {
        if (isNull(name) || name.trim().isEmpty())
            return null;

        List<String> names = new ArrayList<>();
        names.add(name);
        if (AppUtilities.isWindows() && !name.toLowerCase().endsWith(".exe"))
            names.add(name + ".exe");

        List<String> folders = new ArrayList<>();
        if (name.contains("/") || name.contains(File.separator))
            folders.add(null);      //  Already a path.
        else {
            String path = System.getenv("PATH");
            if (nonNull(path))
                folders.addAll(Arrays.asList(path.split(File.pathSeparator)));
            if (!AppUtilities.isWindows()) {
                folders.addAll(Arrays.asList(EXTRA_PATHS));
                folders.add(System.getProperty("user.home") + "/bin");
            }
        }

        for (String folder : folders) {
            for (String n : names) {
                File file = new File(folder, n);
                if (file.isFile() && file.canExecute())
                    return file;
            }
        }
        return null;
    }

    /**
     * Return the location of the named program, or the name if it can't be found.
     */
    private static String defaultPath(String name) {
        File file = findExecutable(name);
        return isNull(file) ? name : file.getPath();
    }

    /**
     * Returns true if this system has the required programs.
     */
    public boolean hasLatex() {

        try {
            //  Look for latex
            if (!isProgram(getLatexApplication(), "TeX"))
                return false;

            //  Look for dvipng
            if (!isProgram(getDviPngApplication(), "dvipng"))
                return false;

        } catch (Exception e) {
            return false;
        }

        return true;
    }

    /**
     * Returns true if the program's version message contains the expected text.
     */
    private static boolean isProgram(String name, String expected) throws IOException, InterruptedException {
        File program = findExecutable(name);
        if (isNull(program))
            return false;
        File dir = new File(System.getProperty("user.dir"));
        List<String> output = runCommand(Arrays.asList(program.getAbsolutePath(), "-v"), dir, true);
        return String.join("\n", output).contains(expected);
    }
}
