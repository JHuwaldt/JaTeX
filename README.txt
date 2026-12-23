README for:  JaTeX
Written by:  Joseph A. Huwaldt <jhuwaldt@mac.com>
Version:  1.1.0
Date:  December 23, 2026
Web site:  https://github.com/JHuwaldt/JaTeX


JaTeX is a cross-platform Java program that works with the LaTeX system to provide a graphical user interface for typesetting equations.  JaTeX allows LaTeX users to type equations without needing to remember all of the many commands required.  However, JaTeX is not an "equation editor" per se, but is largely a graphical interface on top of the LaTeX engine.  The user must have at least some familiarity with how TeX equation code is structured to use JaTeX well.  JaTeX saves the user much of the overhead of working with LaTeX and provides a reference to most of the equation related commands that are available.  You can drag and drop the resulting equation into other applications, such as word processors or presentation software, or you can save it to a PNG file.  In addition, images created by JaTeX can be dropped back onto the JaTeX window and turned back into editable equations for revision.

JaTeX requires a working TeX or LaTeX distribution in order to function.  It does not come with one embedded.  This allows you to use whatever LaTeX distribution you want and leaves JaTeX as a lightweight, cross-platform tool.  See "Installing LaTeX" below.

Note that the JaTeX interface is designed for working with equations, not for multi-page documents.  For that, you should consider one of the many other TeX editors (https://en.wikipedia.org/wiki/Comparison_of_TeX_editors).

If you use macOS, you may also want to check out LaTeXiT (https://www.chachatelier.fr/latexit/), which is a fuller featured, very well designed program that does the same thing as JaTeX, but is available only on macOS.


Installation Instructions:

macOS:
Download JaTeX_MacOS.dmg, mount it by double-clicking on it, and drag the JaTeX icon to a convenient location on your hard drive (usually the "Applications" folder).  This version has a Java 11 compatible runtime bundled with it (you do not need to have Java installed).

On macOS the security settings will prevent you from being able to run this program since it was downloaded from the internet and does not have an Apple Developer ID signature (I am not an "identified developer").  After trying to run it for the first time and dismissing the warnings, you will need to do the following:

1) Open System Settings
2) Open Privacy & Security
3) Scroll down to "Security"
4) Find a message saying that JaTeX was prevented from running because it is from an unknown developer and click the "Open Anyway" button.

You should be able to run JaTeX from then on.

Alternatively, you can remove the quarantine flag that macOS puts on downloaded files, using the Terminal.  Copy the application to its final location first, then open Terminal and run the following command (adjust the path if you put the application somewhere other than "Applications"):

    xattr -dr com.apple.quarantine "/Applications/JaTeX.app"

After that the application should start with a double-click.  You can also drag the application icon onto the Terminal window after typing "xattr -dr com.apple.quarantine " (with a trailing space) to fill in the path.


Windows:
You will first have to make sure that you have a Java 11 or later Java Runtime Environment (JRE) installed on your computer.  If you do not, you can get an open source version from https://adoptium.net or https://www.azul.com.

You should have received this application as a ZIP archive file (JaTeX_Windows.zip).  Uncompress this archive.  It contains a double-clickable JAR file named JaTeX.jar, this readme file and some license information.

To install this program, simply drag the JaTeX.jar icon to a convenient location on your hard drive and double-click on it to start it.  It should work from anywhere.


Linux (and many flavors of UNIX):
You will first have to make sure that you have a Java 11 or later JRE installed on your computer and on your search path.  If you do not, you can get it from your distribution's package manager, https://adoptium.net or https://www.azul.com.

You should have received this application as a compressed archive file (JaTeX_Linux_and_Others.tgz).  After decompressing this file using "tar -xvzf JaTeX_Linux_and_Others.tgz", you will get a folder containing JaTeX.jar, this readme file and some license information.  JaTeX.jar is a "double-clickable" jar file, or you can run it from the command line using:

    java -jar JaTeX.jar

You may want to create a shell script to do this for you.


