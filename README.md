# MoxUtil

[![](https://jitpack.io/v/Moxqeon/MoxUtil.svg)](https://jitpack.io/#Moxqeon/MoxUtil)
[![Javadoc](https://img.shields.io/badge/Javadoc-online-brightgreen)](https://moxqeon.github.io/MoxUtil/javadoc)

一个基于 [Manifold](https://manifold.systems/) 的 Java 工具库。它把常用工具方法以**扩展方法**的形式挂载到 `String`、`Object`、`Random`、`File`、`Map`、`Range`、`JsonObject` 等标准类型上，让你能用 `value.method()` 的链式风格编写代码，而无需再写 `StringUtil.xxx(str)`。同时内置了字符串、文件、JSON、HTTP、编码、SQL、日期、反射等工具类，以及占位符、条件判定、上下文、加权随机、脚本引擎等封装。

---

## 环境要求

| 项目 | 版本 |
| --- | --- |
| Java | 17+（使用 Toolchain） |
| Gradle | 8.14.5（仓库自带 Wrapper） |

---

## 快速开始

### 引入依赖

MoxUtil 通过 [JitPack](https://jitpack.io/#Moxqeon/MoxUtil) 分发。扩展方法依赖 Manifold 的编译期注解处理器，需在编译配置中加入 `-Xplugin:Manifold`：

```groovy
repositories {
    maven {
        name = "Aliyun"
        url = "https://maven.aliyun.com/repository/public"
    }
    maven {
        name = "JitPack"
        url = "https://jitpack.io"
    }
    mavenCentral()
}

dependencies {
    // MoxUtil
    implementation("com.github.Moxqeon:MoxUtil:1.x.x")

    // Manifold 运行时（扩展方法依赖）

    annotationProcessor("systems.manifold:manifold-props:2026.1.16")
    annotationProcessor("systems.manifold:manifold-strings:2026.1.16")
    annotationProcessor("systems.manifold:manifold-ext:2026.1.16")
}

tasks.withType(JavaCompile).configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs += ["-Xplugin:Manifold"]
}
```

> 扩展方法依赖 Manifold 的编译期注解处理器（`-Xplugin:Manifold`），请确保编译配置正确。

### 本地构建

```bash
# Windows
./gradlew.bat jar

# 发布到本地 Maven 仓库
./gradlew.bat publishMavenJavaPublicationToMavenLocal
```

---

## 包结构

```
src/main/java/
├── extensions/                          # Manifold 扩展方法定义
│   ├── java/
│   │   ├── lang/
│   │   │   ├── Object/                  # ObjectExtension
│   │   │   ├── Runnable/                # RunnableExtension
│   │   │   └── String/                  # String / System / Http / Encode / DateFormat
│   │   ├── util/
│   │   │   ├── Map/                     # MapExtension
│   │   │   └── Random/                  # RandomExtension
│   │   └── io/File/                     # FileExtension
│   ├── com/google/
│   │   ├── common/collect/Range/        # RangeExtension
│   │   └── gson/JsonObject/             # JsonObjectExtension
│   └── javax/script/ScriptContext/      # ScriptContextExtension
└── org/moxqeon/
    ├── MoxUtil.java                     # 日志门面
    ├── util/                            # 工具类
    ├── api/                             # 通用 API 抽象
    │   ├── asm/                         # ASM 字节码生成
    │   ├── compound/                    # 复合字符串
    │   ├── condition/                   # 条件判定
    │   ├── context/                     # 上下文
    │   ├── placeholder/                 # 占位符
    │   └── serialize/                   # 字符串序列化
    ├── module/                          # 功能模块
    │   ├── math/                        # 随机与权重
    │   ├── script/                      # JavaScript 引擎
    │   ├── sql/                         # SQL 类型
    │   └── zip/                         # ZIP 压缩
    └── slf4j/fix/                       # Logback 修复
```

---

## 扩展方法

扩展方法通过 Manifold 的 `@ExtensionSource`（或 `@Extension` + `@This`）把工具类中的静态方法“挂载”到目标类型上，第一个参数即接收者（`this`）。

| 扩展目标 | 扩展类 | 来源工具类 |
| --- | --- | --- |
| `java.lang.String` | `StringExtension` | `StringUtil` |
| `java.lang.String` | `SystemExtension` | `SystemUtil` |
| `java.lang.String` | `HttpExtension` | `HttpUtil` |
| `java.lang.String` | `EncodeExtension` | `EncodeUtil` |
| `java.lang.String` | `DateFormatExtension` | `DateFormatUtil` |
| `java.lang.Object` | `ObjectExtension` | 内置 `castAs` / `cast` |
| `java.lang.Runnable` | `RunnableExtension` | `SystemUtil` |
| `java.io.File` | `FileExtension` | `FileUtil` |
| `java.util.Random` | `RandomExtension` | `MathUtil` |
| `java.util.Map` | `MapExtension` | `MapUtil` |
| `com.google.common.collect.Range` | `RangeExtension` | `RangeUtil` |
| `com.google.gson.JsonObject` | `JsonObjectExtension` | `JsonUtil` |
| `javax.script.ScriptContext` | `ScriptContextExtension` | `ContextUtil` |

### 示例

```java
// —— String 扩展（StringUtil）——
"HelloWorld".camelToSnake();          // "hello_world"
"hello_world".snakeToCamel();         // "helloWorld"
"abc123".isLong();                    // true
"hello".find("l+");                   // ["ll"]
"<random:1~10>".replaceRandomInt();   // 将占位符替换为 [1,10) 随机整数
"FF0000".parseHex();                  // 16711680
"hello".hash("MD5");                  // MD5 摘要
"{\"a\":1}".toJson();                 // 解析为 JsonObject

// —— Object 扩展（ObjectExtension）——
obj.castAs(SomeClass.class);          // 类型安全的转换（null 安全）
obj.cast();                // 泛型强转

// —— Random 扩展（MathUtil）——
Random random = new Random();
random.nextInt(1, 10, 5);             // 带期望值的随机整数
random.nextDouble(0.0, 1.0);          // [0,1) 随机浮点
random.nextFloat(0.0f, 1.0f);         // [0,1) 随机浮点

// —— File 扩展（FileUtil）——
new File("test.txt").content();       // 读取文本内容
new File("test.txt").write("hi");     // 写入文本

// —— Map 扩展（MapUtil）——
map.get("key", String.class);                    // 类型安全的取值
map.getOrDefault("key", String.class, "default");

// —— Range 扩展（RangeUtil）——
Range.closed(1, 10).randomInt();      // 区间内随机整数

// —— JsonObject 扩展（JsonUtil）——
jsonObject.toPrettyString();          // 美化输出

// —— ScriptContext 扩展（ContextUtil）——
context.get("varName");                    // 从脚本上下文取值（类型强转）
context.get("varName", SomeClass.class);   // 从脚本上下文取值（类型安全）
context.getFunction("fun").invoke(args);    // 调用脚本函数
```

---

## 工具类（`org.moxqeon.util`）

| 工具类 | 说明 |
| --- | --- |
| `StringUtil` | 正则查找/统计、大小写/驼峰/蛇形转换、随机占位、哈希、进制/区间解析 |
| `MathUtil` | 范围判断、随机数（可带期望值）、三角函数（角度制）、概率、取整、夹取 |
| `FileUtil` | 文件/目录读写、复制、下载、哈希、递归遍历、清空删除、文件选择 |
| `JsonUtil` | Gson 封装、JSON 解析、合并、美化输出、键集合 |
| `HttpUtil` | GET/POST 请求、代理、JSON 响应解析、本地 HTTP 服务 |
| `EncodeUtil` | Base64、十六进制转换、MD5/SHA/CRC32/HmacSHA256 摘要 |
| `ListUtil` | 列表随机占位替换、统计、转换、类型安全取值 |
| `MapUtil` | Map 类型安全取值、汇总、求和 |
| `RangeUtil` | 区间（Guava `Range`）随机取值 |
| `DateFormatUtil` | 常用日期格式、日期解析 |
| `SQLUtil` | 根据类结构生成 SQLite 建表/插入/查询语句 |
| `SystemUtil` | 系统命令执行、线程休眠、简单异步运行 |
| `PrimitiveUtil` | 基本类型数组与包装类型数组互转 |
| `ClassUtil` | 类名格式转换（`.` → `/`） |
| `EnumUtil` | 反射获取枚举全部名称 |
| `DataUtil` | 字节数组反转 |
| `StreamUtil` | 按缓冲区读取输入流 |
| `StringBuilderUtil` | 字符串首尾包裹 |
| `ZipUtil` | 字节数组的 deflate 压缩 / inflate 解压 |
| `ContextUtil` | ScriptContext 取值与脚本函数封装 |

---

## 通用 API（`org.moxqeon.api`）

### 占位符 `api.placeholder`

统一的占位符抽象，可根据字符串自动解析出对应实现：

```java
Placeholder<?> p  = Placeholder.fromString("int;1;10;5");    // 区间随机整数（带期望值）
Placeholder<?> p2 = Placeholder.fromString("double;0;1;0.5");  // 区间随机浮点（带期望值）
```

| 类 | 说明 |
| --- | --- |
| `Placeholder<T>` | 占位符接口，提供静态工厂 `fromString` |
| `PlaceholderString` | 按格式串填充参数 |
| `PlaceholderInteger` | 区间随机整数（可带期望值） |
| `PlaceholderDouble` | 区间随机浮点（可带期望值） |
| `FixedInteger` / `FixedDouble` | 固定值占位符 |

### 条件判定 `api.condition`

基于 exp4j 的异步条件判定，支持 `AND`/`OR` 组合：

```java
Condition c = new Criterion("a + b > 10", "a", "b");
CompletableFuture<Boolean> result = c.check(executor, Map.of("a", 3.0, "b", 8.0));
```

| 类 | 说明 |
| --- | --- |
| `Condition` | 条件接口，返回 `CompletableFuture<Boolean>` |
| `Criterion` | 比较两个数学表达式（`<`/`=`/`>`），支持 `!` 取反 |
| `Criteria` | 组合条件，按 `Logic.AND`/`Logic.OR` 组合子条件 |
| `Judgement` | 比较关系枚举（`MORE`/`EQUAL`/`LESS`） |
| `Logic` | 逻辑枚举（`AND`/`OR`） |

### 复合字符串 `api.compound`

| 类 | 说明 |
| --- | --- |
| `Compound` | 可拆分字符串列表，按分隔符序列化/反序列化 |
| `ParsableCompound<T>` | 可解析的复合字符串，子类实现 `parse()` |

### 上下文 `api.context`

基于 ASM 字节码动态生成 `Context` 实现：

| 类 | 说明 |
| --- | --- |
| `Context` | 按字段名取值，提供静态工厂 `newContainer` |
| `ContextGenerator` | 动态生成 `Context` 实现类（`get` 方法 + 构造器） |
| `ContextBasedSupplier<T>` | 基于上下文产出的供应器接口 |

### 字节码 `api.asm`

| 类 | 说明 |
| --- | --- |
| `ASMGenerator<T>` | ASM 类生成器抽象基类 |
| `ASMUtil` | getter 方法生成、动态类定义 |
| `ASMClassLoader` | 根据字节码动态定义类 |

### 序列化 `api.serialize`

| 类 | 说明 |
| --- | --- |
| `StringSerializable` | 字符串序列化接口，提供 `serialize()` 与缓存的反序列化 |

### 其他 API

| 类/接口 | 说明 |
| --- | --- |
| `Generator<T>` | 通用生成器接口 |
| `AliasedString` | 多别名、可匹配的可序列化字符串 |
| `JsonConverter<O,T>` | 基于 JSON 的双向类型转换器（Guava `Converter`） |
| `Paramed` | 持有可变参数数组的抽象基类 |
| `IOResult` | IO 操作结果（成功标志 + 异常） |
| `SQLSynthetic` | 标注 SQL 合成字段（生成 SQL 时忽略） |

---

## 功能模块（`org.moxqeon.module`）

### 随机与权重 `module.math`

| 类 | 说明 |
| --- | --- |
| `Seeded` | 可读写种子的接口 |
| `SimpleSeeded` | 带种子的随机源基类（默认随机种子） |
| `WeightedRandom<O>` | 带权重的随机选择器（累计权重） |
| `WeightEntry<O>` | 不可变权重条目（实现 `Map.Entry`） |

### 脚本 `module.script`

基于 Nashorn 的 JavaScript 引擎封装：

| 类 | 说明 |
| --- | --- |
| `ProxyEngine<T>` | JavaScript 引擎封装（类/对象导入、脚本运行、持久上下文） |
| `JavaScriptTool` | JS 引擎辅助（数组构造、类查找、静态类包装） |
| `JavaScriptFunction` | JS 函数封装，便于调用脚本函数 |
| `StaticMethodRunnable` | 通过反射调用静态方法的可运行任务 |

### SQL `module.sql`

`SQLType`：SQL 字段类型枚举（`STRING`/`LONG`/`DOUBLE`）。配合 `util.SQLUtil` 使用。

### 压缩 `module.zip`

`ZipContainer`：流式 ZIP 压缩容器，通过内部指针定位目录，支持逐文件/逐目录写入。

### 日志修复 `slf4j.fix`

`LogFix`：Logback `MessageConverter`，将日志级别转换为对应首字母。

---

## 日志（`org.moxqeon.MoxUtil`）

统一日志门面，支持 JUL、SLF4J、系统 Logger 三种实现，并可通过 `MoxUtil.debug` 开启调试输出：

```java
MoxUtil.setLogger(slf4jLogger);
MoxUtil.info("Hello, {}", "world");
MoxUtil.warn("Something happened");
```

---

## 主要依赖

| 依赖 | 用途 | 作用域 |
| --- | --- | --- |
| `manifold-rt` / `manifold-ext-rt` / `manifold-props-rt` | Manifold 扩展方法运行时 | `api` |
| `manifold-ext` / `manifold-props` / `manifold-strings` | Manifold 编译期注解处理器 | `annotationProcessor` |
| `commons-codec` | MD5/SHA 等摘要 | `api` |
| `exp4j` | 数学表达式求值 | `api` |
| `asm` | 字节码生成 | `api` |
| `nashorn-core` | JavaScript 引擎 | `implementation` |
| `guava` | `Range`/`Converter` 等 | `compileOnly` |
| `gson` | JSON 处理 | `compileOnly` |
| `slf4j-api` / `logback-core` / `logback-classic` | 日志 | `compileOnly` |
| `jetbrains annotations` | `@NotNull`/`@Nullable` | `compileOnly` |