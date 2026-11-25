package fileio;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * 练习：打印流（IO 流笔记第二篇 §14-§17）。
 * <p>
 * 要点：
 * 1. PrintStream 是字节打印流，System.out 就是它；
 * 2. PrintWriter 是字符打印流，支持指定编码，更适合写文本/日志；
 * 3. PrintWriter 会把 IOException 吞掉，写入是否成功要用 checkError() 判断。
 */
public class PrintStreamDemo {

    /** 练习目录。 */
    private static final String DIR = "/tmp/iotest/print";

    public static void main(String[] args) throws IOException {
        File dir = new File(DIR);
        dir.mkdirs();

        printStreamDemo(dir);
        printWriterDemo(dir);
        redirectOutDemo(dir);
    }

    /** PrintStream：println / print / printf。 */
    private static void printStreamDemo(File dir) throws IOException {
        File file = new File(dir, "print.txt");
        try (PrintStream ps = new PrintStream(new FileOutputStream(file))) {
            ps.println("第一行");                              // 打印并换行
            ps.print(123);                                     // 打印不换行
            ps.printf("%n%s = %d%n", "年龄", 25);              // 格式化输出
        }
        System.out.println("① PrintStream 输出内容:");
        System.out.println(Files.readString(file.toPath(), StandardCharsets.UTF_8));
    }

    /** PrintWriter：可指定编码，适合写日志。 */
    private static void printWriterDemo(File dir) throws IOException {
        File file = new File(dir, "pw.txt");
        try (PrintWriter pw = new PrintWriter(
                new FileWriter(file, StandardCharsets.UTF_8))) {
            pw.println("PrintWriter 测试");
            pw.printf("数字: %d%n", 100);
            // PrintWriter 不抛 IOException，要主动检查
            if (pw.checkError()) {
                System.err.println("[警告] PrintWriter 写入过程中出错");
            }
        }
        System.out.println("② PrintWriter 输出内容:");
        System.out.println(Files.readString(file.toPath(), StandardCharsets.UTF_8));
    }

    /** 把 System.out 重定向到文件（模拟把控制台日志存盘）。 */
    private static void redirectOutDemo(File dir) throws IOException {
        File file = new File(dir, "log.txt");

        // 先保存原标准输出，用完要还原，否则后续所有输出都会写进文件
        PrintStream originalOut = System.out;

        try (PrintStream fileOut = new PrintStream(new FileOutputStream(file))) {
            System.setOut(fileOut);
            System.out.println("这行会被重定向到文件");
            System.out.println("这一行也是");
        } finally {
            System.setOut(originalOut);   // 关键：还原，别让整个程序都在写文件
        }

        System.out.println("③ System.out 重定向后的文件内容:");
        System.out.println(Files.readString(file.toPath(), StandardCharsets.UTF_8));
    }
}
