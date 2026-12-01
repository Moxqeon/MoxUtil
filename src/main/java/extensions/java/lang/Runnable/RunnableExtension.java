package extensions.java.lang.Runnable;

import manifold.ext.rt.api.ExtensionSource;
import org.moxqeon.util.SystemUtil;

@ExtensionSource(source = SystemUtil.class) public final class RunnableExtension {
    private RunnableExtension() {
        throw new UnsupportedOperationException("Utility class");
    }
}
