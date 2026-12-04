package exceptions;

/**
 * 异常处理基础演示：算术异常、finally、多 catch、主动抛出、自定义异常。
 * <p>
 * 几个要点：
 * 1. 非受检异常（RuntimeException 家族）不需要强制 try-catch，但捕获后能拿到更友好的提示；
 * 2. finally 无论 try 正常结束还是抛异常都会执行；
 * 3. 多个 catch 必须子类在前、父类在后，否则编译报错（父类已经把子类兜住了）；
 * 4. 自定义异常继承 RuntimeException 是非受检异常，继承 Exception 才强制处理。
 */
public class ExceptionDemo {

    public static void check(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("不能为负");
        }
    }

    /**
     * 自定义非受检异常：继承 RuntimeException，调用方可以不写 try-catch。
     */
    static class MyEx extends RuntimeException {
        MyEx(String m) {
            super(m);
        }
    }

    public static void main(String[] args) {
        // 1. 算术异常：整数除零
        try {
            @SuppressWarnings("unused")
            int x = 10 / 0;
        } catch (ArithmeticException e) {
            System.out.println("除零: " + e.getMessage());
        }

        // 2. finally 一定执行
        try {
            System.out.println("try");
        } finally {
            System.out.println("finally");
        }

        // 3. 多个 catch：子类在前、父类在后
        try {
            String s = null;
            s.length();
            System.out.println("不会执行");
        } catch (NullPointerException e) {
            System.out.println("NPE");
        } catch (Exception e) {
            System.out.println("兜底");
        }

        // 4. 方法内部主动抛出，外部捕获
        try {
            check(-1);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        // 5. 自定义异常
        try {
            throw new MyEx("自定义");
        } catch (MyEx e) {
            System.out.println(e.getMessage());
        }
    }
}
