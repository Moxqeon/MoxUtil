package org.moxqeon.util;

import com.google.common.base.Preconditions;
import com.google.common.collect.Range;
import com.google.gson.JsonObject;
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
        throw new UnsupportedOperationException("Utility class");
    }

    private static String HEX_CHARS = "0123456789abcdef";

    private static final Pattern RANDOM_INT_PATTERN = Pattern.compile("<random:-?\\d+~-?\\d+(:\\d+)?>");

    @NotNull
    public static List<String> find(@NotNull String str, @NotNull String regex) {
        List<String> result = new ArrayList<>();
        Matcher matcher = Pattern.compile(regex).matcher(str);
        while (matcher.find())
            result.add(matcher.group());
        return result;
    }

    public static int count(@NotNull String str, @NotNull String regex) {
        return (str.split(regex)).length - 1;
    }


    @NotNull
    public static String replaceLast(@NotNull String str, @NotNull String regex, @NotNull String replacement) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(str);
        int lastStart = -1;
        int lastEnd = -1;
        while (matcher.find()) {
            lastStart = matcher.start();
            lastEnd = matcher.end();
        }
        if (lastStart == -1)
            return str;
        return str.substring(0, lastStart) + replacement + str.substring(lastEnd);
    }

    @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
    @NotNull
    public static String replaceRandomInt(@NotNull String str) {
        Random random = new Random();
        List<String> randomInts = find(str, "<random:-?\\d+~-?\\d+>");
        List<String> randomExpectedInts = find(str, "<random:-?\\d+~-?\\d+:\\d+>");
        for (String randomInt : randomInts) {
            Compound compound = new Compound(randomInt.substring(8, randomInt.length() - 1), "~");
            int min = Integer.parseInt(compound.get(0));
            int max = Integer.parseInt(compound.get(1));
            str = str.replaceFirst(randomInt, String.valueOf(random.nextInt(min, max)));
        }
        for (String randomExpectedInt : randomExpectedInts) {
            String[] temp = randomExpectedInt.substring(8, randomExpectedInt.length() - 1).split("~");
            Compound compound = new Compound(temp[0], "~");
            int min = Integer.parseInt(compound.get(0));
            int max = Integer.parseInt(compound.get(1));
            int expect = Integer.parseInt(temp[1]);
            str = str.replaceFirst(randomExpectedInt, String.valueOf(MathUtil.nextInt(random, min, max, expect)));
        }
        return str;
    }

    public static boolean containsRandomInt(@NotNull String str) {
        return RANDOM_INT_PATTERN.matcher(str).find();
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
    public static Range<Integer> parseAsIntRange(@NotNull String str) {
        String[] tmp = str.split("~");
        Preconditions.checkArgument(tmp.length < 3);
        return Range.closed(Integer.parseInt(tmp[0]), Integer.parseInt(tmp.length == 2 ? tmp[1] : tmp[0]));
    }

    @NotNull
    public static Range<Double> parseAsDoubleRange(@NotNull String str) {
        String[] tmp = str.split("~");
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
}