package multithreading.pool;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 用 Executors 工厂方法创建固定大小的线程池。
 * <p>
 * 三个要点：
 * 1. newFixedThreadPool(3) 固定 3 个核心线程，提交 5 个任务时多出的 2 个排队等；
 * 2. 任务由池内已存在的线程执行，线程名是 pool-1-thread-N，不是每次新建线程；
 * 3. shutdown() 之后不能再提交任务，awaitTermination() 等队列里的任务跑完才返回。
 */
public class ThreadPoolDemo {

    public static void main(String[] args) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(3);
        try {
            for (int i = 1; i <= 5; i++) {
                int taskNo = i;
                pool.execute(() -> System.out.println(
                        "任务" + taskNo + "由" + Thread.currentThread().getName() + "执行"));
            }
        } finally {
            // 放在 finally 里：即使提交任务时抛异常，线程池也能正常关闭，不会泄漏
            pool.shutdown();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }
        System.out.println("over");
    }
}
