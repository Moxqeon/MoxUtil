package org.moxqeon.module.script;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;
import org.openjdk.nashorn.internal.runtime.Undefined;

public final class JavaScriptFunction {
    private final ScriptObjectMirror functionObj;


    public JavaScriptFunction(@NotNull ScriptObjectMirror functionObj) {
        Preconditions.checkArgument(functionObj.isFunction(), "Script object must be a function");
        this.functionObj = functionObj;
    }

    public <T> T invoke(@Nullable Object... args) {
        Object result = functionObj.call(null, args);
        return result instanceof Undefined ? null : result.cast();
    }
}
