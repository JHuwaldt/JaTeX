
import jahuwaldt.jatex.AppGUI;
import jahuwaldt.jatex.MainWindow;
import jahuwaldt.jatex.AppPreferences;
import jahuwaldt.swing.AppUtilities;
import jahuwaldt.swing.MDIApplication;
import jahuwaldt.swing.MainApp;
import jahuwaldt.swing.Preferences;

import java.awt.Frame;
import java.util.Locale;
import java.util.ResourceBundle;



/**
*  Application to use LaTeX to parse a formula into
*  an image file.
*
*  <p>  Modified by:  Joseph A. Huwaldt   </p>
*
*  @author  Joseph A. Huwaldt   Date: May 10, 2013
*  @version May 11, 2013
**/
public class JaTeX implements MainApp {

	/**
	*  The resource bundle containing the string resources for this application.
	*  Resource bundles are useful for localizing applications.  New localities (languages)
	*  can be added by adding properties files only -- no code modifications.
	**/
	public static final ResourceBundle RESBUNDLE = ResourceBundle.getBundle("appStrings", Locale.getDefault());
	
	//	A reference to our GUI application instance.
	private final MDIApplication guiApp;
	
	/**
	*  The user preferences for this program.
	**/
	private final AppPreferences prefs;
		

    /**
    *  Entry point for this application.  This is where it starts up from.
    **/
	public static void main( String[] args ) {
	    try {
            // Create an instance of our application.
            JaTeX JaTeX = new JaTeX();
		
	    } catch (Throwable e) {
			e.printStackTrace();
			AppUtilities.showException(null, RESBUNDLE.getString("unexpectedTitle"),
					RESBUNDLE.getString("unexpectedMsg"), e);
			System.exit(0);
	    }
	    
	}
	
	/**
	*  Constructor for our application that displays the GUI.
	**/
	public JaTeX() throws Exception {
		
	    guiApp = new AppGUI(RESBUNDLE, this);

		//	Load in the user preferences.
		prefs = new AppPreferences(this);
		
    	// Check the configuration.
    	boolean setPrefs = prefs.hasLatex();

		// Create an instance of an application window to get the program rolling.
		Frame window = new MainWindow(this);
		window.setVisible(true);

		//	Display the preferences dialog if necessary.
    	if (setPrefs)
    		prefs.showPreferenceDialog();
}

	//-----------------------------------------------------------------------------------
	/**
	*  Returns the resource bundle stored with this application.  If no resource
	*  bundle has been stored, then null is returned.
	**/
    @Override
	public final ResourceBundle getResourceBundle() {
		return RESBUNDLE;
	}
	
	/**
	*  Return a reference to this program's GUI application or null if we are
	*  running in batch mode.
	**/
    @Override
	public final MDIApplication getGUIApplication() {
		return guiApp;
	}
	
	/**
	*  Return a reference to the user preferences for this application.
	**/
    @Override
	public final Preferences getPreferences() {
		return prefs;
	}
	
}
