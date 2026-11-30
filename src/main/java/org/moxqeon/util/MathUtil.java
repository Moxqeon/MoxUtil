package org.moxqeon.util;

import com.google.common.base.Preconditions;
import com.google.common.collect.Range;
import manifold.ext.rt.api.Extension;
import manifold.ext.rt.api.This;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

/**
 * 数学计算工具类，提供范围判断、随机数、取整、概率等计算方法。
 */

public final class MathUtil {
    private MathUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static <N extends Number> boolean isInRange(@NotNull N random, @NotNull N min, @NotNull N max) {
        return Range.closed(min.doubleValue(), max.doubleValue()).contains(random.doubleValue());
    }

    public static int nextInt(@NotNull Random random, int min, int max, int expect) {
        Preconditions.checkArgument(isInRange(expect, min, max), "Invalid expectation in range");
        if (chance((float) (max - expect) / (max - min)))
            return random.nextInt(min, expect);
        else
            return random.nextInt(expect, max);
    }

    public static float nextFloat(@NotNull Random random, float min, float max) {
        return random.nextFloat() * (max - min) + min;
    }

    public static float nextFloat(@NotNull Random random, float min, float max, float expect) {
        Preconditions.checkArgument(isInRange(expect, min, max), "Invalid expectation in range");
        if (chance((max - expect) / (max - min)))
            return random.nextFloat(min, expect);
        else
            return random.nextFloat(expect, max);
    }

    public static double nextDouble(@NotNull Random random, double min, double max) {
        return random.nextDouble() * (max - min) + min;
    }

    public static double nextDouble(@NotNull Random random, double min, double max, double expect) {
        Preconditions.checkArgument(isInRange(expect, min, max), "Invalid expectation in range");
        if (chance((max - expect) / (max - min)))
            return random.nextDouble(min, expect);
        else
            return random.nextDouble(expect, max);
    }

    public static double sinWithDegree(double sin) {
        return Math.sin(sin / 180.0D * Math.PI);
    }

    public static double cosWithDegree(double cos) {
        return Math.cos(cos / 180.0D * Math.PI);
    }

    public static double tanWithDegree(double tan) {
        return Math.tan(tan / 180.0D * Math.PI);
    }

    public static boolean chance(@NotNull Float chance) {
        return (Math.random() < chance);
    }

    public static boolean chance(@NotNull Double chance) {
        return (Math.random() < chance);
    }

    public static boolean chance(int chance, int total) {
        return new Random().nextInt(total) < chance;
    }

    public static int floor(@NotNull Float aFloat) {
        float f = aFloat;
        int i = (int) f;
        return (f < i) ? (i - 1) : i;
    }

    public static int ceil(@NotNull Float aFloat) {
        float f = aFloat;
        int i = (int) f;
        return (i < f) ? (i + 1) : i;
    }

    public static int floor(@NotNull Double aDouble) {
        double d = aDouble;
        int i = (int) d;
        return (d < i) ? (i - 1) : i;
    }

    public static int ceil(@NotNull Double aDouble) {
        double d = aDouble;
        int i = (int) d;
        return (i < d) ? (i + 1) : i;
    }

    public static int clamp(int i, int i1, int i2) {
        Preconditions.checkArgument(i1 < i2);
        if (i < i1)
            return i1;
        else
            return Math.min(i, i2);
    }
}