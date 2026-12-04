package multithreading.sync;

/**
 * 两个线程交替卖票，共 100 张，用 wait/notify 轮流交棒。
 * <p>
 * 原文件叫 PrintABC，名字和内容（卖票）毫无关系。
 * 与 LockDemo 的区别：LockDemo 只要求「不超卖」，锁一抢到就卖；
 * 这里额外要求两个线程一替一张地卖，所以每次卖完要 wait 交出锁、等对方卖完再叫醒自己。
 * <p>
 * 注意：sleep 千万不要放在 synchronized 块里 —— 持锁睡觉会把另一个线程一起拖住。
 */
public class TicketSaleDemo {

    private static final Object LOCK = new Object();

    /** 剩余票数。 */
    private static int tickets = 100;

    public static void main(String[] args) throws InterruptedException {
        Runnable seller = () -> {
            while (true) {
                synchronized (LOCK) {
                    if (tickets <= 0) {
                        LOCK.notifyAll();
                        return;
                    }
                    System.out.println(Thread.currentThread().getName()
                            + " 卖出第 " + tickets + " 张，剩余 " + (tickets - 1));
                    tickets--;
                    LOCK.notifyAll();
                    // 还有票就交棒给对方，自己等下一轮
                    if (tickets > 0) {
                        try {
                            LOCK.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                }
            }
        };

        Thread a = new Thread(seller, "A");
        Thread b = new Thread(seller, "B");
        a.start();
        b.start();
        a.join();
        b.join();
        System.out.println("票卖完了");
    }
}
