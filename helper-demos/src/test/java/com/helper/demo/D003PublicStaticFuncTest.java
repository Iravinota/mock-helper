package com.helper.demo;

import com.helper.ins.Ins002PubStaticFunc;
import com.helper.mock.MockHelper;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.MockedStatic;

import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * mock普通类的public static函数
 *
 * @author 1567731 at 2026/3/11
 */
public class D003PublicStaticFuncTest {

    /**
     * mockito: 不执行public static函数，不关心其返回值
     */
    @Test
    public void test01() {
        // 使用mockito的mockStatic对类进行mock，此时执行其中的public static函数，不会执行真正的内容
        try (MockedStatic<Ins002PubStaticFunc> mockedStatic = mockStatic(Ins002PubStaticFunc.class)) {
            Ins002PubStaticFunc.doSomething01();
            Ins002PubStaticFunc.doSomething02();
        }
    }

    /**
     * mockito: 不执行public static函数，设置函数返回值
     */
    @Test
    public void test02() {
        // 使用mockito的mockStatic对类进行mock，此时执行其中的public static函数，不会执行真正的内容
        try (MockedStatic<Ins002PubStaticFunc> mockedStatic = mockStatic(Ins002PubStaticFunc.class)) {
            mockedStatic.when(Ins002PubStaticFunc::doSomething02).thenReturn(100);  // 函数返回值变成了100
            int retValue = Ins002PubStaticFunc.doSomething02();
            Assert.assertEquals(100, retValue);
        }
    }

    /**
     * MockHelper: 清空函数体，不关心其返回值
     */
    @Test
    public void test03() {
        MockHelper.clearFunc(Ins002PubStaticFunc.class, "doSomething01", null);
        Ins002PubStaticFunc.doSomething01();
        MockHelper.restoreAll();
    }

    /**
     * MockHelper: 清空函数体，设置返回值
     */
    @Test
    public void test04() {
        try {
            MockHelper.clearFunc(Ins002PubStaticFunc.class, "doSomething02", null, 100);
            int retValue = Ins002PubStaticFunc.doSomething02();
            Assert.assertEquals(100, retValue);
        } finally {
            MockHelper.restoreClass(Ins002PubStaticFunc.class);
        }
    }

    /**
     * MockHelper: public static 函数带参数但是唯一函数
     */
    @Test
    public void test05() {
        try {
            MockHelper.clearFunc(Ins002PubStaticFunc.class, "doSomething03", null, 100);
            int retValue = Ins002PubStaticFunc.doSomething03(1, 2);
            Assert.assertEquals(100, retValue);
        } finally {
            MockHelper.restoreClass(Ins002PubStaticFunc.class);
        }
    }

    /**
     * MockHelper: public static 函数带参数，有重载
     */
    @Test
    public void test06() {
        try {
            MockHelper.clearFunc(Ins002PubStaticFunc.class, "doSomething04", new Class<?>[]{int.class}, 100);
            int retValue = Ins002PubStaticFunc.doSomething04(1);
            Assert.assertEquals(100, retValue);
        } finally {
            MockHelper.restoreClass(Ins002PubStaticFunc.class);
        }
    }

    /**
     * MockHelper原始函数: 多个返回值
     */
    @Test
    public void test07() {
        try {
            MockHelper.clearFuncAnd(Ins002PubStaticFunc.class, "doSomething02").thenReturn(1, 2, 3).apply();
            int retValue1 = Ins002PubStaticFunc.doSomething02();
            int retValue2 = Ins002PubStaticFunc.doSomething02();
            int retValue3 = Ins002PubStaticFunc.doSomething02();
            Assert.assertEquals(1, retValue1);
            Assert.assertEquals(2, retValue2);
            Assert.assertEquals(3, retValue3);
        } finally {
            MockHelper.restoreClass(Ins002PubStaticFunc.class);
        }
    }

}
