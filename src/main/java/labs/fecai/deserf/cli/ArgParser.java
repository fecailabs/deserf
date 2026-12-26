package labs.fecai.deserf.cli;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class ArgParser {

    private static final Set<String> VALUE_FLAGS = Set.of("--gadget", "--url", "-o", "-f");
    private static final Set<String> BOOL_FLAGS = Set.of("--hex", "--json", "-q", "-h", "-version");

    private ArgParser() {
    }

    public static Parsed parse(String[] arguments) {
        String mode = null;
        Map<String, String> options = new LinkedHashMap<>();
        Set<String> flags = new LinkedHashSet<>();
        int index = 0;
        while (index < arguments.length) {
            String token = arguments[index];
            if (mode == null && !token.startsWith("-")) {
                mode = token;
                index++;
                continue;
            }
            if (!token.startsWith("-")) {
                throw new UsageException("unexpected argument: " + token);
            }
            if (VALUE_FLAGS.contains(token)) {
                if (index + 1 >= arguments.length) {
                    throw new UsageException("missing value for flag: " + token);
                }
                if (options.put(token, arguments[index + 1]) != null) {
                    throw new UsageException("duplicate flag: " + token);
                }
                index += 2;
                continue;
            }
            if (BOOL_FLAGS.contains(token)) {
                flags.add(token);
                index++;
                continue;
            }
            throw new UsageException("unknown flag: " + token);
        }
        return new Parsed(mode, Map.copyOf(options), Set.copyOf(flags));
    }
}
