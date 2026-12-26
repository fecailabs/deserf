package labs.fecai.deserf.cli;

import java.io.PrintStream;

public final class DeserfCli {

    public static final String VERSION = "0.1.0";

    private DeserfCli() {
    }

    public static void main(String[] arguments) {
        System.exit(run(arguments, System.out, System.err));
    }

    public static int run(String[] arguments, PrintStream stdout, PrintStream stderr) {
        try {
            Parsed parsed = ArgParser.parse(arguments);
            if (parsed.mode() == null && parsed.flag("-version")) {
                stdout.println("deserf " + VERSION);
                return 0;
            }
            if (parsed.mode() == null && parsed.flag("-h")) {
                stdout.print(usage());
                return 0;
            }
            if (parsed.mode() == null) {
                stderr.print(usage());
                return 2;
            }
            if (parsed.flag("-h")) {
                stdout.print(usage());
                return 0;
            }
            return new Commands(new Output(stdout, stderr, parsed.flag("-q")), parsed).run();
        } catch (UsageException badUsage) {
            stderr.println("deserf: " + badUsage.getMessage());
            stderr.println("deserf: run with -h for usage");
            return 2;
        }
    }

    private static String usage() {
        return """
                deserf %s - java deserialization payload forge (verification oriented)

                usage:
                  deserf list
                  deserf forge --gadget urldns --url URL [-o FILE] [--hex] [-q]
                  deserf verify -f FILE [--json]
                  deserf magic -f FILE [--json] [-q]
                  deserf -version
                  deserf -h

                modes:
                  list    print the gadget registry
                  forge   serialize a gadget payload to a file or to stdout as hex
                  verify  walk a serialized stream, print the object graph, flag unexpected classes
                  magic   check the java stream header and version

                flags:
                  --gadget NAME   gadget to forge, see list
                  --url URL       probe url; the host is resolved by the target during deserialization
                  -o FILE         write payload bytes to FILE
                  --hex           print a hex dump of the payload
                  -f FILE         input stream to inspect
                  --json          emit json instead of text
                  -q              suppress informational status lines
                  -version        print version
                  -h              print this help

                exit codes: 0 ok, 1 verification or io failure, 2 usage error
                """.formatted(VERSION);
    }
}
