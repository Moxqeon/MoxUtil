package org.moxqeon.module.script;

import jdk.dynalink.beans.StaticClass;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Engine;
import org.graalvm.polyglot.HostAccess;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

/**
 * GraalVM JavaScript 引擎封装，提供类/对象导入、脚本编译与变量取值等能力。
 *
 * @param <T> 用于标识上下文的键类型
 */
public abstract class ProxyEngine<T> {
    protected final Engine jsEngine = Engine.create("js");
    private final HostAccess hostAccess = HostAccess.newBuilder().allowPublicAccess(true).build();
    protected final Context.Builder builder = Context.newBuilder("js").engine(jsEngine).allowHostAccess(hostAccess).allowHostClassLookup(className -> true);
    protected final Map<String, Object> globalObjects = new HashMap<>();
    protected final Map<T, Context> contexts = new HashMap<>();

    public ProxyEngine() {

        globalObjects.put("Tool", JavaScriptTool.class);
        globalObjects.put("engine", this);
    }

    /**
     * 导入类到全局上下文中
     *
     * @param clazz 要导入的类
     */
    public void importClass(@NotNull Class<?> clazz) {
        globalObjects.put(clazz.getSimpleName(), StaticClass.forClass(clazz));
    }

    /**
     * 导入类到全局上下文中
     *
     * @param name      类的名称
     * @param className 类的全限定名
     * @throws ClassNotFoundException 如果类未找到
     */
    public void importClass(@NotNull String name, @NotNull String className) throws ClassNotFoundException {
        globalObjects.put(name, StaticClass.forClass(Class.forName(className)));
    }

    /**
     * 创建一个可持续的上下文
     *
     * @param key 上下文的关联键
     * @return 新的上下文
     */
    public Context startContext(@NotNull T key) {
        Context context = builder.build();
        for (Map.Entry<String, Object> entry : globalObjects.entrySet())
            context.getBindings("js").putMember(entry.getKey(), entry.getValue());
        contexts.put(key, context);
        return context;
    }

    /**
     * 创建临时的上下文
     *
     * @return 临时上下文
     */
    public Context createContext() {
        Context context = builder.build();
        for (Map.Entry<String, Object> entry : globalObjects.entrySet())
            context.getBindings("js").putMember(entry.getKey(), entry.getValue());
        return context;
    }

    /**
     * 关闭上下文
     *
     * @param key   上下文的关联键
     * @param force 是否停止任务并强制关闭
     */
    public void stopContext(@NotNull T key, boolean force) {
        Context context = contexts.get(key);
        context.close(force);
        contexts.remove(key);
    }

    /**
     * 获取上下文
     *
     * @param key 上下文的关联键
     * @return 上下
     */
    @NotNull public Context get(@NotNull T key) {
        return contexts.get(key);
    }

}