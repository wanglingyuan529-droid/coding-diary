package multithreading.sync;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Random;

/**
 * 抢红包：5 个线程抢 100 元，共 3 个包，模拟并发加锁抢钱。
 * <p>
 * 原文件叫 PrintABCD，名字和内容（抢红包）毫无关系。
 * 三个要点：
 * 1. 金额一律用 BigDecimal，double 会出现 0.1 + 0.2 != 0.3 这种精度误差；
 * 2. 随机上界 max = 余额 - 剩余包数×0.01，保证后面的每个包至少还能分到 0.01 元；
 * 3. 「判断余额 + 扣减余额 + 减少包数」必须在同一把锁里完成，否则余额会被抢成负数、包数会超发。
 */
public class RedPacketDemo {

    private static final Object LOCK = new Object();

    /** 每个红包最少 0.01 元。 */
    private static final BigDecimal MIN = new BigDecimal("0.01");

    /** 剩余金额。 */
    private static BigDecimal balance = new BigDecimal("100.00");

    /** 剩余红包个数。 */
    private static int remain = 3;

    private static final Random RANDOM = new Random();

    public static void main(String[] args) throws InterruptedException {
        Runnable grab = () -> {
            synchronized (LOCK) {
                String name = Thread.currentThread().getName();
                if (remain == 0) {
                    System.out.println(name + " 没抢到");
                    return;
                }

                BigDecimal prize;
                if (remain == 1) {
                    // 最后一个包不再随机，余额全给它
                    prize = balance;
                } else {
                    // 先保证后面每个包都至少留 1 分钱，剩下的才是本轮可抢的上界
                    BigDecimal max = balance.subtract(MIN.multiply(BigDecimal.valueOf(remain - 1)));
                    prize = BigDecimal.valueOf(RANDOM.nextDouble(MIN.doubleValue(), max.doubleValue()))
                            .setScale(2, RoundingMode.HALF_UP);
                }

                balance = balance.subtract(prize);
                remain--;
                System.out.println(name + " 抢到 " + prize + " 元，余 " + balance + " 元 / " + remain + " 个包");
            }
        };

        Thread[] threads = new Thread[5];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(grab, "A" + (i + 1));
        }
        for (Thread t : threads) {
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
    }
}
