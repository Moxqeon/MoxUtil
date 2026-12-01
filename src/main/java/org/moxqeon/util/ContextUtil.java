package org.moxqeon.util;

import jdk.dynalink.beans.StaticClass;
import org.graalvm.polyglot.Context;
import org.jetbrains.annotations.NotNull;

public final class ContextUtil {
    private ContextUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static void importObject(@NotNull Context context, @NotNull String varName, @NotNull Object value) {
        context.getBindings("js").putMember(varName, value);
    }

    public static void importClass(@NotNull Context context, @NotNull Class<?> clazz) {
        importClass(context, clazz.getSimpleName(), clazz);
    }

    public static void importClass(@NotNull Context context, @NotNull String className, @NotNull Class<?> clazz) {
        importObject(context, className, StaticClass.forClass(clazz));
    }

    public static void importClass(@NotNull Context context, @NotNull String varName, @NotNull String className) throws ClassNotFoundException {
        importClass(context, varName, Class.forName(className));
    }
}
