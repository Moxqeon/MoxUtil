package extensions.java.lang.String;

import manifold.ext.rt.api.ExtensionSource;
import org.moxqeon.util.SystemUtil;

@ExtensionSource(source = SystemUtil.class) public final class SystemExtension {
    private SystemExtension() {
        throw new UnsupportedOperationException("Utility class");
    }
}
