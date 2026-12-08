package multithreading.sync;

import java.util.concurrent.locks.ReentrantLock;

public class ReentrantLockDemo {
    private static final ReentrantLock LOCK = new ReentrantLock();
    private static int ticket = 100;

    public static void main(String[] args) throws Exception {
        Runnable task = () -> {
            while (true) {
                try {
                    LOCK.lock();
                    if (ticket > 0) {
                        ticket--;
                        System.out.println("买票员:" + Thread.currentThread().getName() + "卖出一张票，剩余" + ticket);
                    } else {
                        break;
                    }

                } finally {
                    LOCK.unlock();
                }
            }
        };

        Thread t1 = new Thread(task, "A");
        t1.start();

        Thread t2 = new Thread(task, "B");
        t2.start();
    }
}
