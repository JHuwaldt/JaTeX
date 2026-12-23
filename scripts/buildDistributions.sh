#!/bin/sh
# Script used to collect together and archive the various distributions.

# The MacOS distribution can only be created on a MacOS platform
# but this can be commented out for running this on other platforms.
#
# The Source distribution is built from the committed files of this git
# repository (git archive HEAD), so commit your changes first.  It also needs
# the sibling ../MyJavaLib folder for the third party sources; comment that
# part out to run this script on a system without it.
#
# Run "ant clean install" first.

# Work from the project folder, wherever this script is run from.
cd "$(dirname "$0")/.." || exit 1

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
# The text files here have LF line endings; "zip -l" below converts them to DOS ones.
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
mkdir -p $DEST_DIR
git archive HEAD | tar -x -C $DEST_DIR
rm -f $DEST_DIR/.gitignore $DEST_DIR/.gitattributes
mkdir -p $DEST_DIR/dist
rm -rf $DEST_DIR/dist/"JaTeX.app"
cp dist/JaTeX.jar $DEST_DIR/dist/.
cp -R dist/"JaTeX.app" $DEST_DIR/dist/.
mkdir $DEST_DIR/Third_Party
cp -r ../MyJavaLib/NativeJavaApplicationStub $DEST_DIR/Third_Party/.
cp -r ../MyJavaLib/universal_jre-main $DEST_DIR/Third_Party/.
cp -r ../MyJavaLib/JarBundler-master $DEST_DIR/Third_Party/.
cd dist
rm $DEST_FILE_PFX.zip &>/dev/null
zip -9 -r $DEST_FILE_PFX $DEST_FILE_PFX
cd ..


# Build the MacOS distribution.
DEST_FILE_PFX="JaTeX_MacOS"
DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR dist/$DEST_FILE_PFX.dmg &>/dev/null
mkdir $DEST_DIR
mkdir $DEST_DIR/Licenses
cp Licenses/*.* $DEST_DIR/Licenses/.
cp -R dist/"JaTeX.app" $DEST_DIR/"JaTeX.app"
ln -s /Applications $DEST_DIR/Applications
cp README.txt $DEST_DIR/.
./scripts/makeDmg.sh $DEST_DIR "JaTeX" dist/$DEST_FILE_PFX.dmg "JaTeX.app"
