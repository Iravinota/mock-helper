package com.helper.ins;

/**
 * 内部还有private/private static类
 *
 * @author 1567731 at 2026/3/13
 */
public class Ins007Class {

    private PriClass01 pri01;

    public void doSomething01() {
        System.out.println("public outer class: doSomething01");
        pri01.ds01();   // 复杂的操作，用MockHelper屏蔽
    }

    private class PriClass01 {

        private void ds01() {
            System.out.println("private inner class: ds01");
        }

        private int ds02(int a) {
            System.out.println("private inner class: ds02");
            return 11;
        }

    }

    private static class PriClass02 {

        private void ds01() {
            System.out.println("private static inner class: ds01");
        }

        private int ds02(int a) {
            System.out.println("private static inner class: ds02");
            return 11;
        }

    }

}
