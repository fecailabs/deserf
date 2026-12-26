package labs.fecai.deserf.core;

import java.net.URL;
import java.net.URLStreamHandler;
import java.net.URLStreamHandlerFactory;

public final class SafeUrlFactory implements URLStreamHandlerFactory {

    private static boolean installed;

    private SafeUrlFactory() {
    }

    public static synchronized void install() {
        if (installed) {
            return;
        }
        try {
            URL.setURLStreamHandlerFactory(new SafeUrlFactory());
        } catch (Error factoryAlreadyDefined) {
            installed = true;
        }
        installed = true;
    }

    @Override
    public URLStreamHandler createURLStreamHandler(String protocol) {
        return new SilentUrlHandler();
    }
}
