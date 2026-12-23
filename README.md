<img src="art/JaTeX_Icon.png" alt="JaTeX icon" width="200">

# JaTeX

JaTeX is a Java desktop application for typesetting equations with LaTeX and turning them into PNG images that can be used anywhere.

- **Build** equations from symbol palettes and menus, or type LaTeX directly.
- **Preview** the typeset result at 9 pt to 72 pt.
- **Use** the image by dragging or copying it into another application, or saving it as a PNG file.
- **Revise** later: each PNG carries its own LaTeX source, so dropping it back on JaTeX makes it editable again.

![The JaTeX window with an equation in the editor and its typeset image](art/Screen_Shots/ScreenShot1.png)

See [README.txt](README.txt) for installation instructions and the revision history.

## Requirements

- A LaTeX distribution that provides `latex` and `dvipng`, such as [TeX Live](https://www.tug.org/texlive/) ([MacTeX](https://www.tug.org/mactex/) on macOS).
- Java 11 or later, except for the macOS application, which has its own Java runtime.

## Running

```bash
java -jar JaTeX.jar [file.png ...]
```

PNG files made by JaTeX (or [Laeqed](http://thrysoee.dk/laeqed/)) that are named on the command line are opened for editing.

### First run on macOS

macOS will block JaTeX the first time you open it, because it does not have an Apple Developer ID signature. Drag the application to your Applications folder, try to open it once and dismiss the warning, then open **System Settings > Privacy & Security**, scroll down to **Security** and click **Open Anyway**.

Alternatively, remove the quarantine flag in Terminal:

```bash
xattr -dr com.apple.quarantine "/Applications/JaTeX.app"
```

## Building

You need a Java 11 or later JDK and [Apache Ant](https://ant.apache.org/). No third-party libraries are needed to build the program.

```bash
ant jar      # build jars/JaTeX.jar
ant test     # run the JUnit 5 tests
java -jar jars/JaTeX.jar
```

Running `ant` with no target also builds the macOS application in `dist/`. That works only on macOS, and it needs a Java runtime in `../MyJavaLib/universal_jre-main`, which is not part of this repository.

## Project layout

| Folder | Contents |
| --- | --- |
| `src/JaTeX.java`, `src/jahuwaldt/jatex/` | The application |
| `src/jahuwaldt/` (the rest) | Shared Swing and file code, kept in step with the author's separate `jahuwaldt-java-lib` library |
| `resources/` | User interface text and images |
| `scripts/` | Release packaging scripts |
| `test/`, `lib-test/` | Tests and the JUnit launcher |

## License

Copyright © 2013-2026 Joseph A. Huwaldt

JaTeX is free software, licensed under the [GNU General Public License](Licenses/GPL_license_3.0.txt), version 3 or (at your option) any later version. It comes with no warranty.

Parts of the code come from [Laeqed](http://thrysoee.dk/laeqed/) by Jess Thrysoee and are under the [MIT license](Licenses/MIT_license_Laeqed.txt). Other files are under the licenses noted at the top of each, or are in the public domain; see the [Licenses](Licenses) folder.
