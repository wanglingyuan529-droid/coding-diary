package multithreading.runnable;

/**
 * 方式一：实现 Runnable 接口，再交给 Thread 启动。
 * <p>
 * 好处：同一个 Runnable 实例可以传给多个 Thread，天然共享同一份数据。
 */
public class RunnableDemo {
    public static void main(String[] args) {
        MyRun task = new MyRun();
        Thread threadA = new Thread(task);
        Thread threadB = new Thread(task);
        threadA.setName("线程A");
        threadB.setName("线程B");
        threadA.start();
        threadB.start();
    }
}
