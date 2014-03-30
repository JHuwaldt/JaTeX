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
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ResourceBundle;
import javax.imageio.IIOException;
import javax.swing.JOptionPane;

/**
 * Handle update meta data on PNGImage and preferences/GUI from file open menu or
 * drag-and-drop.
 *
 * <p>  Modified by:  Joseph A. Huwaldt  </p>
 *
 * @author Jess Thrysoee, 2006
 * @version May 15, 2013
 */
public class PNGMetaDataHandler {

    private final MainWindow parent;
    private final AppPreferences prefs;
    private final PNGPanel pngPanel;
    private final LatexEditorPane latexEditorPane;

    /**
     * Creates a new instance of PNGMetaDataHandler
     */
    public PNGMetaDataHandler(MainWindow parent, PNGPanel pngPanel, LatexEditorPane latexEditorPane, AppPreferences prefs) {
        this.parent = parent;
        this.pngPanel = pngPanel;
        this.latexEditorPane = latexEditorPane;
        this.prefs = prefs;
    }

    public boolean updateMetaData(File file) {
        boolean res = false;

        try {
            PNGImage pngImage = new PNGImage(file);
            res = updateMetaData(pngImage);
        } catch (FileNotFoundException ex) {
            ResourceBundle resBundle = parent.app.getResourceBundle();
            JOptionPane.showMessageDialog(parent, resBundle.getString("fileNotFoundMsg") + " " + file.getPath(),
                    resBundle.getString("ioErrorTitle"), JOptionPane.ERROR_MESSAGE);
        } catch (IOException ioex) {
            ResourceBundle resBundle = parent.app.getResourceBundle();
            AppUtilities.showException(parent, resBundle.getString("unexpectedTitle"),
                    resBundle.getString("unexpectedMsg"), ioex);
        }

        return res;
    }

    public boolean updateMetaData(PNGImage pngImage) {

        boolean res = false;

        try {
            prefs.setLatexPreamble(pngImage.getLatexPreamble());
            prefs.setLatexPostamble(pngImage.getLatexPostamble());
            prefs.setDviPngOptions(pngImage.getDvipngOptions());
            prefs.setPointSize(pngImage.getPointSize());

            pngPanel.setPNGImage(pngImage);
            latexEditorPane.setText(pngImage.getLatexEquation());
            res = true;

        } catch (IIOException iioex) {
            ResourceBundle resBundle = parent.app.getResourceBundle();
            JOptionPane.showMessageDialog(parent, resBundle.getString("unrecognizedImgFormatMsg"),
                   resBundle.getString("unrecognizedImgFormatTitle"), JOptionPane.ERROR_MESSAGE);
        } catch (IOException ioex) {
            ResourceBundle resBundle = parent.app.getResourceBundle();
            AppUtilities.showException(parent, resBundle.getString("ioErrorTitle"),
                    resBundle.getString("unexpectedMsg"), ioex);
        }

        return res;
    }
}