Installing LaTeX:
JaTeX needs the "latex" and "dvipng" programs.  The "TeX Live" distribution (https://www.tug.org/texlive/) includes both and works well for most people.

macOS: Install MacTeX (https://www.tug.org/mactex/), which is TeX Live packaged for the Mac.

Windows: Install TeX Live, or MiKTeX (https://miktex.org).

Linux: Install TeX Live using your distribution's package manager.  For example, on Debian or Ubuntu:

    sudo apt install texlive-latex-extra dvipng

JaTeX looks for latex and dvipng in the usual places when it starts.  If it cannot find them, it opens its preferences window so that you can tell it where they are.  You can also open the preferences from the application menu on macOS, or from the Edit menu on Windows and Linux.


Using JaTeX:
Type an equation into the editor, or build it using the symbol palettes and the right-click menu, then click "Typeset".  Drag the resulting image into another application, copy it, or save it as a PNG file.  To revise an equation, drop its PNG file onto a JaTeX window, open it from the File menu, or (on macOS) use "Open With" in the Finder.


Revision History:
Version 1.1.0	23-DEC-2026
* Large equations can now be scrolled in the preview area.
* PNG files can be opened from the command line, from the Finder on macOS, and from the menu when no window is open.
* LaTeX or dvipng are now stopped if they run for more than 60 seconds, such as for a macro that repeats forever.
* Fixed a problem that kept the program from starting when LaTeX could not be found, and improved how LaTeX and dvipng are located.
* Fixed characters outside of the Latin-1 set (such as Greek letters) being corrupted in the information stored in PNG files.
* Saving a file now never damages an existing file if something goes wrong while writing it, and an error is shown if a file cannot be written.
* Fixed dragging, dropping, copying and pasting problems, including dropping files on Linux.
* The 10 pt font size is now rendered to the same scale as the other sizes, so it is smaller than it was in earlier versions.
* Fixed several symbol buttons that did not typeset, and corrected a number of tool tips.
* Removed the \accentedsymbol, \eucal and \intertext menu items, which do not typeset with the default settings.
* Fixed closing windows not releasing them, which could keep the program running after the last window was closed.
* Changed the license to the GNU General Public License version 3 or later.

Version 1.0.2c	26-NOV-2026
* Fixed an issue with running on MacOS 27.2. Other OS versions are unchanged. 

Version 1.0.2b	05-FEB-2025
* Fixed an issue with running on MacOS 15.1. Other OS versions are unchanged. 

Version 1.0.2	20-DEC-2023
* Modified to remove the seriously out of date MRJAdapter and Bare Bones Browser Launcher libraries and replaced them with the now standard java.awt.Desktop class.
* Modified MacOS application bundle to work better on modern versions of MacOS.
* The MacOS version has a Java 11 compatible JRE bundled with the application (you do not need to have Java installed to run this version).

Version 1.0.1 	10-OCT-2020
* Fixed a bug where sometimes the type setting of equations would fail because Tex needed to first created bitmapped fonts at the size requested but it couldn't find the utility that defined the bitmapped font.
* Fixed a bug with an underlying library (MRJAdapter) that wasn't compatible with recent versions of Java (Java 15 in particular).

Version 1.0.0	10-JAN-2015
* Initial public release of the JaTeX program.


Legal notice:
JaTeX -- The TeX equation typesetting program.
Copyright (C) 2013-2026  Joseph A. Huwaldt

This program is free software; you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation; either version 3 of the License, or (at your option) any later version.

This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more details.

You should have received a copy of the GNU General Public License along with this program; if not, see <https://www.gnu.org/licenses/>.

Some of the code for this program comes from Laeqed by Jess Thrysoee and is covered by the MIT license.  Other parts are covered by the GNU Lesser General Public License, the BSD license or the Artistic license, or are in the public domain, as noted at the top of each source file.  Copies of the licenses are included with the program and with the source code.

The source code for this program is available for download here:
https://github.com/JHuwaldt/JaTeX
