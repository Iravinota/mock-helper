package com.helper.mock;

import javassist.*;
import net.bytebuddy.agent.ByteBuddyAgent;

import java.io.ByteArrayInputStream;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.lang.instrument.Instrumentation;
import java.lang.reflect.Method;
import java.security.ProtectionDomain;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 通过修改字节码的方式，清空类或对象的函数执行体，并返回特定对象<p/>
 *
 * 关键依赖库：<br/>
 * java.lang.instrument: JDK自带的Instrumentation API，支持运行时修改已加载类的字节码，retransformClasses方法是核心<br/>
 * Javassist: 字节码操作库，简化了class文件的读取、修改、生成<br/>
 * ByteBuddyAgent: 用于便捷获取JVM的Instrumentation实例<br/>
 * <p/>
 *
 * @author 1567731 at 2025/9/10
 */
public class MockHelper {

    // ===================== 内部接口 =====================
    private interface SequenceAction {
        Object run() throws Throwable;
    }

    private static SequenceAction returnValue(Object v) {
        return () -> v;
    }

    private static SequenceAction throwEx(Throwable t) {
        return () -> { throw t; };
    }

    // ===================== 公共存储 =====================
    /**
     * 存储方法的执行序列（返回值/异常值），key为"类名#方法名"
     */
    private static final Map<String, List<SequenceAction>> SEQUENCES = new ConcurrentHashMap<>();
    /**
     * 记录每个方法的执行次数，用来确定此次执行方法时的返回值/异常值
     */
    private static final Map<String, AtomicInteger> COUNTERS = new ConcurrentHashMap<>();
    /**
     * 保存类的原始字节码，用于恢复
     */
    private static final Map<Class<?>, byte[]> ORIGINAL = new ConcurrentHashMap<>();
    /**
     * 保存类的最新修改的字节码，用来支持多次修改
     */
    private static final Map<Class<?>, byte[]> WORKING = new ConcurrentHashMap<>();
    /**
     * JVM的Instrumentation实例，核心入口，用于重定义类
     */
    private static final Instrumentation INST = ByteBuddyAgent.install();   // 无需手动配置-javaagent参数，通过动态附加Agent方式获取Instrumentation实例

    // ===================== Builder =====================
    public static class FuncMocker {
        private final Object instance;
        private final Class<?> clazz;
        private final String methodName;
        private final String seqKey;
        private final List<SequenceAction> actions = new ArrayList<>();
        private final Class<?>[] paramTypes;

        private FuncMocker(Class<?> clazz, String methodName, Class<?>... paramTypes) {
            this.instance = null;
            this.clazz = clazz;
            this.methodName = methodName;
            this.seqKey = clazz.getName() + "#" + methodName;
            this.paramTypes = paramTypes;
        }

        private FuncMocker(Object instance, String methodName, Class<?>[] paramTypes) {
            this.instance = instance;
            this.clazz = null;
            this.methodName = methodName;
            this.seqKey = instance.getClass() + "#" + methodName;
            this.paramTypes = paramTypes;
        }

        public FuncMocker thenReturn(Object v, Object... vs) {
            actions.add(returnValue(v));
            for (Object r : vs) {
                actions.add(returnValue(r));
            }
            return this;
        }

        public FuncMocker thenThrow(Throwable t, Throwable... ts) {
            actions.add(throwEx(t));
            for (Throwable tt : ts) {
                actions.add(throwEx(tt));
            }
            return this;
        }

        public void apply() {
            if (clazz != null) {
                clearFuncWithSequenceInternal(clazz, methodName, seqKey, actions, paramTypes);
            } else if (instance != null) {
                clearFuncForInstance(instance, methodName, seqKey, actions, paramTypes);
            }
        }
    }

    // ===================== API =====================
    /**
     * 清空函数的实现，并通过.thenReturn()和.thenThrow()设置返回值和异常值，最后使用.apply()使其生效。
     * @param clazz       类名
     * @param methodName  方法名
     * @param paramTypes  方法的参数，防止重载
     * @return FuncMocker，调用.thenReturn()和.thenThrow()置返回值和异常值，最后使用.apply()使其生效
     */
    public static FuncMocker clearFuncAnd(Class<?> clazz, String methodName, Class<?>... paramTypes) {
        return new FuncMocker(clazz, methodName, paramTypes);
    }

