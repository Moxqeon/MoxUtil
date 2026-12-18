package org.moxqeon.util;

import manifold.util.ReflectUtil;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.api.SQLSynthetic;
import org.moxqeon.api.serialize.StringSerializable;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * SQL 语句生成工具类，根据类结构生成建表、插入、查询等 SQL 语句。
 */
public final class SQLUtil {
    private SQLUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    @NotNull
    public static String sqliteCreateTable(@NotNull Class<?> clazz, @NotNull String primaryKey) {
        StringBuilder fields = new StringBuilder();
        List<ReflectUtil.FieldRef> fieldRefs = ReflectUtil.fields(clazz, (Predicate<ReflectUtil.FieldRef>) fieldRef -> !fieldRef.isStatic());
        for (ReflectUtil.FieldRef fieldRef : fieldRefs) {
            Field field = fieldRef.getField();
            if (field.isAnnotationPresent(SQLSynthetic.class)) continue;
            String fieldName = field.getName();
            String fieldType = field.getType().getSimpleName();
            String type = switch (fieldType) {
                case "String" -> "VARCHAR(256)";
                case "Integer", "int", "Long", "long" -> "INTEGER";
                case "Double", "double", "Float", "float" -> "REAL";
                case "Boolean", "boolean" -> "BOOLEAN";
                default -> throw new RuntimeException("Invalid field type");
            };
            if (primaryKey.equals(fieldName)) {
                fields.append(StringUtil.camelToSnake(fieldName)).append(' ').append(type).append(" PRIMARY KEY, ");
            } else {
                fields.append(StringUtil.camelToSnake(fieldName)).append(' ').append(type).append(", ");
            }
        }
        return "CREATE TABLE IF NOT EXISTS " + StringUtil.camelToSnake(clazz.getSimpleName()) +
                "(" + trimLast(fields, 2) + ")";
    }

    @NotNull
    public static String sqliteInsert(@NotNull Object obj) {
        Class<?> tClass = obj.getClass();
        StringBuilder fields = new StringBuilder();
        List<ReflectUtil.LiveFieldRef> fieldRefs = ReflectUtil.fields(obj, fieldRef -> !fieldRef.isStatic());
        for (ReflectUtil.LiveFieldRef fieldRef : fieldRefs) {
            Field field = fieldRef.getField();
            if (field.isAnnotationPresent(SQLSynthetic.class)) continue;
            if ("String".equals(field.getType().getSimpleName())) {
                fields.append("\"").append(fieldRef.get()).append("\", ");
            }
        }
        return "INSERT OR REPLACE INTO " + StringUtil.camelToSnake(tClass.getSimpleName()) +
                " VALUES(" + trimLast(fields, 2) + ")";
    }

    @NotNull
    public static String sqliteQuery(@NotNull Class<?> clazz) {
        return "SELECT * FROM " + StringUtil.camelToSnake(clazz.getSimpleName());
    }

    @NotNull
    public static <K extends StringSerializable, V extends StringSerializable> String sqliteCreateMap(
            @NotNull String name,
            @NotNull Map.Entry<Class<K>, Class<V>> pair,
            @NotNull Map.Entry<Boolean, Boolean> notNull) {
        String[] notNullSign = new String[]{
                notNull.getKey() ? "NOT NULL" : "",
                notNull.getValue() ? "NOT NULL" : ""
        };
        return "CREATE TABLE IF NOT EXISTS " + name + "(" +
                StringUtil.camelToSnake(pair.getKey().getSimpleName()) + " TEXT " + notNullSign[0] + ", " +
                StringUtil.camelToSnake(pair.getValue().getSimpleName()) + " TEXT " + notNullSign[1] + ")";
    }

    private static String trimLast(@NotNull StringBuilder builder, int count) {
        return builder.substring(0, Math.max(0, builder.length() - count));
    }
}