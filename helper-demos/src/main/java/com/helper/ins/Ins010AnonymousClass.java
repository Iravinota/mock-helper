package com.helper.ins;

/**
 * compile生成的class文件中，匿名类用$1之类的后缀标记
 *
 * @author 1567731 at 2026/3/13
 */
public class Ins010AnonymousClass {

    public interface IFoo {
        void ds01();
    }

    public interface IBar {
        int ds02(int a);
    }

    // lambda$new$0
    private IBar pbar = (a) -> {
        System.out.println("ccc");
        return 12;
    };

    ////////////////// 匿名类 //////////////

    public void callFoo01() {
        // 这个匿名类会生成Ins010AnonymousClass$1.class
        IFoo iFoo = new IFoo() {
            @Override
            public void ds01() {
                System.out.println("aaa");
            }
        };
        iFoo.ds01();
    }

    public int callBar01() {
        IBar iBar = new IBar() {
            @Override
            public int ds02(int a) {
                System.out.println("bbb");
                return 11;
            }
        };
        return iBar.ds02(0);
    }

    /////////////// lambda //////////////////

    // lambda表达式会在外部类（即Ins010AnonymousClass）生成私有静态函数 lambda$callFoo2$0() ，核心逻辑就在这里
    // lambda$callFoo02$1
    public void callFoo02() {
        IFoo iFoo = () -> System.out.println("bbb");
        iFoo.ds01();
    }

    // lambda$callBar02$2
    public int callBar02() {
        IBar iBar = a -> {
            System.out.println("bbb");
            return 11;
        };
        return iBar.ds02(0);
    }

    public int callBar03() {
        return pbar.ds02(0);
    }

}
