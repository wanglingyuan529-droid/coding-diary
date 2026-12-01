package multithreading.callable;

import java.util.concurrent.Callable;

/** Callable 实现：call() 有返回值，还能抛受检异常（Runnable 做不到）。 */
public class MyCallable implements Callable<Integer> {
    @Override
    public Integer call() {
        int sum = 0;
        for (int i = 1; i <= 100; i++) {
            sum += i;
        }
        return sum;
    }
}
