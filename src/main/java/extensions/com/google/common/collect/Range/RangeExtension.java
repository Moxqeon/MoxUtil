package extensions.com.google.common.collect.Range;

import manifold.ext.rt.api.ExtensionSource;
import org.moxqeon.util.RangeUtil;

@ExtensionSource(source = RangeUtil.class) public final class RangeExtension {
    private RangeExtension() {
        throw new UnsupportedOperationException("Utility class");
    }
}
