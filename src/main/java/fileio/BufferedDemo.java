package fileio;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;

/**
 * 缓冲流基本用法（IO 流笔记第二篇 §2 ~ §3）。
 * <p>
 * 两个要点：
 * 1. 缓冲流必须"包"在普通流外面 —— 构造器接收的是另一个流，不是文件路径；
 *    写成 new BufferedInputStream("path") 是编译错误。
 * 2. 缓冲流在内存里开 8KB 缓冲区，一次从硬盘读一批，之后从内存里慢慢给，
 *    所以"读一个字节"不再每次都碰硬盘。
 */
public class BufferedDemo {

    /** 用户主目录，避免把 /home/iris 这种用户名硬编码进代码。 */
    private static final String HOME = System.getProperty("user.home");

    private static final File SRC = new File(HOME, "Study/Demo/test1.txt");
    private static final File DEST = new File(HOME, "Study/Demo/test2.txt");

    public static void main(String[] args) throws IOException {
        if (!SRC.isFile()) {
            System.out.println("源文件不存在: " + SRC + "，请先准备一个文本文件");
            return;
        }

        // ① 字节缓冲流：BufferedInputStream 包住 FileInputStream
        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(SRC));
                BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(DEST))) {
            byte[] buf = new byte[1024];
            int len;
            while ((len = bis.read(buf)) != -1) {
                bos.write(buf, 0, len);
            }
        }
        System.out.println("字节流拷贝完成 -> " + DEST);

        // ② 字符缓冲流：readLine() 一次读一整行，返回 null 表示读完（不是 -1）
        try (BufferedReader br = new BufferedReader(new FileReader(SRC))) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
        }
        // 这里不要再写 br.close()：try-with-resources 退出时已自动关闭
    }
}
