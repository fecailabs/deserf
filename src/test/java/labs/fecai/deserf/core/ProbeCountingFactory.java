package labs.fecai.deserf.core;

import java.net.InetAddress;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.net.URLStreamHandlerFactory;
import java.util.concurrent.atomic.AtomicInteger;

public final class ProbeCountingFactory implements URLStreamHandlerFactory {

    private static final AtomicInteger CREATIONS = new AtomicInteger();
    private static final AtomicInteger LOOKUPS = new AtomicInteger();
    private static boolean installed;

    private ProbeCountingFactory() {
    }

    public static synchronized void installOnce() {
        if (installed) {
            return;
        }
        try {
            URL.setURLStreamHandlerFactory(new ProbeCountingFactory());
        } catch (Error factoryAlreadyDefined) {
            installed = true;
            return;
        }
        installed = true;
    }

    public static int creations() {
        return CREATIONS.get();
    }

    public static int lookups() {
        return LOOKUPS.get();
    }

    public static void resetCounters() {
        CREATIONS.set(0);
        LOOKUPS.set(0);
    }

    @Override
    public URLStreamHandler createURLStreamHandler(String protocol) {
        CREATIONS.incrementAndGet();
        return new URLStreamHandler() {
            @Override
            protected URLConnection openConnection(URL url) {
                return null;
            }

            @Override
            protected synchronized InetAddress getHostAddress(URL url) {
                LOOKUPS.incrementAndGet();
                return null;
            }
        };
    }
}
