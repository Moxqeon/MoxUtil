package org.moxqeon.util;

import com.google.common.collect.Range;
import manifold.ext.rt.api.Extension;
import manifold.ext.rt.api.This;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

/**
 * 区间（Range）随机取值工具类。
 */
public final class RangeUtil {
    private RangeUtil() {
        throw new IllegalStateException();
    }

    public static int randomInt(@NotNull Range<Integer> range) {
        final int min = range.lowerEndpoint();
        final int max = range.upperEndpoint();
        return new Random().nextInt(min, max);
    }

    public static int randomInt(@NotNull Range<Integer> range, int expect) {
        final int min = range.lowerEndpoint();
        final int max = range.upperEndpoint();
        return new Random().nextInt(min, max, expect);
    }

    public static float randomFloat(@NotNull Range<Float> range) {
        final float min = range.lowerEndpoint();
        final float max = range.upperEndpoint();
        return new Random().nextFloat(min, max);
    }

    public static float randomFloat(@NotNull Range<Float> range, float expect) {
        final float min = range.lowerEndpoint();
        final float max = range.upperEndpoint();
        return new Random().nextFloat(min, max, expect);
    }

    public static double randomDouble(@NotNull Range<Double> range) {
        final double min = range.lowerEndpoint();
        final double max = range.upperEndpoint();
        return new Random().nextDouble(min, max);
    }

    public static double randomDouble(@NotNull Range<Double> range, double expect) {
        final double min = range.lowerEndpoint();
        final double max = range.upperEndpoint();
        return new Random().nextDouble(min, max, expect);
    }
}