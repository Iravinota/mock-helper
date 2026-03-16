package com.helper.demo;

import com.helper.ins.Ins006PriFunc;
import com.helper.mock.MockHelper;
import com.helper.reflect.ReflectionHelper;
import com.helper.reflect.ReflectionHelperException;
import org.junit.Assert;
import org.junit.Test;

/**
 * 私有函数
 *
 * @author 1567731 at 2026/3/12
 */
public class D006PrivateFuncTest {

    /**
     * MockHelper: 清除某个函数的body，但是不会影响其它函数。指定按类清除，会影响所有这个类的对象
     */
    @Test
    public void test01() throws ReflectionHelperException {
        try {
            // 清除doSomething01()函数
            MockHelper.clearFunc(Ins006PriFunc.class, "doSomething01", null);
            Ins006PriFunc foo = new Ins006PriFunc();
            ReflectionHelper.invokeMethod(foo, "doSomething01");
            // 不影响doSomething02()函数
            int retValue2 = (int) ReflectionHelper.invokeMethod(foo, "doSomething02");
            Assert.assertEquals(11, retValue2);

            // 这个类的其它对象也会受影响
            Ins006PriFunc bar = new Ins006PriFunc();
            ReflectionHelper.invokeMethod(bar, "doSomething01");
        } finally {
            MockHelper.restoreClass(Ins006PriFunc.class);
        }
    }

    /**
     * MockHelper: 清除某个函数的body，不会影响其它函数。指定对象清除，同类对象也会受影响。
     */
    @Test
    public void test02() throws ReflectionHelperException {
        try {
            // 清除doSomething01()函数
            Ins006PriFunc foo = new Ins006PriFunc();
            MockHelper.clearFunc(foo, "doSomething01", null);
            ReflectionHelper.invokeMethod(foo, "doSomething01");
            // 不影响doSomething02()函数
            int retValue2 = (int) ReflectionHelper.invokeMethod(foo, "doSomething02");
            Assert.assertEquals(11, retValue2);

            // 同类对象也会受影响
            Ins006PriFunc bar = new Ins006PriFunc();
            ReflectionHelper.invokeMethod(bar, "doSomething01");    // 同类对象也受影响
        } finally {
            MockHelper.restoreClass(Ins006PriFunc.class);
        }
    }

}
