package com.helper.demo;

import com.helper.mock.MockHelper;
import com.helper.reflect.ReflectionHelper;
import com.helper.reflect.ReflectionHelperException;
import org.junit.Test;

/**
 * @author 1567731 at 2026/3/13
 */
public class D008PackageClassTest {

    @Test
    public void test01() throws ClassNotFoundException, ReflectionHelperException {
        // class
        Class<?> classIns008Class = Class.forName("com.helper.ins.Ins008Class");
        Object ins008 = ReflectionHelper.createInstance(classIns008Class);
        MockHelper.clearFunc(classIns008Class, "ds01", null);
        ReflectionHelper.invokeMethod(ins008, "ds01");
        MockHelper.restoreAll();
    }


}
