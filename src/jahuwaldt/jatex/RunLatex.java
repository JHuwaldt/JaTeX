/*
 * RunLatex.java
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

import jahuwaldt.io.FileUtils;
import jahuwaldt.swing.MDIApplication;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.MessageFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Execute Latex and dvipng on the equation latex file.
 *
 * <p>  Modified by:  Joseph A. Huwaldt  </p>
 *
 * @author Jess Thrysoee, 2006
 * @version December 23, 2026
 */
@SuppressWarnings("StaticNonFinalUsedInInitialization")
public class RunLatex {
    private static boolean DEBUG = false;   //  Setting to "true" causes temp files to not be deleted and output to stdout.

    //  The most program output that is kept for error messages.
    private static final int MAX_OUTPUT = 100_000;
    
    private static File tmpDir = new File(System.getProperty("java.io.tmpdir"));
    static {
        // Would be better to have a directory in the system tmpdir that can be deleted
        // automatically when the program exits.
        if (!DEBUG) {
            try {
                tmpDir = FileUtils.createTempDirectory("JaTeX");
                tmpDir.deleteOnExit();
            } catch (IOException ignore) {
            }
        }
    }

    private final ResourceBundle resBundle = MDIApplication.getInstance().getResourceBundle();
    private final AppPreferences preferences;

    //  How long latex or dvipng may run before it is stopped (milliseconds).
    private long timeout = 60_000;

    /**
     * Creates a new instance of RunLatex
     * 
     * @param preferences A reference to the application preferences.
     */
    public RunLatex(AppPreferences preferences) {
        this.preferences = preferences;
    }

    /**
     * Set how long latex or dvipng may run before it is stopped.
     */
    void setTimeout(long millis) {
        timeout = millis;
    }

    /**
     * Run the native latex and dvipng programs returning the resulting PNG image.
     * 
     * @param input  The user input LaTeX equation code to be rendered.
     * @return A PNGImage containing the rendering of the LaTeX code, along with the code
     *         and settings used to render it.
     * @throws IOException if there are any file problems or problems with running latex or dvipng.
     * @throws InterruptedException if the thread is interrupted.
     */
    public PNGImage exec(String input) throws IOException, InterruptedException {

        //  Read the settings once, so that the image records exactly what was rendered
        //  even if the user changes something while this is running.
        String preamble = preferences.getLatexPreamble();
        String postamble = preferences.getLatexPostamble();
        String options = preferences.getDviPngOptions();
        List<String> optionsList = preferences.getDviPngOptionsList();
        int ptSize = preferences.getPointSize();
        File latex = findProgram(preferences.getLatexApplication());
        File dvipng = findProgram(preferences.getDviPngApplication());

        //  Create a LaTeX input file.
        File latexFile = writeLatexFile(preamble, input, postamble);
        String baseName = latexFile.getName().replaceAll("\\.tex$", "");
        String basePath = new File(tmpDir, baseName).getPath();

        try {
            //  Run latex.  Only file names are passed (the working directory is tmpDir)
            //  because TeX can't handle some characters found in Windows paths.
            List<String> cmd = new ArrayList<>();
            cmd.add(latex.getAbsolutePath());
            cmd.add(latexFile.getName());
            Result result = run(cmd, latex, dvipng);
            if (result.exitValue != 0)
                throw new IOException(resBundle.getString("latexErrorPrefix") + " " + result.output);

            File dviFile = new File(basePath + ".dvi");
            if (!dviFile.exists())
                throw new IOException(resBundle.getString("dviFileNotFound"));

            //  Run dvipng
            cmd = new ArrayList<>();
            cmd.add(dvipng.getAbsolutePath());
            cmd.addAll(optionsList);

            //  Scale the output to the point size (10 pt => 72.27 dpi).  The resolution
            //  must always be given because dvipng defaults to 100 dpi.
            cmd.add("-D");
            cmd.add(Float.toString(ptSize*72.27F/10));

            cmd.add("-o");
            cmd.add(baseName + ".png");
            cmd.add(dviFile.getName());
            result = run(cmd, latex, dvipng);
            if (result.exitValue != 0)
                throw new IOException(resBundle.getString("dvipngErrorPrefix") + " " + result.output);

            //  Get the resulting PNG image.
            PNGImage pngImage = new PNGImage(new File(basePath + ".png"));
            pngImage.setLatexPreamble(preamble);
            pngImage.setLatexPostamble(postamble);
            pngImage.setDvipngOptions(options);
            pngImage.setLatexEquation(input);
            pngImage.setPointSize(ptSize);
            return pngImage;

        } finally {
            if (!DEBUG)
                deleteTempFiles(basePath);
        }
    }

