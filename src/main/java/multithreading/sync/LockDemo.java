package multithreading.sync;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 用 ReentrantLock 解决多线程卖票的超卖问题。
 * <p>
 * 两个要点：
 * 1. lock() 与 unlock() 必须成对，unlock() 一定放 finally —— 中间抛异常也能释放锁；
 * 2. 判断余票和扣减余票必须在同一把锁内完成，否则仍会超卖。
 */
public class LockDemo {

    /** 剩余票数。 */
    private static int ticket = 100;

    /** 显式锁：多个线程共用同一把。 */
    private static final Lock LOCK = new ReentrantLock();

    public static void main(String[] args) throws Exception {
        Runnable sell = () -> {
            while (true) {
                LOCK.lock();
                try {
                    if (ticket <= 0) {
                        break;
                    }
                    try {
                        Thread.sleep(10);   // 模拟出票耗时，放大并发问题
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    ticket--;
                    System.out.println(Thread.currentThread().getName() + " 卖出，剩 " + ticket);
                } finally {
                    LOCK.unlock();          // 必须放 finally
                }
            }
        };

        Thread threadA = new Thread(sell, "A");
        Thread threadB = new Thread(sell, "B");
        threadA.start();
        threadB.start();
        threadA.join();
        threadB.join();
        System.out.println("最终票数: " + ticket);
    }
}