    /**
     * 清空函数的实现，并通过.thenReturn()和.thenThrow()设置返回值和异常值，最后使用.apply()使其生效。
     * @param instance    对象实例，一般为mock对象
     * @param methodName  方法名
     * @param paramTypes  方法的参数，防止重载
     * @return FuncMocker，调用.thenReturn()和.thenThrow()置返回值和异常值，最后使用.apply()使其生效
     */
    public static FuncMocker clearFuncAnd(Object instance, String methodName, Class<?>... paramTypes) {
        return new FuncMocker(instance, methodName, paramTypes);
    }

    /**
     * 清空函数实现，并设置返回值<p/>
     *
     * 按照类、方法名、参数类型查找类中方法，清空方法体，并返回指定值。<br/>
     * 参数类型为null或空时，仅按方法名查找方法，此时的方法不可重载，否则报错。<br/>
     * returnValue的作用：<br/>
     * 1. 方法返回值为void时，清理后的函数不返回任何值。此时returnValue可以任意设置。<br/>
     * 2. 方法返回值为primitive时，returnValue设置为null时，方法返回默认值，例如int返回0，boolean返回false。<br/>
     * 3. 方法返回值为其它情况时，返回returnValue设置的值，returnValue也可以为null<br/>
     * <p/>
     *
     * @param clazz 类
     * @param methodName 方法名
     * @param paramTypes 方法参数列表。为null或空时，仅按方法名匹配（方法不可重载）
     * @param returnValue 设置方法的返回值
     */
    public static void clearFunc(Class<?> clazz, String methodName, Class<?>[] paramTypes, Object returnValue) {
        clearFuncAnd(clazz, methodName, paramTypes).thenReturn(returnValue).apply();
    }

    /**
     * 清空函数实现，并设置函数抛出的异常<p/>
     *
     * 按照类、方法名、参数类型查找类中方法，清空方法体，并抛出指定的异常。<br/>
     * 参数类型为null或空时，仅按方法名查找方法，此时的方法不可重载，否则报错。<br/>
     * <p/>
     *
     * @param clazz 类
     * @param methodName 方法名
     * @param paramTypes 方法参数列表。为null或空时，仅按方法名匹配（方法不可重载）
     * @param throwable 设置方法抛出的异常
     */
    public static void clearFunc(Class<?> clazz, String methodName, Class<?>[] paramTypes, Throwable throwable) {
        clearFuncAnd(clazz, methodName, paramTypes).thenThrow(throwable).apply();
    }

    /**
     * 清空函数，不进行任何操作，返回null/默认值/不返回，不抛出异常<br/>
     * <p/>
     * 按照类、方法名、参数类型查找类中方法，清空方法体，并返回null/默认值/不返回。<br/>
     * 被清空函数的返回值说明：<br/>
     * 1. 函数返回值为void时，清理后的函数不返回任何值。<br/>
     * 2. 函数返回值为primitive时，清理后的函数返回默认值，例如int返回0，boolean返回false。<br/>
     * 3. 函数返回值为其它情况时，清理后的函数返回null<br/>
     * <p/>
     *
     * @param clazz 类
     * @param methodName 方法名
     * @param paramTypes 方法参数列表。为null或空时，仅按方法名匹配（方法不可重载）
     */
    public static void clearFunc(Class<?> clazz, String methodName, Class<?>[] paramTypes) {
        clearFuncAnd(clazz, methodName, paramTypes).apply();
    }

    /**
     * 清空函数实现，并设置返回值，同类对象都会受影响<p/>
     *
     * 按照对象所在的类、方法名、参数类型查找类中方法（按继承向上查找），清空方法体，并返回指定值。<br/>
     * 参数类型为null或空时，仅按方法名查找方法，此时的方法不可重载，否则报错。<br/>
     * returnValue的作用：<br/>
     * 1. 方法返回值为void时，清理后的函数不返回任何值。此时returnValue可以任意设置。<br/>
     * 2. 方法返回值为primitive时，returnValue设置为null时，方法返回默认值，例如int返回0，boolean返回false。<br/>
     * 3. 方法返回值为其它情况时，返回returnValue设置的值，returnValue也可以为null<br/>
     * <p/>
     *
     * @param instance 对象
     * @param methodName 方法名
     * @param paramTypes 方法参数列表。为null或空时，仅按方法名匹配（方法不可重载）
     * @param returnValue 设置方法的返回值
     */
    public static void clearFunc(Object instance, String methodName, Class<?>[] paramTypes, Object returnValue) {
        clearFuncAnd(instance, methodName, paramTypes).thenReturn(returnValue).apply();
    }

