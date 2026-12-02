package multithreading.sync;

/**
 * 生产者消费者：用 synchronized + wait/notifyAll 模拟「桌上最多放 5 个包子」。
 * <p>
 * 三个关键点：
 * 1. wait() 必须在 synchronized 块里调用，否则抛 IllegalMonitorStateException；
 * 2. 等待条件要用 while 而不是 if —— 线程被唤醒后要重新检查条件，防虚假唤醒；
 * 3. 改完数据后 notifyAll() 叫醒对方。
 */
public class ProducerConsumer {

    /** 锁对象：任意非 null 对象都能当锁。 */
    private static final Object LOCK = new Object();

    /** 桌上现有包子数。 */
    private static int count = 0;

    /** 桌上最多放几个。 */
    private static final int MAX = 5;

    public static void main(String[] args) throws Exception {
        Thread cook = new Thread(() -> {
            while (true) {
                synchronized (LOCK) {
                    while (count >= MAX) {          // 用 while，别用 if
                        try {
                            LOCK.wait();
                        } catch (InterruptedException e) {
                            return;
                        }
                    }
                    count++;
                    System.out.println("  厨师做好一个，桌上 " + count);
                    LOCK.notifyAll();
                }
            }
        });

        Thread eater = new Thread(() -> {
            while (true) {
                synchronized (LOCK) {
                    while (count == 0) {
                        try {
                            LOCK.wait();
                        } catch (InterruptedException e) {
                            return;
                        }
                    }
                    count--;
                    System.out.println("  食客吃掉一个，桌上 " + count);
                    LOCK.notifyAll();
                }
            }
        });

        // 设为守护线程：主线程结束后自动退出，不用手动 join
        cook.setDaemon(true);
        eater.setDaemon(true);
        cook.start();
        eater.start();
        Thread.sleep(1200);          // 跑 1.2 秒看效果
        System.out.println("演示结束");
        cook.interrupt();
        eater.interrupt();
    }
}
