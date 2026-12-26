package labs.fecai.deserf.cli;

import labs.fecai.deserf.core.ClassFlags;
import labs.fecai.deserf.core.GraphNode;
import labs.fecai.deserf.core.GraphWalker;
import labs.fecai.deserf.core.HeaderCheck;
import labs.fecai.deserf.core.HexDump;
import labs.fecai.deserf.core.SafeUrlFactory;
import labs.fecai.deserf.core.Serde;
import labs.fecai.deserf.core.StreamHeader;
import labs.fecai.deserf.gadgets.Gadget;
import labs.fecai.deserf.gadgets.GadgetRegistry;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class Commands {

    private static final GadgetRegistry REGISTRY = GadgetRegistry.defaultRegistry();

    private final Output out;
    private final Parsed args;

    Commands(Output out, Parsed args) {
        this.out = out;
        this.args = args;
    }

    int run() {
        return switch (args.mode()) {
            case "list" -> runList();
            case "forge" -> runForge();
            case "verify" -> runVerify();
            case "magic" -> runMagic();
            default -> throw new UsageException("unknown mode: " + args.mode());
        };
    }

    private int runList() {
        for (Gadget gadget : REGISTRY.all()) {
            out.report(gadget.name() + " - " + gadget.summary());
        }
        return 0;
    }

    private int runForge() {
        String gadget = args.option("--gadget");
        if (gadget == null) {
            throw new UsageException("forge requires --gadget");
        }
        if (args.option("--url") == null) {
            throw new UsageException("forge requires --url");
        }
        String target = args.option("-o");
        if (target == null && !args.flag("--hex")) {
            throw new UsageException("forge requires -o FILE or --hex");
        }
        Gadget found = REGISTRY.find(gadget)
                .orElseThrow(() -> new UsageException("unknown gadget: " + gadget));
        byte[] payload;
        try {
            payload = found.forge(args.gadgetOptions());
        } catch (IllegalArgumentException badOption) {
            throw new UsageException(badOption.getMessage());
        }
        if (target != null) {
            try {
                Files.write(Path.of(target), payload);
            } catch (IOException writeFailed) {
                out.error("cannot write " + target + ": " + writeFailed.getMessage());
                return 1;
            }
            out.line("wrote " + target + " (" + payload.length + " bytes)");
        }
        if (args.flag("--hex")) {
            out.reportRaw(HexDump.dump(payload));
        }
        return 0;
    }

    private int runVerify() {
        SafeUrlFactory.install();
        Path file = requireInputFile();
        byte[] bytes = readFile(file);
        if (bytes == null) {
            return 1;
        }
        Object graph = readGraph(bytes);
        if (graph == null) {
            return 1;
        }
        HeaderCheck header = StreamHeader.inspect(bytes);
        GraphWalker walker = new GraphWalker();
        GraphNode root = walker.walk(graph);
        boolean clean = walker.unexpectedClasses().isEmpty();
        if (args.flag("--json")) {
            out.report(verifyJson(file, bytes.length, header, walker, root));
        } else {
            out.report("file: " + file);
            out.report("size: " + bytes.length + " bytes");
            out.report("header: " + header.actual() + (header.valid() ? " (ok)" : " (invalid)"));
            out.report("classes (" + walker.types().size() + "):");
            for (String type : walker.types()) {
                out.report("  " + type + (ClassFlags.expected(type) ? "" : " unexpected"));
            }
            out.report("unexpected: " + (clean ? "none" : walker.unexpectedClasses()));
            out.reportRaw(GraphRender.textLines(root));
            out.report("verdict: " + (clean ? "clean" : "unexpected classes present"));
        }
        return clean ? 0 : 1;
    }

    private int runMagic() {
        Path file = requireInputFile();
        byte[] bytes = readFile(file);
        if (bytes == null) {
            return 1;
        }
        HeaderCheck check = StreamHeader.inspect(bytes);
        if (args.flag("--json")) {
            JsonWriter json = new JsonWriter();
            json.startObject();
            json.name("file").str(file.toString());
            json.name("size").num(bytes.length);
            headerJson(json, check);
            json.endObject();
            out.report(json.json());
            return check.valid() ? 0 : 1;
        }
        if (!check.valid()) {
            out.error("invalid stream header: " + (check.actual().isEmpty() ? "<truncated>" : check.actual()));
        }
        if (!out.quiet()) {
            out.report("file: " + file);
            out.report("size: " + bytes.length + " bytes");
            out.report("header: " + (check.actual().isEmpty() ? "<truncated>" : check.actual()));
            if (check.valid()) {
                out.report("stream version: " + check.version());
                out.report("result: ok");
            } else {
                out.report("expected: " + StreamHeader.magicText());
                out.report("result: invalid header");
            }
        }
        return check.valid() ? 0 : 1;
    }

    private void headerJson(JsonWriter json, HeaderCheck check) {
        json.name("header").startObject();
        json.name("valid").bool(check.valid());
        json.name("actual").str(check.actual());
        json.name("version").num(check.version());
        json.endObject();
    }

    private String verifyJson(Path file, int size, HeaderCheck header, GraphWalker walker, GraphNode root) {
        JsonWriter json = new JsonWriter();
        json.startObject();
        json.name("file").str(file.toString());
        json.name("size").num(size);
        headerJson(json, header);
        json.name("classes").startArray();
        for (String type : walker.types()) {
            json.str(type);
        }
        json.endArray();
        json.name("unexpected").startArray();
        for (String type : walker.unexpectedClasses()) {
            json.str(type);
        }
        json.endArray();
        json.name("graph");
        GraphRender.jsonNode(json, root);
        json.endObject();
        return json.json();
    }

    private Path requireInputFile() {
        String file = args.option("-f");
        if (file == null) {
            throw new UsageException("missing required flag -f FILE");
        }
        return Path.of(file);
    }

    private byte[] readFile(Path file) {
        try {
            return Files.readAllBytes(file);
        } catch (IOException readFailed) {
            out.error("cannot read " + file + ": " + readFailed.getMessage());
            return null;
        }
    }

    private Object readGraph(byte[] bytes) {
        try {
            return Serde.fromBytes(bytes);
        } catch (ClassNotFoundException unknownClass) {
            out.error("unknown class in stream: " + unknownClass.getMessage());
            return null;
        } catch (IOException brokenStream) {
            out.error("unreadable stream: " + brokenStream.getMessage());
            return null;
        }
    }
}
