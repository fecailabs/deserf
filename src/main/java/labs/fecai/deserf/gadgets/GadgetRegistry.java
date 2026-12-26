package labs.fecai.deserf.gadgets;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class GadgetRegistry {

    private final Map<String, Gadget> gadgets = new LinkedHashMap<>();

    public static GadgetRegistry defaultRegistry() {
        GadgetRegistry registry = new GadgetRegistry();
        registry.register(new UrlDnsGadget());
        return registry;
    }

    public void register(Gadget gadget) {
        gadgets.put(gadget.name(), gadget);
    }

    public Optional<Gadget> find(String name) {
        return Optional.ofNullable(gadgets.get(name));
    }

    public List<Gadget> all() {
        return List.copyOf(gadgets.values());
    }

    public List<String> names() {
        return List.copyOf(gadgets.keySet());
    }
}
