package extensions.java.lang.String;

import manifold.ext.rt.api.ExtensionSource;
import org.moxqeon.util.DateFormatUtil;

@ExtensionSource(source = DateFormatUtil.class) public final class DateFormatExtension {
    private DateFormatExtension() {
        throw new UnsupportedOperationException("Utility class");
    }
}
