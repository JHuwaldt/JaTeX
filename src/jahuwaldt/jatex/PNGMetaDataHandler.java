/*
 * PNGMetaDataHandler.java
 *
 * Copyright (C) 2006 Jess Thrysoee
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package jahuwaldt.jatex;

import jahuwaldt.jatex.latexeditor.LatexEditorPane;
import jahuwaldt.swing.AppUtilities;
import jahuwaldt.swing.MDIApplication;
import java.awt.Window;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.ResourceBundle;
import javax.imageio.IIOException;
import javax.swing.JOptionPane;

/**
 * Handle the updating of meta data on PNGImage objects created from file open menu or
 * drag-and-drop.
 *
 * <p> Modified by: Joseph A. Huwaldt  </p>
 *
 * @author Jess Thrysoee, 2006
 * @version December 23, 2026
 */
public class PNGMetaDataHandler {

    private final AppPreferences prefs;
    private final PNGPanel pngPanel;
    private final LatexEditorPane latexEditorPane;

    /**
     * Creates a new instance of PNGMetaDataHandler.
     *
     * @param pngPanel        The PNGPanel that contains the PNG image this meta-data
     *                        handler is associated with.
     * @param latexEditorPane The LatexEditorPane where the equation is being edited.
     * @param prefs           The preferences for this application.
     */
    public PNGMetaDataHandler(PNGPanel pngPanel, LatexEditorPane latexEditorPane, AppPreferences prefs) {
        this.pngPanel = pngPanel;
        this.latexEditorPane = latexEditorPane;
        this.prefs = prefs;
    }

    /**
     * Update the preferences and current equation in this application based on the meta
     * data found in the specified PNG image file.
     *
     * @param file The PNG image file to have the meta data read in from.
     * @return Returns true if everything worked and false if the meta data was not read.
     */
    public boolean updateMetaData(File file) {
        boolean res = false;

        try {
            PNGImage pngImage = new PNGImage(file);
            res = updateMetaData(pngImage);
            
        } catch (IIOException iioex) {
            showUnrecognizedImage();
        } catch (FileNotFoundException ex) {
            ResourceBundle resBundle = MDIApplication.getInstance().getResourceBundle();
            Window parent = MDIApplication.getTopWindow();
            JOptionPane.showMessageDialog(parent, MessageFormat.format(
                    resBundle.getString("fileNotFoundMsg"), file.getPath()),
                    resBundle.getString("ioErrorTitle"), JOptionPane.ERROR_MESSAGE);
        } catch (IOException ioex) {
            ResourceBundle resBundle = MDIApplication.getInstance().getResourceBundle();
            Window parent = MDIApplication.getTopWindow();
            AppUtilities.showException(parent, resBundle.getString("unexpectedTitle"),
                    resBundle.getString("unexpectedMsg"), ioex);
        }

        return res;
    }

    /**
     * Update the preferences and current equation in this application based on the meta
     * data found in the specified PNGImage object.
     *
     * @param pngImage The PNGImage object to pull the meta data from.
     * @return Returns true if everything worked and false if the meta data was not read.
     */
    public boolean updateMetaData(PNGImage pngImage) {

        boolean res = false;

        try {
            //  Read everything before changing anything, so that an image with
            //  incomplete data leaves the current settings alone.
            String preamble = pngImage.getLatexPreamble();
            String postamble = pngImage.getLatexPostamble();
            String options = pngImage.getDvipngOptions();
            int pointSize = pngImage.getPointSize();
            String equation = pngImage.getLatexEquation();

            prefs.setLatexPreamble(preamble);
            prefs.setLatexPostamble(postamble);
            prefs.setDviPngOptions(options);
            prefs.setPointSize(pointSize);

            pngPanel.setPNGImage(pngImage);
            latexEditorPane.setText(equation);
            res = true;

        } catch (IIOException iioex) {
            showUnrecognizedImage();
        } catch (IOException ioex) {
            ResourceBundle resBundle = MDIApplication.getInstance().getResourceBundle();
            Window parent = MDIApplication.getTopWindow();
            AppUtilities.showException(parent, resBundle.getString("ioErrorTitle"),
                    resBundle.getString("unexpectedMsg"), ioex);
        }

        return res;
    }

    /**
     * Tell the user that an image is not a JaTeX equation.
     */
    void showUnrecognizedImage() {
        ResourceBundle resBundle = MDIApplication.getInstance().getResourceBundle();
        Window parent = MDIApplication.getTopWindow();
        JOptionPane.showMessageDialog(parent, resBundle.getString("unrecognizedImgFormatMsg"),
                resBundle.getString("unrecognizedImgFormatTitle"), JOptionPane.ERROR_MESSAGE);
    }
}
