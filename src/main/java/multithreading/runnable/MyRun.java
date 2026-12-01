package multithreading.runnable;

/** Runnable 实现：线程要执行的任务写在 run() 里。 */
public class MyRun implements Runnable {
    @Override
    public void run() {
        for (int i = 0; i < 15; i++) {
            String name = Thread.currentThread().getName();
            System.out.println(name + " Hello world");
        }
    }
}