    /**
     * 清空函数实现，并设置函数抛出的异常，同类对象都会受影响<p/>
     *
     * 按照对象所在的类、方法名、参数类型查找类中方法（按继承向上查找），清空方法体，并抛出指定的异常。<br/>
     * 参数类型为null或空时，仅按方法名查找方法，此时的方法不可重载，否则报错。<br/>
     * <p/>
     *
     * @param instance 对象
     * @param methodName 方法名
     * @param paramTypes 方法参数列表。为null或空时，仅按方法名匹配（方法不可重载）
     * @param throwable 设置方法抛出的异常
     */
    public static void clearFunc(Object instance, String methodName, Class<?>[] paramTypes, Throwable throwable) {
        clearFuncAnd(instance, methodName, paramTypes).thenThrow(throwable).apply();
    }

    /**
     * 清空函数，不进行任何操作，返回null/默认值/不返回，不抛出异常，同类对象都会受影响<br/>
     * <p/>
     * 按照对象所在的类、方法名、参数类型查找类中方法（按继承向上查找），清空方法体，并返回null/默认值/不返回。<br/>
     * 被清空函数的返回值说明：<br/>
     * 1. 函数返回值为void时，清理后的函数不返回任何值。<br/>
     * 2. 函数返回值为primitive时，清理后的函数返回默认值，例如int返回0，boolean返回false。<br/>
     * 3. 函数返回值为其它情况时，清理后的函数返回null<br/>
     * <p/>
     *
     * @param instance 类
     * @param methodName 方法名
     * @param paramTypes 方法参数列表。为null或空时，仅按方法名匹配（方法不可重载）
     */
    public static void clearFunc(Object instance, String methodName, Class<?>[] paramTypes) {
        clearFuncAnd(instance, methodName, paramTypes).apply();
    }

    // ===================== 核心方法 =====================
    public static Object __junit$nextSeq(String seqKey) throws Throwable {
        List<SequenceAction> list = SEQUENCES.get(seqKey);
        if (list == null || list.isEmpty()) return null;

        AtomicInteger ai = COUNTERS.computeIfAbsent(seqKey, k -> new AtomicInteger(0));
        int idx = ai.getAndIncrement();

        SequenceAction act = (idx < list.size()) ? list.get(idx) : list.get(list.size() - 1);
        return act.run(); // 可能抛异常
    }

