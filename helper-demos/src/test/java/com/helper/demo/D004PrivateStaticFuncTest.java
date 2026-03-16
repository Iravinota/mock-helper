package com.helper.demo;

import com.helper.ins.Ins004PriStaticFunc;
import com.helper.mock.MockHelper;
import com.helper.reflect.ReflectionHelper;
import com.helper.reflect.ReflectionHelperException;
import org.junit.Assert;
import org.junit.Test;

/**
 * 对private static func进行清空并设置返回值，并执行私有静态函数
 *
 * @author 1567731 at 2026/3/12
 */
public class D004PrivateStaticFuncTest {

    /**
     * 无参无返回值：private static void doSomething01()
     */
    @Test
    public void test01() throws ReflectionHelperException {
        try {
            MockHelper.clearFunc(Ins004PriStaticFunc.class, "doSomething01", null);
            ReflectionHelper.invokeStaticMethod(Ins004PriStaticFunc.class, "doSomething01");
        } finally {
            MockHelper.restoreClass(Ins004PriStaticFunc.class);
        }
    }

    /**
     * 无参有返回值：private static int doSomething02()
     */
    @Test
    public void test02() throws ReflectionHelperException {
        try {
            MockHelper.clearFunc(Ins004PriStaticFunc.class, "doSomething02", null, 100);
            int retValue = (int) ReflectionHelper.invokeStaticMethod(Ins004PriStaticFunc.class, "doSomething02");
            Assert.assertEquals(100, retValue);
        } finally {
            MockHelper.restoreClass(Ins004PriStaticFunc.class);
        }
    }

    /**
     * 有参有返回值（唯一函数）：private static int doSomething03(int a, int b)
     */
    @Test
    public void test03() throws ReflectionHelperException {
        try {
            MockHelper.clearFunc(Ins004PriStaticFunc.class, "doSomething03", null, 100);    // 清空唯一函数时，参数值可以为null
            int retValue = (int) ReflectionHelper.invokeStaticMethod(Ins004PriStaticFunc.class, "doSomething03",
                    new Class<?>[]{int.class, int.class},
                    new Object[]{1, 2});
            Assert.assertEquals(100, retValue);
        } finally {
            MockHelper.restoreClass(Ins004PriStaticFunc.class);
        }
    }

    /**
     * 设置多次调用的返回值：private static int doSomething02()
     */
    @Test
    public void test04() throws ReflectionHelperException {
        try {
            MockHelper.clearFuncAnd(Ins004PriStaticFunc.class, "doSomething02").thenReturn(1, 2, 3).apply();
            int retValue1 = (int) ReflectionHelper.invokeStaticMethod(Ins004PriStaticFunc.class, "doSomething02");
            int retValue2 = (int) ReflectionHelper.invokeStaticMethod(Ins004PriStaticFunc.class, "doSomething02");
            int retValue3 = (int) ReflectionHelper.invokeStaticMethod(Ins004PriStaticFunc.class, "doSomething02");
            Assert.assertEquals(1, retValue1);
            Assert.assertEquals(2, retValue2);
            Assert.assertEquals(3, retValue3);
        } finally {
            MockHelper.restoreClass(Ins004PriStaticFunc.class);
        }
    }

    /**
     * 重载函数：<br/>
     * private static int doSomething04(int a)<br/>
     * private static int doSomething04(boolean x)
     */
    @Test
    public void test05() throws ReflectionHelperException {
        try {
            MockHelper.clearFunc(Ins004PriStaticFunc.class, "doSomething04", new Class[]{int.class}, 100);
            int retValue1 = (int) ReflectionHelper.invokeStaticMethod(Ins004PriStaticFunc.class, "doSomething04", int.class, 1);
            int retValue2 = (int) ReflectionHelper.invokeStaticMethod(Ins004PriStaticFunc.class, "doSomething04", boolean.class, true);
            Assert.assertEquals(100, retValue1);
            Assert.assertEquals(11, retValue2);
        } finally {
            MockHelper.restoreClass(Ins004PriStaticFunc.class);
        }
    }

}
