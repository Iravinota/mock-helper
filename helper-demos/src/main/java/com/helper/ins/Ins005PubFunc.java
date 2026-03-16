package com.helper.ins;

/**
 * @author 1567731 at 2026/3/12
 */
public class Ins005PubFunc {

    public void doSomething01() {
        System.out.println("ds01");
    }

    public int doSomething02() {
        System.out.println("ds02");
        return 11;
    }

    public void doSomething03(int a) {
        System.out.println("ds03");
    }

    public int doSomething04(int a, int b) {
        System.out.println("ds04");
        return 11;
    }

    public int doSomething05(int a) {
        System.out.println("ds05-int");
        return 11;
    }

    public int doSomething05(boolean x) {
        System.out.println("ds05-bool");
        return 11;
    }

}
