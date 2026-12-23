# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

JaTeX is a Java 11 Swing desktop app that typesets LaTeX equations into PNG images that carry their own source, so they can be reopened and edited. It runs the user's own `latex` and `dvipng`; no TeX distribution or third-party library is bundled. Version history and installation instructions are in `README.txt`. The entry point is `src/JaTeX.java`.

## Build and run

Ant is the build system (`build.xml`; the `nbproject/` and `nbbuild.xml` files are only for NetBeans).

```bash
ant compile        # javac into bin/
ant jar            # jars/JaTeX.jar
ant test           # JUnit 5 tests
ant                # default target "install": jar + macOS app in dist/ + copy of the jar to dist/
ant clean install  # full rebuild
```

- The `install` target builds `dist/JaTeX.app` with jarbundler, copies in a JRE from `../MyJavaLib/universal_jre-main`, and ad hoc signs it with `codesign`. It only works on macOS with that sibling folder present.
- `buildDistributions.sh` assembles the Windows/Linux/Mac/source release archives (run `ant clean install` first). The source archive comes from `git archive HEAD`, so only committed files are included. `makeDmg.sh` lays out the Mac disk image through Finder and so needs a login session. The Windows zip gets its DOS line endings from `zip -l`.
- `resources_macosx/localizations/` must exist (`build.xml` copies it), which is why it holds a `.gitkeep`.
- Releases: the version string is in `version` in `build.xml`, `appVersion` and `appModDate` in `resources/appStrings.properties`, and the header and revision history of `README.txt`.

## Tests

- Tests use an in-memory preferences store (`MemoryPreferencesFactory`, set by a system property in `build.xml`), so the user's real JaTeX settings are never touched. Keep it that way when running the program or a class by hand in a test.
- The test JVM runs with `-Dfile.encoding=windows-1252` to catch code that depends on the platform character set.
- Tests that need LaTeX are skipped when it isn't installed; window tests are skipped without a display.
- `PaletteTest` typesets every palette button and menu command, and checks every icon. A new symbol command must pass it.

## Architecture

- `AppGUI` extends `jahuwaldt.swing.MDIApplication` (menus, windows, macOS open-file and quit handlers). `MainWindow` is one equation: a `LatexEditorPane`, the symbol palettes and a `PNGPanel` preview.
- `RunLatex` writes the preamble, equation and postamble to a temporary directory and runs `latex` then `dvipng`, with a time limit. `AppPreferences` holds the program locations and settings; `findExecutable` also searches common TeX install folders, because apps opened from the Finder get a short PATH.
- `PNGImage` reads and writes the image with its metadata (tEXt, plus iTXt for text outside Latin-1); `PNGMetaDataHandler` moves the equation and settings in and out of it. The key names are shared with Laeqed, so don't change them. `PNGTransferHandler` does drag, drop and clipboard.
- UI strings are `MessageFormat` strings in `resources/appStrings.properties` and the `.properties` files beside the classes, so a literal apostrophe in a formatted string must be doubled.

## `src/jahuwaldt/**` outside `jatex/` is a synchronized copy of the shared library

It is a subset of `/Users/jhuwaldt/Programming/Java/jahuwaldt-java-lib` (a separate git repository). Fix bugs in the library and copy the file here (the `synch-java-lib` skill does this; this project has `src/jahuwaldt`, not `java/src`), never edit only one side. `src/jahuwaldt/jatex/**` is this project's own code.

## Licenses

JaTeX's own files are GPL v3 or later. Several files derive from Laeqed and keep Jess Thrysoee's MIT notice, which must stay.

## Version control

Git (`main`, GitHub `JHuwaldt/JaTeX`), converted from Subversion with its history. Each converted commit's message ends with `SVN-Revision: N`. The old SVN repository and its working-copy metadata (`../JaTeX_svn_archive`) are archived; don't commit there. Don't commit or push unless asked. Version tags are created as part of a release, not at a version bump.
