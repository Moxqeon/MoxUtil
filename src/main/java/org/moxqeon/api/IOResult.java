package org.moxqeon.api;

import org.jetbrains.annotations.Nullable;

import java.io.IOException;

/**
 * IO 操作结果，封装成功标志与可能出现的异常。
 */
public final class IOResult {
    public static final IOResult SUCCESS = new IOResult();
    public static final IOResult FAIL = new IOResult(null);

    private final boolean success;
    @Nullable
    private final IOException exception;

    public IOResult(boolean success) {
        this.success = success;
        this.exception = null;
    }

    public IOResult() {
        this.success = true;
        this.exception = null;
    }

    public IOResult(@Nullable IOException exception) {
        this.success = false;
        this.exception = exception;
    }

    public boolean success() {
        return success;
    }

    @Nullable
    public IOException getException() {
        return success ? null : exception;
    }
}