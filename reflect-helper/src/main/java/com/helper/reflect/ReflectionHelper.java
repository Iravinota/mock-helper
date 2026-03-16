package com.helper.reflect;

import java.lang.reflect.*;

public class ReflectionHelper {
    /**
     * 使用特定构造函数创建指定类的一个实例（包括受保护的构造函数）
     * @param clazz 类，例如ConversionAtomService.class
     * @param parameterTypes 构造函数参数类型，例如int.class。若参数个数为0，可为null或new Class[0]
     * @param initargs 给构造函数传递的参数。若参数个数为0，可为null或new Object[0]
     * @return 实例
     * @throws ReflectionHelperException ex
     */
    public static Object createInstance(Class<?> clazz, Class<?>[] parameterTypes, Object[] initargs)
            throws ReflectionHelperException {
        try {
            Constructor<?> c = clazz.getDeclaredConstructor(parameterTypes);
            c.setAccessible(true);
            return c.newInstance(initargs);
        } catch (NoSuchMethodException | SecurityException
                 | InstantiationException | IllegalAccessException
                 | IllegalArgumentException | InvocationTargetException ex) {
            throw new ReflectionHelperException(ex);
        }
    }

    /**
     * 一个参数<p>
     * 使用只有一个参数的构造函数创建类的实例（包括非公有构造函数）
     * @param clazz 类
     * @param parameterType 构造函数参数类型
     * @param initarg 给构造函数传递的参数
     * @return 实例
     * @throws ReflectionHelperException ex
     */
    public static Object createInstance(Class<?> clazz, Class<?> parameterType, Object initarg)
            throws ReflectionHelperException {
        return createInstance(clazz, new Class[]{parameterType}, new Object[]{initarg});
    }

    /**
     * 无参数<p>
     * 使用无参构造函数创建clazz类的一个实例（包括受保护的构造函数）
     * @param clazz 类，例如ConversionAtomService.class
     * @return 实例
     * @throws ReflectionHelperException ex
     */
    public static Object createInstance(Class<?> clazz) throws ReflectionHelperException {
        return createInstance(clazz, new Class[0], null);
    }

    /**
     * 创建内部类对象实例
     * @param outerInstance 外部类的实例
     * @param innerClassName 内部类的名称，不需要包含外部类
     * @param innerTypes 内部类构造函数参数类型
     * @param innerArgs 给内部类构造函数传递的参数
     * @return 创建的内部类对象
     * @throws ReflectionHelperException 异常
     */
    public static Object createInnerInstance(Object outerInstance, String innerClassName,
                                             Class<?>[] innerTypes, Object[] innerArgs)
            throws ReflectionHelperException {
        try {
            Class<?> innerClass = Class.forName(outerInstance.getClass().getCanonicalName() + "$" + innerClassName);
            Class<?>[] parameterTypes = new Class[innerTypes.length+1];
            Object[] initargs = new Object[innerArgs.length+1];
            parameterTypes[0] = outerInstance.getClass();
            initargs[0] = outerInstance;
            System.arraycopy(innerTypes, 0, parameterTypes, 1, innerTypes.length);
            System.arraycopy(innerArgs, 0, initargs, 1, innerArgs.length);
            return createInstance(innerClass, parameterTypes, initargs);
        } catch (ClassNotFoundException ex) {
            throw new ReflectionHelperException(ex);
        }
    }

    /**
     * 创建内部类对象实例
     * @param outerInstance 外部类的实例
     * @param innerClassName 内部类的名称，不需要包含外部类
     * @param innerType 内部类构造函数参数类型
     * @param innerArg 给内部类构造函数传递的参数
     * @return 创建的内部类对象
     * @throws ReflectionHelperException ex
     */
    public static Object createInnerInstance(Object outerInstance, String innerClassName,
                                             Class<?> innerType, Object innerArg) throws ReflectionHelperException {
        return createInnerInstance(outerInstance, innerClassName, new Class[]{innerType}, new Object[]{innerArg});
    }