    /**
     * 修改类clazz的字节码，清空函数体，返回指定内容
     * @param clazz 目标类（要修改的类）
     * @param methodName 目标方法名
     * @param seqKey 方法唯一标识（类名#方法名）
     * @param actions 方法执行的结果（返回值/异常）
     * @param paramTypes 方法参数类型（解决重载问题）。为空时可以按方法名查找未被重载的函数，如果有重载则会报错
     */
    private static void clearFuncWithSequenceInternal(Class<?> clazz,
                                                      String methodName,
                                                      String seqKey,
                                                      List<SequenceAction> actions,
                                                      Class<?>... paramTypes) {
        Objects.requireNonNull(INST, "Instrumentation not set, call setInstrumentation first.");

        SEQUENCES.put(seqKey, actions);
        COUNTERS.remove(seqKey);

        // 字节码转换器：INST.retransformClasses(clazz)时会触发类的重定义，进而会调用已注册的字节码转换器t修改字节码
        ClassFileTransformer t = new ClassFileTransformer() {
            // 修改类中某个函数的字节码，返回修改后的字节码
            @Override
            public byte[] transform(ClassLoader loader,
                                    String className,
                                    Class<?> classBeingRedefined,
                                    ProtectionDomain protectionDomain,
                                    byte[] classfileBuffer) {
                // 仅处理目标类
                if (!classBeingRedefined.getName().equals(clazz.getName())) {
                    return null;
                }
                try {
                    // 保存要修改的类的原始字节码
                    ORIGINAL.putIfAbsent(clazz, classfileBuffer.clone());   // 要修改的类的原始字节码
                    byte[] baseline = WORKING.getOrDefault(clazz, ORIGINAL.get(clazz)); // 要修改的类的已经变化的字节码，或原始字节码

                    ClassPool pool = new ClassPool(false);  // ClassPool 类池，用于加载/修改类
                    if (loader != null) pool.insertClassPath(new LoaderClassPath(loader));
                    pool.appendSystemPath();
                    CtClass cc = pool.makeClass(new ByteArrayInputStream(baseline));    // 类：根据类的字节码创建一个代表类的对象

                    // 找到方法
                    CtMethod m;
                    if (paramTypes != null && paramTypes.length > 0) {
                        CtClass[] paramCt = new CtClass[paramTypes.length];
                        for (int i = 0; i < paramTypes.length; i++) {
                            paramCt[i] = pool.get(paramTypes[i].getName());
                        }
                        m = cc.getDeclaredMethod(methodName, paramCt);      // 在类中按方法名和参数类型查找方法
                    } else {
                        CtMethod[] all = cc.getDeclaredMethods(methodName); // 在类中仅按方法名查找方法
                        if (all.length != 1)
                            throw new IllegalStateException("方法重载不唯一，请指定参数类型: " + methodName);
                        m = all[0];
                    }
                    if ((m.getModifiers() & Modifier.NATIVE) != 0) {
                        throw new UnsupportedOperationException("无法修改 native 方法： " + methodName);
                    }

                    // 拼接方法体
                    String helperCall = MockHelper.class.getName() + ".__junit$nextSeq(\"" + seqKey + "\")";
                    CtClass returnType = m.getReturnType();

                    StringBuilder body = new StringBuilder();
                    if (returnType.equals(CtClass.voidType)) {  // 1. 方法的返回值为void时
                        body.append("{ ").append(helperCall).append("; return; }"); // 先执行__junit$nextSeq()，再执行return
                    } else if (returnType.isPrimitive()) {      // 2. 方法的返回值为primitive时，获取__junit$nextSeq()的返回结果再拆装箱
                        String wrapper = primitiveWrapperName(returnType);
                        String unboxMethod = primitiveUnboxMethod(returnType);
                        Object defaultValue = primitiveDefaultValue(returnType);
                        body.append("{ ")
                                .append(wrapper).append(" __v = (").append(wrapper).append(")").append(helperCall).append(";")
                                .append("if (__v == null) return ").append(defaultValue).append(";")
                                .append("else return __v.").append(unboxMethod).append("(); }");
                    } else {                                   // 3. 方法的返回值为某个类时，获取__junit$nextSeq()的返回结果后再进行强制类型转换
                        body.append("{ return (").append(returnType.getName()).append(")").append(helperCall).append("; }");
                    }

                    m.setBody(body.toString());
                    byte[] out = cc.toBytecode();
                    cc.detach();
                    WORKING.put(clazz, out);
                    return out;
                } catch (Exception e) {
                    e.printStackTrace(System.err);
                    throw new RuntimeException("修改方法失败: " + clazz.getName() + "." + methodName, e);
                }
            }
        };

        INST.addTransformer(t, true);   // 注册字节码转换器t，类重定义时会触发t的transform()方法
        try {
            INST.retransformClasses(clazz); // 触发类的重定义（动态修改字节码），会调用已注册的转换器t修改字节码
        } catch (Exception e) {
            throw new RuntimeException("retransform 失败", e);
        } finally {
            INST.removeTransformer(t);  // 移除转换器，避免重复修改
        }
    }

    /**
     * 修改对象对应的类的字节码，清空函数体，返回指定内容。按照类继承逻辑向上修改所有找到的方法。一般用来修改mock对象
     *
     * @param instance 目标类（要修改的类）
     * @param methodName 目标方法名
     * @param seqKey 方法唯一标识（类名#方法名）
     * @param actions 方法执行的结果（返回值/异常）
     * @param paramTypes 方法参数类型（解决重载问题）。为空时可以按方法名查找未被重载的函数，如果有重载则会报错
     */
    private static void clearFuncForInstance(Object instance,
                                             String methodName,
                                             String seqKey,
                                             List<SequenceAction> actions,
                                             Class<?>... paramTypes) {
        Objects.requireNonNull(instance, "instance不能为空");
        Class<?> c  = instance.getClass();
        while (c != null && c != Object.class) {
            try {
                if (hasDeclaredMethod(c, methodName, paramTypes)) {
                    clearFuncWithSequenceInternal(c, methodName, seqKey, actions, paramTypes);
                }
            } catch (Throwable t) {
                // 忽略单个类失败，继续往上找（也可以记录日志）
            }
            c = c.getSuperclass();
        }
    }

