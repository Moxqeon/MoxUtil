package extensions.com.google.gson.JsonObject;

import manifold.ext.rt.api.ExtensionSource;
import org.moxqeon.util.JsonUtil;

@ExtensionSource(source = JsonUtil.class) public final class JsonObjectExtension {
    private JsonObjectExtension() {
        throw new UnsupportedOperationException("Utility class");
    }
}
