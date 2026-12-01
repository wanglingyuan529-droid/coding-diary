package multithreading.threadclass;

/**
 * 方式二：继承 Thread 并重写 run()。
 * <p>
 * 缺点：Java 单继承，继承 Thread 后就不能再继承别的类，
 * 而且线程任务和线程本身耦合在一起。
 */
public class MyThread extends Thread {

    public static void main(String[] args) {
        MyThread threadA = new MyThread();
        MyThread threadB = new MyThread();
        threadA.setName("线程A");
        threadB.setName("线程B");
        threadA.start();
        threadB.start();
    }

    @Override
    public void run() {
        for (int i = 0; i < 5; i++) {
            System.out.println(getName() + " 执行: " + i);
        }
    }
}
