package extensions.java.lang.String;

import manifold.ext.rt.api.ExtensionSource;
import org.moxqeon.util.EncodeUtil;

@ExtensionSource(source = EncodeUtil.class) public final class EncodeExtension {
    private EncodeExtension() {
        throw new UnsupportedOperationException("Utility class");
    }
}
