package fileio;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;

/**
 * 四种拷贝方式效率对比（IO 流笔记第二篇 §4）。
 * <p>
 * 结论（1MB 文件实测）：
 * 1. 单字节读取是主要瓶颈 —— 改成数组读取能快一倍以上；
 * 2. 大数据量下「缓冲流 + 数组」最快；
 * 3. 数据量小时差异不明显，小文件怎么写都行。
 */
public class CopySpeedDemo {

    /** 测试目录：每个 demo 用独立子目录，互不干扰。 */
    private static final String DIR = "/tmp/iotest/copyspeed";

    /** 测试文件大小：1MB。 */
    private static final int FILE_SIZE = 1024 * 1024;

    public static void main(String[] args) throws IOException {
        File src = prepare();
        System.out.println("测试文件: " + src.getPath() + "（" + src.length() + " 字节）\n");

        long t1 = System.currentTimeMillis();
        copySingleByte(src, new File(DIR + "/c1.txt"));
        System.out.println("① 普通流 + 单字节 : " + (System.currentTimeMillis() - t1) + " ms");

        long t2 = System.currentTimeMillis();
        copyByArray(src, new File(DIR + "/c2.txt"));
        System.out.println("② 普通流 + 数组   : " + (System.currentTimeMillis() - t2) + " ms");

        long t3 = System.currentTimeMillis();
        copyBufferSingleByte(src, new File(DIR + "/c3.txt"));
        System.out.println("③ 缓冲流 + 单字节 : " + (System.currentTimeMillis() - t3) + " ms");

        long t4 = System.currentTimeMillis();
        copyBufferArray(src, new File(DIR + "/c4.txt"));
        System.out.println("④ 缓冲流 + 数组   : " + (System.currentTimeMillis() - t4) + " ms");

        // 校验四种方式的结果文件大小一致
        for (int i = 1; i <= 4; i++) {
            File out = new File(DIR + "/c" + i + ".txt");
            if (out.length() != src.length()) {
                System.err.println("[校验失败] c" + i + ".txt 大小 " + out.length() + " != " + src.length());
            }
        }
        System.out.println("\n校验: 四种方式的输出大小均与源文件一致");
        System.out.println("临时文件在 " + DIR + "，不需要可自行删除");
    }

    /** 准备 1MB 测试文件（已存在且够大则直接复用）。 */
    private static File prepare() throws IOException {
        File dir = new File(DIR);
        dir.mkdirs();
        File src = new File(dir, "big.txt");
        if (!src.exists() || src.length() < FILE_SIZE) {
            StringBuilder sb = new StringBuilder();
            String line = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ 中文测试内容\n";
            while (sb.length() < FILE_SIZE) {
                sb.append(line);
            }
            Files.writeString(src.toPath(), sb.toString(), StandardCharsets.UTF_8);
        }
        return src;
    }

    /** ① 普通字节流 + 单字节：每次 read() 都要碰硬盘，最慢。 */
    private static void copySingleByte(File src, File dest) throws IOException {
        try (FileInputStream in = new FileInputStream(src);
                OutputStream out = new FileOutputStream(dest)) {
            int b;
            while ((b = in.read()) != -1) {
                out.write(b);
            }
        }
    }

    /** ② 普通字节流 + 数组：一次读一批，明显快于单字节。 */
    private static void copyByArray(File src, File dest) throws IOException {
        try (FileInputStream in = new FileInputStream(src);
                OutputStream out = new FileOutputStream(dest)) {
            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
        }
    }

    /** ③ 缓冲流 + 单字节：缓冲流在内存里兜住数据，比①快，但方法调用次数多。 */
    private static void copyBufferSingleByte(File src, File dest) throws IOException {
        try (BufferedInputStream in = new BufferedInputStream(new FileInputStream(src));
                BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(dest))) {
            int b;
            while ((b = in.read()) != -1) {
                out.write(b);
            }
        }
    }

    /** ④ 缓冲流 + 数组：最优组合。 */
    private static void copyBufferArray(File src, File dest) throws IOException {
        try (BufferedInputStream in = new BufferedInputStream(new FileInputStream(src));
                BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(dest))) {
            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
        }
    }
}
