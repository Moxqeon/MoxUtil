package org.moxqeon.util;

import com.google.common.base.Preconditions;
import com.google.common.collect.Range;
import com.google.gson.JsonObject;
import manifold.ext.rt.api.Extension;
import manifold.ext.rt.api.This;
import org.apache.commons.codec.digest.DigestUtils;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.api.compound.Compound;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 字符串处理工具类，涵盖正则查找、大小写转换、随机占位、哈希、进制转换等功能。
 */
public final class StringUtil {
    private StringUtil() {
        throw new IllegalStateException();
    }

    private static final String HEX_CHARS = "0123456789abcdef";
    private static final char[] CHINESE_NUMBERS = {'零', '壹', '贰', '叁', '肆', '伍', '陆', '柒', '捌', '玖'};

    @NotNull
    public static List<String> find(@NotNull String str, @NotNull String regex) {
        final List<String> result = new ArrayList<>();
        final Matcher matcher = Pattern.compile(regex).matcher(str);
        while (matcher.find())
            result.add(matcher.group());
        return result;
    }

    public static int count(@NotNull String str, @NotNull String regex) {
        return (str.split(regex)).length - 1;
    }

    @NotNull
    public static String replaceLast(@NotNull String str, @NotNull String regex, @NotNull String replacement) {
        if (str.endsWith(regex))
            return str.substring(0, str.length() - regex.length());
        int index = replacement.lastIndexOf(regex);
        if (index == -1)
            return str;
        return str.substring(0, index) + replacement + str.substring(index);
    }

    @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
    @NotNull
    public static String replaceRandomInt(@NotNull String str) {
        Random random = new Random();
        List<String> randomInts = find(str, "<random:-?\\d+~-?\\d+>");
        List<String> randomExpectedInts = find(str, "<random:-?\\d+~-?\\d+:\\d+>");
        for (String randomInt : randomInts) {
            final Compound compound = new Compound(randomInt.substring(8, randomInt.length() - 1), "~");
            final int min = Integer.parseInt(compound.get(0));
            final int max = Integer.parseInt(compound.get(1));
            str = str.replaceFirst(randomInt, String.valueOf(MathUtil.nextInt(random, min, max)));
        }
        for (String randomExpectedInt : randomExpectedInts) {
            final String[] temp = randomExpectedInt.substring(8, randomExpectedInt.length() - 1).split("~");
            final Compound compound = new Compound(temp[0], "~");
            final int min = Integer.parseInt(compound.get(0));
            final int max = Integer.parseInt(compound.get(1));
            final int expect = Integer.parseInt(temp[1]);
            str = str.replaceFirst(randomExpectedInt, String.valueOf(MathUtil.nextInt(random, min, max, expect)));
        }
        return str;
    }

    public static boolean containsRandomInt(@NotNull String str) {
        return (str.contains("<random:-?\\d+~-?\\d+>") || str.contains("<random:-?\\d+~-?\\d+:\\d+>"));
    }

    public static boolean isUpperCase(@NotNull String str) {
        return str.toUpperCase().equals(str);
    }

    public static boolean isLowerCase(@NotNull String str) {
        return str.toLowerCase().equals(str);
    }

    public static boolean isSnakeCase(@NotNull String str) {
        return str.matches("[a-z_0-9]+");
    }

    public static boolean isCamelCase(@NotNull String str) {
        return str.matches("[A-Za-z0-9]+");
    }

    @NotNull
    public static String camelToSnake(@NotNull String str) {
        if (isSnakeCase(str))
            return str;
        List<String> camelList = find(str, "[A-Z]");
        for (String camel : camelList)
            str = str.replaceFirst(camel, "_" + camel.toLowerCase());
        return (str.charAt(0) == '_') ? str.substring(1) : str;
    }

    @NotNull
    public static String snakeToCamel(@NotNull String str) {
        if (isCamelCase(str))
            return str;
        List<String> snakeList = find(str, "_[a-z]");
        for (String snake : snakeList)
            str = str.replaceFirst(snake, snake.substring(1).toUpperCase());
        return str;
    }

    public static boolean isPositiveLong(@NotNull String str) {
        return str.matches("\\+?\\d+");
    }

    public static boolean isLong(@NotNull String str) {
        return str.matches("[-|+]?\\d+");
    }

    public static boolean isPositiveDouble(@NotNull String str) {
        return str.matches("\\+?\\d+(\\.\\d+)?");
    }

    public static boolean isDouble(@NotNull String str) {
        return str.matches("[-|+]?\\d+(\\.\\d+)?");
    }

    public static int parseHex(@NotNull String str) {
        Preconditions.checkArgument((str.length() == 6), "Invalid hex length");
        Preconditions.checkArgument(str.matches("[0-9A-Fa-f]+"), "Invalid hex format");
        return Integer.parseInt(str, 16);
    }

    @SuppressWarnings("deprecation")
    @NotNull
    public static JsonObject toJson(@NotNull String str) {
        return JsonUtil.PARSER.parse(str).getAsJsonObject();
    }

    @NotNull
    public static Range<Integer> asIntRange(@NotNull String str) {
        final String[] tmp = str.split("~");
        Preconditions.checkArgument(tmp.length < 3);
        return Range.closed(Integer.parseInt(tmp[0]), Integer.parseInt(tmp.length == 2 ? tmp[1] : tmp[0]));
    }

    @NotNull
    public static Range<Double> asDoubleRange(@NotNull String str) {
        final String[] tmp = str.split("~");
        Preconditions.checkArgument(tmp.length < 3);
        return Range.closed(Double.parseDouble(tmp[0]), Double.parseDouble(tmp.length == 2 ? tmp[1] : tmp[0]));
    }

    public static String hash(@NotNull String str, @NotNull String algorithm) {
        return switch (algorithm.toUpperCase()) {
            case "MD2" -> DigestUtils.md2Hex(str);
            case "MD5" -> DigestUtils.md5Hex(str);
            case "SHA-1" -> DigestUtils.sha1Hex(str);
            case "SHA-256" -> DigestUtils.sha256Hex(str);
            case "SHA-512" -> DigestUtils.sha512Hex(str);
            default -> throw new IllegalArgumentException();
        };
    }

    public static String randomHex(int length) {
        StringBuilder stringBuilder = new StringBuilder(length);
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            stringBuilder.append(HEX_CHARS.charAt(random.nextInt(16)));
        }
        return stringBuilder.toString();
    }

    public static int alphabet2Int(@NotNull String alphabet) {
        int result = 0;
        char[] chars = alphabet.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            int power = (int) Math.pow(26, chars.length - i - 1);
            result += (chars[i] - 'A' + 1) * power;
        }
        return result;
    }

    public static String toString(int i, int digitNumber) {
        StringBuilder str = new StringBuilder(String.valueOf(i));
        while (str.length() < digitNumber) {
            str.insert(0, "0");
        }
        return str.toString();
    }

    public static String toChineseUpper(long number) {
        return toChineseUpper((int) number);
    }

    public static String toChineseUpper(int number) {
        Preconditions.checkArgument(number >= 0);
        if (number == 0)
            return String.valueOf(CHINESE_NUMBERS[0]);
        else {
            StringBuilder result = new StringBuilder();
            while (number > 0) {
                int digit = number % 10;
                result.insert(0, CHINESE_NUMBERS[digit]);
                number /= 10;
            }
            return result.toString();
        }
    }

    public static boolean isChineseChar(char c) {
        return (c >= '\u4e00' && c <= '\u9fff') || (c >= '\u3400' && c <= '\u4dbf');
    }
}