    /**
     * 创建内部类对象实例
     * @param outerInstance 外部类的实例
     * @param innerClassName 内部类的名称，不需要包含外部类
     * @return 创建的内部类对象
     * @throws ReflectionHelperException ex
     */
    public static Object createInnerInstance(Object outerInstance, String innerClassName) throws ReflectionHelperException {
        return createInnerInstance(outerInstance, innerClassName, new Class[0], new Object[0]);
    }

    /**
     * 递归在父类中获取类的方法（包括私有方法）<p>
     * @param clazz 类
     * @param methodName 方法名
     * @param parameterTypes 方法的参数类型，例如int.class, 无参为null
     * @return Method
     * @throws NoSuchMethodException ex
     */
    public static Method getMethod(Class<?> clazz, String methodName, Class<?>[] parameterTypes)
            throws NoSuchMethodException {
        try {
            return clazz.getDeclaredMethod(methodName, parameterTypes);
        } catch (NoSuchMethodException e) {
            Class<?> superClass = clazz.getSuperclass();
            if (superClass == null) {
                throw e;
            } else {
                return getMethod(superClass, methodName, parameterTypes);
            }
        }
    }

    /**
     * 执行某类的某个方法（包括非公有方法）
     * @param instance 实例
     * @param methodName 方法名
     * @param parameterTypes 方法的参数类型，例如int.class
     * @param args 传递给方法的参数
     * @return 指定方法的返回值
     * @throws ReflectionHelperException ex
     */
    public static Object invokeMethod(Object instance, String methodName,
                                      Class<?>[] parameterTypes, Object[] args)
            throws ReflectionHelperException {
        try {
            Method m = getMethod(instance.getClass(), methodName, parameterTypes);
            m.setAccessible(true);
            return m.invoke(instance, args);
        } catch (NoSuchMethodException | IllegalAccessException | IllegalArgumentException | InvocationTargetException ex) {
            throw new ReflectionHelperException(ex);
        }
    }

    /**
     * 一个参数<p>
     * 执行指定实例只有一个参数的方法（包括非公有方法）
     * @param instance 实例
     * @param methodName 一个参数方法名
     * @param parameterType 方法的唯一参数类型
     * @param arg 传递给方法的唯一参数
     * @return 指定方法的返回值
     * @throws ReflectionHelperException ex
     */
    public static Object invokeMethod(Object instance, String methodName,
                                      Class<?> parameterType, Object arg) throws ReflectionHelperException {
        return invokeMethod(instance, methodName, new Class[]{parameterType}, new Object[]{arg});
    }

    /**
     * 无参数<p>
     * 执行指定实例的无参方法（包括非公有方法）
     * @param instance 实例
     * @param methodName 无参方法名
     * @param args 参数
     * @return 指定方法的返回值
     * @throws ReflectionHelperException ex
     */
    public static Object invokeMethod(Object instance, String methodName, Object... args)
            throws ReflectionHelperException {
        if (args == null || args.length == 0) {
            return invokeMethod(instance, methodName, new Class[0], null);
        } else {
            Class<?>[] clazzes = new Class[args.length];
            for (int i = 0; i < args.length; i++) {
                clazzes[i] = args[i].getClass();
            }
            return invokeMethod(instance, methodName, clazzes, args);
        }
    }

    /**
     * 执行类的static方法（包括非公有方法），不创建实例
     * @param clazz 类
     * @param methodName 方法名
     * @param parameterTypes 方法的参数类型，无参为null
     * @param args 传递给方法的参数，无参为null
     * @return 指定方法的返回值
     * @throws ReflectionHelperException ex
     */
    public static Object invokeStaticMethod(Class<?> clazz, String methodName,
                                            Class<?>[] parameterTypes, Object[] args)
            throws ReflectionHelperException {
        try {
            Method m = getMethod(clazz, methodName, parameterTypes);
            m.setAccessible(true);
            return m.invoke(null, args);
        } catch (NoSuchMethodException | IllegalAccessException | IllegalArgumentException | InvocationTargetException ex) {
            throw new ReflectionHelperException(ex);
        }
    }

