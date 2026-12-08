package multithreading.threadclass;

public class DaemonThreadDemo {
    public static void main(String[] args) throws InterruptedException {
        Thread a = new Thread(() -> {
            while (true) {
                System.out.println("打印数据");
            }
        });
        a.setDaemon(true);
        a.start();
        Thread.sleep(2000);
        System.out.println("结束");
    }
}