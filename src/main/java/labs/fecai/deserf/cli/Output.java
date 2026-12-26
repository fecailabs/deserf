package labs.fecai.deserf.cli;

import java.io.PrintStream;

public final class Output {

    private final PrintStream stdout;
    private final PrintStream stderr;
    private final boolean quiet;

    public Output(PrintStream stdout, PrintStream stderr, boolean quiet) {
        this.stdout = stdout;
        this.stderr = stderr;
        this.quiet = quiet;
    }

    public void report(String text) {
        stdout.println(text);
    }

    public void reportRaw(String text) {
        stdout.print(text);
    }

    public boolean quiet() {
        return quiet;
    }

    public void line(String text) {
        if (!quiet) {
            stdout.println(text);
        }
    }

    public void error(String text) {
        stderr.println("deserf: " + text);
    }
}
