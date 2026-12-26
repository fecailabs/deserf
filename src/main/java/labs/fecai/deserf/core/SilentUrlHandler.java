package labs.fecai.deserf.core;

import java.net.InetAddress;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;

public final class SilentUrlHandler extends URLStreamHandler {

    @Override
    protected URLConnection openConnection(URL url) {
        return null;
    }

    @Override
    protected synchronized InetAddress getHostAddress(URL url) {
        return null;
    }
}
