package com.helper.demo;

import com.helper.ins.Ins005PubFunc;
import com.helper.mock.MockHelper;
import org.junit.Test;

/**
 * mvn test -Dtest=D00901Test,D00902Test。忘记执行MockHelper.restoreAll()，会使清空的函数一直处于清空状态
 *
 * @author 1567731 at 2026/3/13
 */
public class D009Test01Test {
    @Test
    public void test01() {
        MockHelper.clearFunc(Ins005PubFunc.class, "doSomething01", null);
        Ins005PubFunc foo = new Ins005PubFunc();
        foo.doSomething01();
    }

    @Test
    public void test02() {
        Ins005PubFunc foo = new Ins005PubFunc();
        foo.doSomething01();
    }
}