    /**
     * 一个参数<p>
     * 执行类的只有一个参数的static方法（包括非公有方法），不创建实例<p>
     * 此方法要求只有一个参数
     * @param clazz 类
     * @param methodName 方法名
     * @param parameterType 方法的一个参数类型
     * @param arg 传递给方法的一个参数
     * @return 指定方法的返回值
     * @throws ReflectionHelperException ex
     */
    public static Object invokeStaticMethod(Class<?> clazz, String methodName,
                                            Class<?> parameterType, Object arg) throws ReflectionHelperException {
        return invokeStaticMethod(clazz, methodName, new Class[]{parameterType}, new Object[]{arg});
    }

    /**
     * 无参数<p>
     * 执行类的一个无参的static方法（包括非公有方法），不创建实例<p>
     * 此方法要求没有参数
     * @param clazz 类
     * @param methodName 方法名
     * @return 指定方法的返回值
     * @throws ReflectionHelperException ex
     */
    public static Object invokeStaticMethod(Class<?> clazz, String methodName, Object... args)
            throws ReflectionHelperException {
        if (args == null || args.length == 0) {
            return invokeStaticMethod(clazz, methodName, new Class[0], null);
        } else {
            Class[] clazzes = new Class[args.length];
            for (int i = 0; i < args.length; i++) {
                clazzes[i] = args[i].getClass();
            }
            return invokeStaticMethod(clazz, methodName, clazzes, args);
        }
    }

