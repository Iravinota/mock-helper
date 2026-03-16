package com.helper.demo;

import com.helper.ins.Ins007Class;
import com.helper.mock.MockHelper;
import com.helper.reflect.ReflectionHelper;
import com.helper.reflect.ReflectionHelperException;
import org.junit.Test;

/**
 * 私有类
 *
 * @author 1567731 at 2026/3/13
 */
public class D007PrivateClassTest {

    @Test
    public void test01() {
        // class
        // mock object
        // mock action
        // invoke
    }

    /**
     * private class
     */
    @Test
    public void test02() throws ClassNotFoundException, ReflectionHelperException {
        // class
        Class<?> classPriClass01 = ReflectionHelper.getInnerClass(Ins007Class.class, "PriClass01");

        // mock object
        Ins007Class ins007 = new Ins007Class();
        Object pri01Obj = ReflectionHelper.createInnerInstance(ins007, "PriClass01");
        ReflectionHelper.setFieldValue(ins007, "pri01", pri01Obj);

        // mock actoin
        MockHelper.clearFunc(classPriClass01, "ds01", null);    // 清空private class的ds01()函数

        // invoke
        ins007.doSomething01();
        MockHelper.restoreAll();
    }

    /**
     * private static class
     */
    @Test
    public void test03() throws ClassNotFoundException, ReflectionHelperException {
        // class
        Class<?> classPriClass02 = ReflectionHelper.getInnerClass(Ins007Class.class, "PriClass02");

        // mock object
        Object pri02Obj = ReflectionHelper.createInstance(classPriClass02);

        // mock actoin
        MockHelper.clearFunc(classPriClass02, "ds01", null);    // 清空private static class的函数

        // invoke
        ReflectionHelper.invokeMethod(pri02Obj, "ds01");
        MockHelper.restoreAll();
    }

}
