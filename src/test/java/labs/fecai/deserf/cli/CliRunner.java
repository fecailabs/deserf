package labs.fecai.deserf.cli;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

final class CliRunner {

    record CliResult(int exit, String stdout, String stderr) {
    }

    private CliRunner() {
    }

    static CliResult run(String... arguments) {
        ByteArrayOutputStream stdout = new ByteArrayOutputStream();
        ByteArrayOutputStream stderr = new ByteArrayOutputStream();
        int exit = DeserfCli.run(arguments, new PrintStream(stdout), new PrintStream(stderr));
        return new CliResult(exit, stdout.toString(), stderr.toString());
    }
}
