package com.helper.demo;

import com.helper.ins.Ins005PubFunc;
import com.helper.mock.MockHelper;
import org.junit.Assert;
import org.junit.Test;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * MockHelper.clearFunc()可以清空某个函数体，但不影响其它函数，所以可以用于在测试中跳过某些函数继续执行。
 *
 * @author 1567731 at 2026/3/12
 */
public class D005PublicFuncTest {

    /**
     * mockito: mock的对象，其public函数都不会再被执行
     */
    @Test
    public void test01() {
        Ins005PubFunc fooMock = mock(Ins005PubFunc.class);
        fooMock.doSomething01();    // 不会真正执行此函数，因此不会在控制台输出内容
        fooMock.doSomething02();
        fooMock.doSomething03(1);
        fooMock.doSomething04(1, 2);
        fooMock.doSomething05(1);
        fooMock.doSomething05(true);
    }

    /**
     * mockito: mock函数指定返回值
     */
    @Test
    public void test02() {
        Ins005PubFunc fooMock = mock(Ins005PubFunc.class);
        when(fooMock.doSomething02()).thenReturn(100);
        int retValue = fooMock.doSomething02();
        Assert.assertEquals(100, retValue);
    }

    /**
     * mockito: mock函数在特定参数下指定返回值，否则返回默认值（0/false/null）
     */
    @Test
    public void test03() {
        Ins005PubFunc fooMock = mock(Ins005PubFunc.class);

        // mock函数在特定参数时返回指定值
        when(fooMock.doSomething04(eq(10), eq(10))).thenReturn(100);
        int retValue1 = fooMock.doSomething04(10, 10);
        Assert.assertEquals(100, retValue1);

        // 没有特殊指定的返回默认值
        int retValue2 = fooMock.doSomething04(1, 1);
        Assert.assertEquals(0, retValue2);
    }

    /**
     * MockHelper: 清除某个函数的body，但是不会影响其它函数。指定按类清除，会影响所有这个类的对象
     */
    @Test
    public void test04() {
        try {
            // 清除doSomething01()函数
            MockHelper.clearFunc(Ins005PubFunc.class, "doSomething01", null);
            Ins005PubFunc foo = new Ins005PubFunc();
            foo.doSomething01();
            // 不影响doSomething02()函数
            int retValue2 = foo.doSomething02();
            Assert.assertEquals(11, retValue2);

            // 这个类的其它对象也会受影响
            Ins005PubFunc bar = new Ins005PubFunc();
            bar.doSomething01();
        } finally {
            MockHelper.restoreClass(Ins005PubFunc.class);
        }
    }

    /**
     * MockHelper: 清除某个函数的body，不会影响其它函数。指定对象清除，同类对象也会受影响。
     */
    @Test
    public void test05() {
        try {
            // 清除doSomething01()函数
            Ins005PubFunc foo = new Ins005PubFunc();
            MockHelper.clearFunc(foo, "doSomething01", null);
            foo.doSomething01();
            // 不影响doSomething02()函数
            int retValue2 = foo.doSomething02();
            Assert.assertEquals(11, retValue2);

            // 同类对象也会受影响
            Ins005PubFunc bar = new Ins005PubFunc();
            bar.doSomething01();    // 同类对象也不再执行函数体
        } finally {
            MockHelper.restoreClass(Ins005PubFunc.class);
        }
    }

    /**
     * MockHelper: MockHelper.restoreClass()恢复字节码后，后续对象不再会受影响
     */
    @Test
    public void test06() {
        try {
            // 清除doSomething01()函数
            Ins005PubFunc foo = new Ins005PubFunc();
            MockHelper.clearFunc(foo, "doSomething01", null);
            foo.doSomething01();
            // 恢复字节码
            System.out.println("restore bytecode");
            MockHelper.restoreClass(Ins005PubFunc.class);

            // 字节码恢复后，其它对象不再受影响
            Ins005PubFunc bar = new Ins005PubFunc();
            bar.doSomething01();
        } finally {
            MockHelper.restoreClass(Ins005PubFunc.class);
        }
    }


}
