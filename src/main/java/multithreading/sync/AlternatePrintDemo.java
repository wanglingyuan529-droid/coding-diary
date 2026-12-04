package multithreading.sync;

/**
 * 两个线程严格交替打印：A 打奇数、B 打偶数，从 1 到 100。
 * <p>
 * 原文件叫 PrintAB，但逻辑其实只是「两个线程抢着打印奇数」，没有交替效果。
 * 这里改成真正的轮流交棒，要点：
 * 1. 该谁打印由当前数字的奇偶决定，轮不到自己就 wait 让出锁；
 * 2. 打完一个数就 notifyAll() 叫醒对方；
 * 3. 等待用 while 而不是 if —— 被唤醒后重新检查条件，防虚假唤醒。
 */
public class AlternatePrintDemo {

    private static final Object LOCK = new Object();

    /** 下一个要打印的数，从 1 开始。 */
    private static int next = 1;

    private static final int MAX = 100;

    public static void main(String[] args) throws InterruptedException {
        Thread a = new Thread(() -> print(true), "A");
        Thread b = new Thread(() -> print(false), "B");
        a.start();
        b.start();
        a.join();
        b.join();
    }

    /**
     * @param odd true 表示这个线程只打奇数，false 只打偶数
     */
    private static void print(boolean odd) {
        while (true) {
            synchronized (LOCK) {
                // 不轮到自己（或已打完）就一直等
                while (next <= MAX && (next % 2 == 1) != odd) {
                    try {
                        LOCK.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                if (next > MAX) {
                    LOCK.notifyAll();
                    return;
                }
                System.out.println(Thread.currentThread().getName() + " -> " + next);
                next++;
                LOCK.notifyAll();
            }
        }
    }
}
