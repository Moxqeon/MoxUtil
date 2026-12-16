package extensions.java.lang.Object;

import manifold.ext.rt.api.Extension;
import manifold.ext.rt.api.This;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Extension
public final class ObjectExtension {
    private ObjectExtension() {
        throw new UnsupportedOperationException("Utility class");
    }

    @Nullable
    public static <T> T castAs(@This Object obj, @NotNull Class<T> type) {
        return obj!=null ? type.cast(obj) : null;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public static <T> T cast(@This Object obj) {
        return  obj!=null ? (T) obj : null;
    }
}
