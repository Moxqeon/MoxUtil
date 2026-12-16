package org.moxqeon.module.script;

import com.google.common.base.Preconditions;
import jdk.dynalink.beans.StaticClass;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.MoxUtil;
import org.openjdk.nashorn.api.scripting.NashornScriptEngine;
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;

import javax.script.ScriptContext;
import javax.script.ScriptException;
import javax.script.SimpleBindings;
import javax.script.SimpleScriptContext;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GraalVM JavaScript 引擎封装，提供类/对象导入、脚本编译与变量取值等能力。
 *
 * @param <T> 用于标识上下文的键类型
 */
public abstract class ProxyEngine<T> {
    protected final ClassLoader loader;
    protected final NashornScriptEngine engine;
    protected final Map<T, ScriptContext> contexts;

    public ProxyEngine(@NotNull Class<?> clazz) {
        loader = clazz.getClassLoader();
        engine = (NashornScriptEngine) new NashornScriptEngineFactory().getScriptEngine(clazz.getClassLoader());
        engine.setBindings(new SimpleBindings(), ScriptContext.GLOBAL_SCOPE);
        importClass("Tool", JavaScriptTool.class);
        importGlobalObject("engine", this);
        contexts = new LinkedHashMap<>();
    }

    public ProxyEngine() {
        this(MoxUtil.class);
    }

    /**
     * 导入类到全局上下文中
     *
     * @param clazz 要导入的类
     */
    public void importClass(@NotNull Class<?> clazz) {
        engine.getBindings(ScriptContext.GLOBAL_SCOPE).put(clazz.getSimpleName(), StaticClass.forClass(clazz));
    }

    /**
     * 导入类到全局上下文中
     *
     * @param name      类的名称
     * @param className 类的全限定名
     * @throws ClassNotFoundException 如果类未找到
     */
    public void importClass(@NotNull String name, @NotNull String className) throws ClassNotFoundException {
        engine.getBindings(ScriptContext.GLOBAL_SCOPE).put(name, StaticClass.forClass(Class.forName(className, false, loader)));
    }

    public void importClass(@NotNull String name, @NotNull Class<?> clazz) {
        engine.getBindings(ScriptContext.GLOBAL_SCOPE).put(name, StaticClass.forClass(clazz));
    }

    public void importClass(@NotNull Map<String, String> importMap) throws ClassNotFoundException {
        for (Map.Entry<String, String> entry : importMap.entrySet()) {
            importClass(entry.getKey(), entry.getValue());
        }
    }

    public void importGlobalObject(@NotNull String name, @NotNull Object value) {
        engine.getBindings(ScriptContext.GLOBAL_SCOPE).put(name, value);
    }

    public void runScript(@NotNull ScriptContext context, @NotNull File jsFile) {
        Preconditions.checkArgument(jsFile.getName().endsWith(".js"));
        try {
            engine.compile(new FileReader(jsFile, StandardCharsets.UTF_8)).eval(context);
        } catch (ScriptException | IOException e) {
            throw new RuntimeException(e);
        }
    }


    public void runScript(@NotNull T key, @NotNull File jsFile) {
        runScript(getOrCreateContext(key), jsFile);
    }

    public ScriptContext getOrCreateContext(@NotNull T key) {
        return contexts.containsKey(key) ? contexts.get(key) : createContext(key);
    }

    public void discardContext(@NotNull T key) {
        contexts.remove(key);
    }

    protected ScriptContext createContext(@NotNull T key) {
        ScriptContext context = new SimpleScriptContext();
        context.setBindings(engine.createBindings(), ScriptContext.ENGINE_SCOPE);
        context.setBindings(engine.getContext().getBindings(ScriptContext.GLOBAL_SCOPE), ScriptContext.GLOBAL_SCOPE);
        return context;
    }
}