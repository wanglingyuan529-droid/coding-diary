package multithreading.pool;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 手工构造 ThreadPoolExecutor，把 7 个构造参数的含义摊开看清楚。
 * <p>
 * 参数含义：
 * 1. corePoolSize = 2：常驻线程数；
 * 2. maximumPoolSize = 4：线程池最多 4 个线程；
 * 3. keepAliveTime = 60 秒：超出核心数的空闲线程活多久被回收；
 * 4. workQueue 容量 10：核心线程占满后，新任务先进队列；
 * 5. AbortPolicy：队列也满了就抛 RejectedExecutionException。
 * <p>
 * 本演示只提交 6 个任务：2 个占满核心线程，剩下 4 个全部进队列排队，
 * 最大线程数 4 根本用不上 —— 这就是「核心数 + 队列」优先于「最大数」的规则。
 */
public class CustomThreadPool {

    public static void main(String[] args) throws InterruptedException {
        // ThreadPoolExecutor 实现了 AutoCloseable，try-with-resources 会自动 shutdown + 等任务结束
        try (ThreadPoolExecutor executor = new ThreadPoolExecutor(
                2, 4, 60, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(10),
                new ThreadPoolExecutor.AbortPolicy())) {

            for (int i = 1; i <= 6; i++) {
                int taskNo = i;
                executor.execute(() -> {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        // 被中断说明线程池要收了，恢复中断标志后直接结束任务
                        Thread.currentThread().interrupt();
                        return;
                    }
                    System.out.println("  任务" + taskNo + " 线程=" + Thread.currentThread().getName());
                });
            }
        }
        System.out.println("完成");
    }
}