    /**
     * 递归在父类中查找对应域
     * @param clazz 类
     * @param fieldName 域的名称
     * @return Field
     * @throws NoSuchFieldException ex
     */
    private static Field getField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        try {
            return clazz.getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            Class<?> superClass = clazz.getSuperclass();
            if (superClass == null) {
                throw e;
            } else {
                return getField(superClass, fieldName);
            }
        }
    }

    /**
     * 设定某实例的某域的值。此域可以使父类中的域，可以是私有域
     * @param instance 实例
     * @param fieldName 域名
     * @param value 值
     * @throws ReflectionHelperException ex
     */
    public static void setFieldValue(Object instance, String fieldName, Object value)
            throws ReflectionHelperException {
        try {
            Field f = getField(instance.getClass(), fieldName);
            f.setAccessible(true);
            f.set(instance, value);
        } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException ex) {
            throw new ReflectionHelperException(ex);
        }
    }

    /**
     * 设置类的static域的值。此域可以使父类中的域，可以是非公有域
     * @param clazz 类
     * @param fieldName 域名
     * @param value 值
     * @throws ReflectionHelperException ex
     */
    public static void setStaticFieldValue(Class<?> clazz, String fieldName, Object value)
            throws ReflectionHelperException {
        try {
            Field f = getField(clazz, fieldName);
            f.setAccessible(true);
            f.set(null, value);
        } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException ex) {
            throw new ReflectionHelperException(ex);
        }
    }

    /**
     * 设置static final域的值。此域可以使父类中的域，可以是非公有域
     * @param clazz 类
     * @param fieldName 域名
     * @param value 值
     * @throws ReflectionHelperException ex
     */
    public static void setStaticFinalFieldValue(Class<?> clazz, String fieldName, Object value)
            throws ReflectionHelperException {
        try {
            Field f = getField(clazz, fieldName);
            f.setAccessible(true);

            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(f, f.getModifiers() & ~Modifier.FINAL);

            f.set(null, value);
        } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException ex) {
            throw new ReflectionHelperException(ex);
        }
    }

    /**
     * 获取某实例的某域的值。此域可以是父类的域，可以是私有域
     * @param instance 类的一个对象（实例）
     * @param fieldName 域名
     * @return 此域的值
     * @throws ReflectionHelperException ex
     */
    public static Object getFieldValue(Object instance, String fieldName)
            throws ReflectionHelperException {
        try {
            Field f = getField(instance.getClass(), fieldName);
            f.setAccessible(true);
            return f.get(instance);
        } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException ex) {
            throw new ReflectionHelperException(ex);
        }
    }

    /**
     * 获取类中static域的值。此域可以是父类的域，可以是非公有域
     * @param clazz 类
     * @param fieldName 域名
     * @return 此域的值
     * @throws ReflectionHelperException ex
     */
    public static Object getStaticFieldValue(Class<?> clazz, String fieldName)
            throws ReflectionHelperException {
        try {
            Field f = getField(clazz, fieldName);
            f.setAccessible(true);
            return f.get(null);
        } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException ex) {
            throw new ReflectionHelperException(ex);
        }
    }

    /**
     * 主要用来获取内部private class的对象类型
     * @param outerClassName 外部类全名
     * @param innerClassName 内部类自己的名字
     * @return 类对象类型
     * @throws ClassNotFoundException 异常
     */
    public static Class<?> getInnerClass(String outerClassName, String innerClassName) throws ClassNotFoundException {
        return Class.forName(outerClassName + "$" + innerClassName);
    }

    /**
     * 主要用来获取内部private class的对象类型
     * @param outerInstance 外部类对象实例
     * @param innerClassName 内部类名称
     * @return 类对象类型
     * @throws ClassNotFoundException 异常
     */
    public static Class<?> getInnerClass(Object outerInstance, String innerClassName) throws ClassNotFoundException {
        return Class.forName(outerInstance.getClass().getCanonicalName() + "$" + innerClassName);
    }

    /**
     * 主要用来获取内部private class的对象类型
     * @param outerClass 外部类类
     * @param innerClassName 内部类名称
     * @return 类对象类型
     * @throws ClassNotFoundException 异常
     */
    public static Class<?> getInnerClass(Class<?> outerClass, String innerClassName) throws ClassNotFoundException {
        return Class.forName(outerClass.getCanonicalName() + "$" + innerClassName);
    }

    /**
     * 根据包名和类名来获取类。主要用来获取package级别的类型。com.package.ClassName
     * @param pacakgeName 包名
     * @param className 类名
     * @return 类类型
     * @throws ClassNotFoundException 异常
     */
    public static Class<?> getClass(String pacakgeName, String className) throws ClassNotFoundException {
        return Class.forName(pacakgeName + "." + className);
    }

    /**
     * Class.forName()的包装
     * @param className 类名：my.package.MyClassName, my.package.MyClassName$InnerClassName
     * @return 类类型
     * @throws ClassNotFoundException 异常
     */
    public static Class<?> getClass(String className) throws ClassNotFoundException {
        return Class.forName(className);
    }

    /**
     * 用来获取匿名类的类型：com.package.OuterClass$1
     * @param outerClass 匿名类所在的外部类
     * @param index 匿名类的编号，一般从1开始，需要自己推测。compile生成的文件中，会有对应的com.package.OuterClass$1.class文件
     * @return 匿名类的类类型
     * @throws ClassNotFoundException 异常
     */
    public static Class<?> getAnonymousClass(Class<?> outerClass, int index) throws ClassNotFoundException {
        return Class.forName(outerClass.getCanonicalName() + "$" + index);
    }

    /**
     * lambda表达式会在其外部类中生成一个静态私有函数，方法名称为lambda$outerMethodName$0。<p/>
     *
     * 例如：<br/>
     * <pre><code>
     * public class Outer {
     *     public void caller() {
     *         Runnable r = () -> System.out.println("aaa");
     *         new Thread(r).start();
     *     }
     * }
     * </code></pre>
     * 会在Outer.class中生成lambda$caller$0()函数，其中的逻辑就是lambda表达式的逻辑，即那个输出语句。<br/>
     * 如果lambda表达式在函数外，则在Outer.class中生成lambda$new$0()函数。<br/>
     * 源文件如果新增或删除lambda，则最后的编号会发生变动，大致规则是按照源代码顺序，从上到下从0递增。<br/>
     * <p/>
     * @param outerMethodName lambda表达式所在的外部函数名称。如果lambda表达式在函数外，则此值为null。
     * @param index 推测的lambda表达式序号，从0开始。可以从Outer.class文件中找到
     * @return lambda$callerMethodName$0
     */
    public static String getLambdaMethodName(String outerMethodName, int index) {
        return "lambda$" + (outerMethodName == null ? "new" : outerMethodName) + "$" + index;
    }
}
