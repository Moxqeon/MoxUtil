package org.moxqeon.util;

import manifold.util.ReflectUtil;
import org.jetbrains.annotations.NotNull;

/**
 * 枚举工具类，提供枚举全部名称的反射获取能力。
 */
public final class EnumUtil {
    private EnumUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static String[] allNames(@NotNull Class<?> enumClass) {
        ReflectUtil.MethodRef valuesMethod = ReflectUtil.method(enumClass, "values");
        Object[] enums = (Object[]) valuesMethod.invoke(null);
        int length = enums.length;
        String[] array = new String[length];
        int i = 0;
        for (Object anEnum : enums) {
            array[i] = (String) ReflectUtil.method(enumClass, enumClass.isAssignableFrom(Enum.class) ? "name" : "displayName").invoke(anEnum);
            i++;
        }
        return array;
    }
}