package extensions.java.lang.String;

import manifold.ext.rt.api.ExtensionSource;
import org.moxqeon.util.StringUtil;

@ExtensionSource(source = StringUtil.class) public final class StringExtension {
    private StringExtension() {
        throw new UnsupportedOperationException("Utility class");
    }
}
