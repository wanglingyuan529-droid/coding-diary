package multithreading.callable;

import java.util.concurrent.FutureTask;

/**
 * 方式三：实现 Callable，用 FutureTask 包一层再交给 Thread。
 * <p>
 * 与前两种的区别：能拿到线程的返回值，futureTask.get() 会阻塞到线程执行完。
 */
public class CallableDemo {
    public static void main(String[] args) throws Exception {
        MyCallable task = new MyCallable();
        FutureTask<Integer> futureTask = new FutureTask<>(task);
        Thread thread = new Thread(futureTask);
        thread.start();
        Integer result = futureTask.get();   // 阻塞等结果
        System.out.println("1~100 求和结果: " + result);
    }
}
