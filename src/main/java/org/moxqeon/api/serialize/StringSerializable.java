package org.moxqeon.api.serialize;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * 字符串序列化接口，提供序列化与反序列化能力。
 */
public interface StringSerializable {
    Map<Class<?>, Method> METHOD_CACHE = new HashMap<>();

    @NotNull String serialize();

    static <T> T deserialize(String s, Class<T> tClass) {
        try {
            Method deserialize;
            if (METHOD_CACHE.containsKey(tClass)) deserialize = METHOD_CACHE.get(tClass);
            else {
                deserialize = tClass.getDeclaredMethod("deserialize", String.class);
                METHOD_CACHE.put(tClass, deserialize);
            }
            return deserialize.invoke(null, s).castAs(tClass);
        } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}