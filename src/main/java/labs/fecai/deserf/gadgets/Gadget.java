package labs.fecai.deserf.gadgets;

import java.util.Map;

public interface Gadget {

    String name();

    String summary();

    byte[] forge(Map<String, String> options);
}
