package com.helper.demo;

import com.helper.ins.Ins001ForSystemOut;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.PrintStream;

import static org.mockito.Mockito.mock;

/**
 * 屏蔽System.out输出
 *
 * @author 1567731 at 2026/3/11
 */
public class D001NoSystemOutTest {
    private static final PrintStream originOut = System.out;

    @BeforeClass
    public static void setUp() {
        PrintStream mockPrintStream = mock(PrintStream.class);
        System.setOut(mockPrintStream);
    }

    @AfterClass
    public static void tearDown() {
        System.setOut(originOut);
    }

    @Test
    public void test01() {
        Ins001ForSystemOut ins = new Ins001ForSystemOut();
        ins.print();
    }
}
