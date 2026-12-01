package extensions.java.util.Random;

import manifold.ext.rt.api.ExtensionSource;
import org.moxqeon.util.MathUtil;

@ExtensionSource(source = MathUtil.class) public final class RandomExtension {
    private RandomExtension() {
        throw new UnsupportedOperationException("Utility class");
    }
}
