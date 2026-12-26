package labs.fecai.deserf.core;

import java.util.Set;

public final class ClassFlags {

    private static final Set<String> PRIMITIVES =
            Set.of("boolean", "byte", "char", "short", "int", "long", "float", "double", "void");
    private static final String[] EXPECTED_PREFIXES = {"java.", "javax.", "jdk.", "sun.", "com.sun."};

    private ClassFlags() {
    }

    public static boolean expected(String typeName) {
        String bare = bareName(typeName);
        if (PRIMITIVES.contains(bare)) {
            return true;
        }
        if (bare.indexOf('.') < 0) {
            return false;
        }
        for (String prefix : EXPECTED_PREFIXES) {
            if (bare.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    public static String bareName(String typeName) {
        String name = typeName;
        while (name.startsWith("[")) {
            name = name.substring(1);
        }
        if (name.startsWith("L") && name.endsWith(";")) {
            name = name.substring(1, name.length() - 1);
        }
        return name;
    }
}
