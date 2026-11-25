package fileio;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 目录拷贝：递归遍历目录树，把整个目录连同子目录一起复制到目标位置。
 * <p>
 * 三个要点：
 * 1. 递归处理：遇到文件就拷贝，遇到子目录就递归；
 * 2. 目标目录用 mkdirs() 建（多级目录一次建出来）；
 * 3. 每个文件用 try-with-resources 保证流一定被关闭。
 * <p>
 * ⚠️ 这个程序会真的复制目录，运行前确认 SRC 和 DEST 是你想要的位置。
 */
public class CopyDir {

    /** 用户主目录，避免把 /home/iris 硬编码进代码。 */
    private static final String HOME = System.getProperty("user.home");

    /** 源目录与目标目录：按需改成你想复制的内容。 */
    private static final File SRC = new File(HOME, "Study/Demo/");
    private static final File DEST = new File(HOME, "Study/Test/");

    public static void main(String[] args) throws IOException {
        if (!SRC.isDirectory()) {
            System.out.println("源目录不存在: " + SRC);
            return;
        }
        copyDir(SRC, DEST);
        System.out.println("复制完成: " + SRC + " -> " + DEST);
    }

    /** 递归复制目录。 */
    static void copyDir(File src, File dest) throws IOException {
        dest.mkdirs();
        File[] files = src.listFiles();
        if (files == null) {
            return;   // 目录不存在或无权限
        }
        for (File f : files) {
            if (f.isFile()) {
                copyFile(f, new File(dest, f.getName()));
            } else {
                copyDir(f, new File(dest, f.getName()));
            }
        }
    }

    /** 单文件拷贝：1024 字节一批。 */
    static void copyFile(File src, File dest) throws IOException {
        try (InputStream in = new FileInputStream(src);
                OutputStream out = new FileOutputStream(dest)) {
            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
        }
    }
}
