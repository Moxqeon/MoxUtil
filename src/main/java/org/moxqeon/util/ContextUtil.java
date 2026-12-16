package org.moxqeon.util;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.moxqeon.module.script.JavaScriptFunction;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;
import org.openjdk.nashorn.internal.runtime.Undefined;

import javax.script.ScriptContext;

public final class ContextUtil {
    private ContextUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    @Nullable public static <T> T get(@NotNull ScriptContext context, @NotNull String varName) {
        Object engineVar = context.getBindings(ScriptContext.ENGINE_SCOPE).get(varName);
        if (engineVar instanceof Undefined) {
            Object globalVar = context.getBindings(ScriptContext.ENGINE_SCOPE).get(varName);
            if (globalVar instanceof Undefined) return null;
            return globalVar.cast();
        }
        return engineVar.cast();
    }

    @Nullable public static <T> T get(@NotNull ScriptContext context, @NotNull String varName, @NotNull Class<T> type) {
        Object engineVar = context.getBindings(ScriptContext.ENGINE_SCOPE).get(varName);
        if (engineVar instanceof Undefined) {
            Object globalVar = context.getBindings(ScriptContext.ENGINE_SCOPE).get(varName);
            if (globalVar instanceof Undefined) return null;
            return globalVar.castAs(type);
        }
        return engineVar.castAs(type);
    }

    @NotNull public static <T> T getOrDefault(@NotNull ScriptContext context, @NotNull String varName, @NotNull T defaultValue) {
        T result = get(context, varName);
        return result != null ? result : defaultValue;
    }

    @NotNull public static <T> T getOrDefault(@NotNull ScriptContext context, @NotNull String varName, @NotNull Class<T> type, @NotNull T defaultValue) {
        T result = get(context, varName, type);
        return result != null ? result : defaultValue;
    }

    @Nullable public static JavaScriptFunction getFunction(@NotNull ScriptContext context, @NotNull String functionName) {
        ScriptObjectMirror functionObj = get(context, functionName, ScriptObjectMirror.class);
        return functionObj != null ? new JavaScriptFunction(functionObj) : null;
    }
}