    // ===================== 恢复功能 =====================
    public static void restoreClass(Class<?> clazz) {
        byte[] original = ORIGINAL.get(clazz);
        if (original == null) return; // 未保存过，直接返回

        final String internalName = clazz.getName().replace('.', '/');

        ClassFileTransformer t = new ClassFileTransformer() {
            @Override
            public byte[] transform(ClassLoader loader,
                                    String className,
                                    Class<?> classBeingRedefined,
                                    ProtectionDomain protectionDomain,
                                    byte[] classfileBuffer) throws IllegalClassFormatException {
                if (internalName.equals(className)) {
                    return original;
                }
                return null;
            }
        };

        INST.addTransformer(t, true);
        try {
            INST.retransformClasses(clazz);
            WORKING.remove(clazz);
        } catch (Exception e) {
            e.printStackTrace(System.err);
            throw new RuntimeException("restore 失败", e);
        } finally {
            INST.removeTransformer(t);
        }
    }

    public static void restoreAll() {
        ORIGINAL.keySet().forEach(MockHelper::restoreClass);
        ORIGINAL.clear();
        SEQUENCES.clear();
        COUNTERS.clear();
    }

    // ===================== 辅助 =====================
    private static String primitiveWrapperName(CtClass type) {
        if (CtClass.booleanType.equals(type)) return Boolean.class.getName();
        if (CtClass.byteType.equals(type)) return Byte.class.getName();
        if (CtClass.charType.equals(type)) return Character.class.getName();
        if (CtClass.shortType.equals(type)) return Short.class.getName();
        if (CtClass.intType.equals(type)) return Integer.class.getName();
        if (CtClass.longType.equals(type)) return Long.class.getName();
        if (CtClass.floatType.equals(type)) return Float.class.getName();
        if (CtClass.doubleType.equals(type)) return Double.class.getName();
        throw new IllegalArgumentException("Unsupported primitive: " + type.getName());
    }

    private static String primitiveUnboxMethod(CtClass type) {
        if (CtClass.booleanType.equals(type)) return "booleanValue";
        if (CtClass.byteType.equals(type)) return "byteValue";
        if (CtClass.charType.equals(type)) return "charValue";
        if (CtClass.shortType.equals(type)) return "shortValue";
        if (CtClass.intType.equals(type)) return "intValue";
        if (CtClass.longType.equals(type)) return "longValue";
        if (CtClass.floatType.equals(type)) return "floatValue";
        if (CtClass.doubleType.equals(type)) return "doubleValue";
        throw new IllegalArgumentException("Unsupported primitive: " + type.getName());
    }

    private static Object primitiveDefaultValue(CtClass type) {
        if (CtClass.booleanType.equals(type)) return false;
        if (CtClass.byteType.equals(type)) return 0;
        if (CtClass.charType.equals(type)) return 0;
        if (CtClass.shortType.equals(type)) return 0;
        if (CtClass.intType.equals(type)) return 0;
        if (CtClass.longType.equals(type)) return 0;
        if (CtClass.floatType.equals(type)) return 0;
        if (CtClass.doubleType.equals(type)) return 0;
        throw new IllegalArgumentException("Unsupported primitive: " + type.getName());
    }

    /**
     * 类中是否有指定的方法
     * @param clazz 类
     * @param methodName 方法名
     * @param paramTypes 方法参数。如果为空，仅按方法名查找，但是仅查找未被重载的方法
     * @return true or false
     */
    private static boolean hasDeclaredMethod(Class<?> clazz, String methodName, Class<?>... paramTypes) {
        try {
            if (paramTypes != null && paramTypes.length > 0) {
                clazz.getDeclaredMethod(methodName, paramTypes);
                return true;
            } else {
                int count = 0;
                for (Method m : clazz.getDeclaredMethods()) {
                    if (m.getName().equals(methodName)) count++;
                }
                return count == 1;
            }
        } catch (NoSuchMethodException ex) {
            return false;
        }
    }

}