    private File findProgram(String name) throws IOException {
        File program = AppPreferences.findExecutable(name);
        if (program == null)
            throw new IOException(MessageFormat.format(resBundle.getString("programNotFound"), name));
        return program;
    }

    /**
     * Method that writes out the LaTeX file to be run through latex.
     */
    private File writeLatexFile(String preamble, String input, String postamble) throws IOException {
        File latexFile = File.createTempFile("JaTeX", ".tex", tmpDir);

        try (BufferedWriter out = Files.newBufferedWriter(latexFile.toPath(), StandardCharsets.UTF_8)) {
            out.write("\\nonstopmode\n");
            out.write(preamble.trim());
            out.newLine();
            out.write(input.trim());
            out.newLine();
            out.write(postamble.trim());
            out.newLine();
        }

        if (DEBUG) {
            System.out.println("Wrote latex file:  " + latexFile);
            for (String line : FileUtils.readlines(latexFile)) {
                System.out.println("  " + line);
            }
        }

        return latexFile;
    }

    /**
     * Run an external process, stopping it if it takes too long.
     * 
     * @param command The list of commands to be run.
     * @param tools The programs whose folders need to be on the search path.
     */
    private Result run(List<String> command, File... tools) throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(tmpDir);
        processBuilder.redirectErrorStream(true);

        //  Make sure the folders holding the latex tools are on the search path.
        Map<String, String> env = processBuilder.environment();
        String path = env.getOrDefault("PATH", "");
        for (File tool : tools) {
            String folder = tool.getAbsoluteFile().getParent();
            if (!Arrays.asList(path.split(File.pathSeparator)).contains(folder))
                path = path + File.pathSeparator + folder;
        }
        env.put("PATH", path);

        if (DEBUG)
            System.out.println("command = " + command + " in " + tmpDir);

        Process process = processBuilder.start();
        process.getOutputStream().close();  //  Never wait for keyboard input.
        InputHandler inputHandler = new InputHandler(process.getInputStream());
        inputHandler.start();

        try {
            if (!process.waitFor(timeout, TimeUnit.MILLISECONDS))
                throw new IOException(MessageFormat.format(resBundle.getString("processTimeout"),
                        new File(command.get(0)).getName(), timeout/1000));
        } finally {
            if (process.isAlive()) {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                process.destroyForcibly().waitFor();
            }
        }
        inputHandler.join(3000);   // wait for all input to be read

        if (DEBUG)
            System.out.println("stdout = \n" + inputHandler.getText());

        return new Result(process.exitValue(), inputHandler.getText());
    }

    /**
     * Delete the temporary files created when running the latex processes.
     * 
     * @param basePath Path to the temporary files without the extension.
     */
    private static void deleteTempFiles(String basePath) {
        String[] extensions = {".tex", ".log", ".dvi", ".aux", ".png"};
        for (String extension : extensions) {
            (new File(basePath + extension)).delete();
        }
    }

    private static class Result {

        final int exitValue;
        final String output;

        Result(int exitValue, String output) {
            this.exitValue = exitValue;
            this.output = output;
        }
    }

    private static class InputHandler extends Thread {

        private final InputStream is;
        private final StringBuffer text = new StringBuffer();

        InputHandler(InputStream is) {
            this.is = is;
            setDaemon(true);
        }

        String getText() {
            return text.toString();
        }

        @Override
        public void run() {
            try (BufferedReader buf = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = buf.readLine()) != null) {
                    if (text.length() < MAX_OUTPUT)
                        text.append(line).append("\n");
                }
            } catch (IOException ex) {
                text.append(ex.toString());
            }
        }
    }
}
