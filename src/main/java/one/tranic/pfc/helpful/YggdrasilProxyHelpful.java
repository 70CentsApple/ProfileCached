package one.tranic.pfc.helpful;

import one.tranic.pfc.ProfileCached;

import java.net.Proxy;

public final class YggdrasilProxyHelpful {
    private YggdrasilProxyHelpful() {}

    public static Proxy determineProxy(Proxy fallback) {
        // Keep the optional proxy integration independent of the build classpath.
        try {
            var reader = Class.forName("one.tranic.t.proxy.ProxyConfigReader");
            if (reader.getMethod("getProxy", Proxy.class).invoke(null, fallback) instanceof Proxy proxy) {
                return proxy;
            }
        } catch (ClassNotFoundException ignored) {
            // No optional proxy installed.
        } catch (ReflectiveOperationException e) {
            ProfileCached.LOGGER.warn("Could not read the optional proxy configuration", e);
        }
        return fallback;
    }
}
