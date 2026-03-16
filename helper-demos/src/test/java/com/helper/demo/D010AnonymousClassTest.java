package com.helper.demo;

import com.helper.ins.Ins010AnonymousClass;
import com.helper.mock.MockHelper;
import com.helper.reflect.ReflectionHelper;
import org.junit.Assert;
import org.junit.Test;

/**
 * 匿名类，和lambda表达式
 *
 * @author 1567731 at 2026/3/13
 */
public class D010AnonymousClassTest {

    @Test
    public void test01() {
        Ins010AnonymousClass ins010 = new Ins010AnonymousClass();
        ins010.callFoo01();   // 正常执行函数会输出aaa
    }

    /**
     * 匿名类
     */
    @Test
    public void test02_anonymous01() throws ClassNotFoundException {
        // class
        Class<?> classIFooAnonymous = ReflectionHelper.getAnonymousClass(Ins010AnonymousClass.class, 1);
        MockHelper.clearFunc(classIFooAnonymous, "ds01", null);     // 清空匿名类的指定函数

        Ins010AnonymousClass ins010 = new Ins010AnonymousClass();
        ins010.callFoo01();   // 不会输出任何值

        MockHelper.restoreAll();
    }

    /**
     * 匿名类
     */
    @Test
    public void test02_anonymous02() throws ClassNotFoundException {
        // class
        Class<?> classIBarAnonymous = ReflectionHelper.getAnonymousClass(Ins010AnonymousClass.class, 2);
        MockHelper.clearFunc(classIBarAnonymous, "ds02", new Class[]{int.class}, 100);     // 清空匿名类的指定函数

        Ins010AnonymousClass ins010 = new Ins010AnonymousClass();
        int retValue = ins010.callBar01();   // 不会输出任何值
        Assert.assertEquals(100, retValue);

        MockHelper.restoreAll();
    }

    /**
     * lambda表达式
     */
    @Test
    public void test03_lambda01() {
        String lambdaMethodName = ReflectionHelper.getLambdaMethodName("callFoo02", 1);
        MockHelper.clearFunc(Ins010AnonymousClass.class, lambdaMethodName, null);
        Ins010AnonymousClass ins010 = new Ins010AnonymousClass();
        ins010.callFoo02();  // 不会输出任何值

        MockHelper.restoreAll();
    }

    /**
     * lambda表达式
     */
    @Test
    public void test03_lambda02() {
        String lambdaMethodName = ReflectionHelper.getLambdaMethodName("callBar02", 2);
        MockHelper.clearFunc(Ins010AnonymousClass.class, lambdaMethodName, new Class[]{int.class}, 100);
        Ins010AnonymousClass ins010 = new Ins010AnonymousClass();
        int retValue = ins010.callBar02();  // 不会输出任何值，返回指定的值
        Assert.assertEquals(100, retValue);

        MockHelper.restoreAll();
    }

    @Test
    public void test03_lambda03() {
        String lambdaMethodName = ReflectionHelper.getLambdaMethodName(null, 0);
        MockHelper.clearFunc(Ins010AnonymousClass.class, lambdaMethodName, new Class[]{int.class}, 100);
        Ins010AnonymousClass ins010 = new Ins010AnonymousClass();
        int retValue = ins010.callBar03();  // 不会输出任何值，返回指定的值
        Assert.assertEquals(100, retValue);

        MockHelper.restoreAll();
    }

}
