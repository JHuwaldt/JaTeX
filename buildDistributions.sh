#!/bin/sh
# Script used to collect together and archive the various distributions.

# The MacOSX distribution can only be created on a MacOS X platform
# but this can be commented out for running this on other platforms.

# Build the windows distribution.
DEST_FILE_PFX="JaTeX_Windows"
DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR &>/dev/null
mkdir $DEST_DIR
mkdir $DEST_DIR/Licenses
cp Licenses/*.* $DEST_DIR/Licenses/.
cp dist/JaTeX.jar $DEST_DIR/.
cp README.txt $DEST_DIR/.
fold -s $DEST_DIR/README.txt > $DEST_DIR/tmp.txt
mv $DEST_DIR/tmp.txt $DEST_DIR/README.txt
cd dist
rm $DEST_FILE_PFX.zip &>/dev/null
zip -9 -l -r $DEST_FILE_PFX $DEST_FILE_PFX
cd ..

# Build the Linux distribution.
DEST_FILE_PFX="JaTeX_Linux_and_Others"
DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR &>/dev/null
mkdir $DEST_DIR
mkdir $DEST_DIR/Licenses
cp Licenses/*.* $DEST_DIR/Licenses/.
cp dist/JaTeX.jar $DEST_DIR/.
cp README.txt $DEST_DIR/.
tar -cvzf dist/$DEST_FILE_PFX.tgz -C dist $DEST_FILE_PFX

# Build the source code distribution.
DEST_FILE_PFX="JaTeX_Source"
DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR &>/dev/null
svn export file:///Users/jhuwaldt/Programming/Repositories/JaTeX/trunk/ $DEST_DIR
rm -rf $DEST_DIR/art
rm -rf $DEST_DIR/nbproject
rm $DEST_DIR/nbbuild.xml
mkdir $DEST_DIR/dist
cp dist/JaTeX.jar $DEST_DIR/dist/.
cp -r dist/JaTeX.app $DEST_DIR/dist/.
mkdir $DEST_DIR/Third_Party
cp -r ../MyJavaLib/universalJavaApplicationStub-mod $DEST_DIR/Third_Party/.
rm -r $DEST_DIR/Third_Party/universalJavaApplicationStub-mod/arm64
rm -r $DEST_DIR/Third_Party/universalJavaApplicationStub-mod/x86_64
rm -r $DEST_DIR/Third_Party/universalJavaApplicationStub-mod/universalJavaApplicationStub
cp -r ../MyJavaLib/universal_jre-main $DEST_DIR/Third_Party/.
cd dist
rm $DEST_FILE_PFX.zip &>/dev/null
zip -9 -r $DEST_FILE_PFX $DEST_FILE_PFX
cd ..


# Build the MacOS X distribution.
export DEST_FILE_PFX="JaTeX_MacOS"
export DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR &>/dev/null
mkdir $DEST_DIR
mkdir $DEST_DIR/Licenses
cp Licenses/*.* $DEST_DIR/Licenses/.
cp -r dist/JaTeX.app $DEST_DIR/.
cp README.txt $DEST_DIR/.
hdiutil create dist/JaTeX_tmp.dmg -srcfolder $DEST_DIR -fs HFS+ -format UDRW -volname JaTeX -ov 
# hdiutil convert dist/JaTeX_tmp.dmg -format UDBZ -o dist/$DEST_FILE_PFX.dmg
# rm dist/JaTeX_tmp.dmg

