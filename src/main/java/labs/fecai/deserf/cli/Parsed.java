package labs.fecai.deserf.cli;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public record Parsed(String mode, Map<String, String> options, Set<String> flags) {

    public boolean flag(String name) {
        return flags.contains(name);
    }

    public String option(String name) {
        return options.get(name);
    }

    public Map<String, String> gadgetOptions() {
        Map<String, String> stripped = new LinkedHashMap<>();
        options.forEach((key, value) -> stripped.put(key.replaceFirst("^-+", ""), value));
        return Map.copyOf(stripped);
    }
}
