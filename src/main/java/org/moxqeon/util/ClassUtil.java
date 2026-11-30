package org.moxqeon.util;

import org.jetbrains.annotations.NotNull;

/**
 * 类名工具对象，提供类名格式转换能力。
 */
public final class ClassUtil {
    private ClassUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    @NotNull
    public static String dot2Slash(@NotNull String className) {
        return className.replace(".", "/");
    }
}