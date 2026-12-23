/*
 *  MathSymbolButton  -- A button that inserts a math symbol.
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
package jahuwaldt.jatex.latexeditor;

import java.awt.Insets;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import javax.swing.JButton;
import javax.swing.SwingConstants;

/**
 * A JButton that displays a math symbol and automatically passes the specified command
 * the LaTeX editor pane.
 * 
 * <p> Modified by: Joseph A. Huwaldt </p>
 * 
 * @author Joseph A. Huwaldt Date: May 11, 2013
 * @version December 16, 2023
 */
public class MathSymbolButton extends JButton {
    
    /**
     * Construct a button that displays a math symbol and passes a command to the specified
     * LaTeX editor pane when clicked on.
     * 
     * @param editorPane    The LaTeX editor pane to receive the command when the button is selected.
     * @param latexCommand  The LaTeX command to pass to the editor when the button is clicked.
     * @param toolTipText   The tool tip text for the button.
     * @param iconResource  The path to the image file in the resources to use for the button icon.
     */
    public MathSymbolButton(LatexEditorPane editorPane, String latexCommand, String toolTipText, String iconResource) {
        this(editorPane, latexCommand, toolTipText, toolTipText, iconResource);
    }
    
    /**
     * Construct a button that displays a math symbol and passes a command to the specified
     * LaTeX editor pane when clicked on.
     * 
     * @param editorPane    The LaTeX editor pane to receive the command when the button is selected.
     * @param latexCommand  The LaTeX command to pass to the editor when the button is clicked.
     * @param toolTipText   The tool tip text for the button.
     * @param iconResource  The path to the image file in the resources to use for the button icon.
     * @param caretOffset   The position, relative to the start of the latexCommand where the caret
     *                      should be positioned in the editor upon completion of this action.
     *                      Pass -1 to not change the caret position.
     */
    public MathSymbolButton(LatexEditorPane editorPane, String latexCommand, String toolTipText, String iconResource, int caretOffset) {
        this(editorPane, latexCommand, toolTipText, toolTipText, iconResource, caretOffset);
    }
    
    /**
     * Construct a button that displays a math symbol and passes a command to the specified
     * LaTeX editor pane when clicked on.
     * 
     * @param editorPane    The LaTeX editor pane to receive the command when the button is selected.
     * @param latexCommand  The LaTeX command to pass to the editor when the button is clicked.
     * @param label         The label for the button (only shown if there is no icon).
     * @param toolTipText   The tool tip text for the button.
     * @param iconResource  The path to the image file in the resources to use for the button icon.
     */
    public MathSymbolButton(LatexEditorPane editorPane, String latexCommand, String label, String toolTipText, String iconResource) {
        this(editorPane, latexCommand, label, toolTipText, iconResource, -1);
    }
    
    /**
     * Construct a button that displays a math symbol and passes a command to the specified
     * LaTeX editor pane when clicked on.
     * 
     * @param editorPane    The LaTeX editor pane to receive the command when the button is selected.
     * @param latexCommand  The LaTeX command to pass to the editor when the button is clicked.
     * @param label         The label for the button (only shown if there is no icon).
     * @param toolTipText   The tool tip text for the button.
     * @param iconResource  The path to the image file in the resources to use for the button icon.
     * @param caretOffset   The position, relative to the start of the latexCommand where the caret
     *                      should be positioned in the editor upon completion of this action.
     *                      Pass -1 to not change the caret position.
     */
    @SuppressWarnings("OverridableMethodCallInConstructor")
    public MathSymbolButton(LatexEditorPane editorPane, String latexCommand, String label, String toolTipText, String iconResource, int caretOffset) {
        super(label);
        
        MathSymbolAction action = new MathSymbolAction(editorPane, toolTipText, latexCommand, iconResource, caretOffset);
        setAction(action);
        setHideActionText(true);
        if (nonNull(action.icon)) {
            setIcon(action.icon);
        } else
            setText(label);
        setToolTipText(toolTipText);
        setFocusPainted(false);
        setHorizontalAlignment(SwingConstants.CENTER);
        setMargin(new Insets(0,0,0,0));
    }
}
