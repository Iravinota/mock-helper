package com.helper.demo;

import com.helper.ins.Ins001ForSystemOut;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.PrintStream;

import static org.mockito.Mockito.mock;

/**
 * 屏蔽System.out、System.err输出
 *
 * @author 1567731 at 2026/3/11
 */
public class D002NoSystemErrTest {
    private static final PrintStream originOut = System.out;
    private static final PrintStream originErr = System.err;

    @BeforeClass
    public static void setUp() {
        PrintStream mockPrintStream = mock(PrintStream.class);
        System.setOut(mockPrintStream);
        System.setErr(mockPrintStream);
    }

    @AfterClass
    public static void tearDown() {
        System.setOut(originOut);
        System.setErr(originErr);
    }

    @Test
    public void test01() {
        Ins001ForSystemOut ins = new Ins001ForSystemOut();
        ins.print();
        ins.err();
    }
}
