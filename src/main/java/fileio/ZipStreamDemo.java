package fileio;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * 练习：压缩流（IO 流笔记第二篇 §18-§20）。
 * <p>
 * 三个要点：
 * 1. 压缩一个条目 = putNextEntry(entry) -> write(...) -> closeEntry()；
 * 2. 压缩目录时，压缩包内必须用相对路径（不能带绝对路径），否则解压后目录结构错乱；
 * 3. entry.getSize() 可能是 -1（压缩时没记录大小），要用流读出来才知道内容。
 */
public class ZipStreamDemo {

    /** 练习目录。 */
    private static final String DIR = "/tmp/iotest/zip";

    /** 练习用的源目录和 zip 文件。 */
    private static final String SRC_DIR = DIR + "/source";

    public static void main(String[] args) throws IOException {
        File dir = new File(DIR);
        dir.mkdirs();

        zipSingle();
        unzip();
        zipDirectory();
    }

    /** 压缩单个文件。 */
    private static void zipSingle() throws IOException {
        File zip = new File(DIR, "single.zip");
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zip))) {
            ZipEntry entry = new ZipEntry("hello.txt");
            zos.putNextEntry(entry);
            zos.write("压缩内容：你好世界".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }
        System.out.println("① 压缩单个文件 -> " + zip.getPath() + "（" + zip.length() + " 字节）");
    }

    /** 解压上面那个 zip，打印条目和内容。 */
    private static void unzip() throws IOException {
        File zip = new File(DIR, "single.zip");
        try (ZipInputStream zis = new ZipInputStream(
                new FileInputStream(zip), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                System.out.println("② 解压条目: " + entry.getName() + "（getSize=" + entry.getSize() + "）");
                System.out.println("   内容: " + readAll(zis));
            }
        }
    }

    /** 压缩整个目录（含子目录）。 */
    private static void zipDirectory() throws IOException {
        prepareDir(new File(SRC_DIR));
        File zip = new File(DIR, "dir.zip");

        try (ZipOutputStream zos = new ZipOutputStream(
                new FileOutputStream(zip), StandardCharsets.UTF_8)) {
            zipDir(new File(SRC_DIR), new File(SRC_DIR), zos);
        }
        System.out.println("\n③ 压缩目录 -> " + zip.getPath() + "（" + zip.length() + " 字节）");
        System.out.println("   压缩包内条目: " + listEntries(zip));
    }

    /**
     * 递归压缩目录。
     *
     * @param file   当前要处理的文件或目录
     * @param root   压缩包根目录，用来算相对路径
     * @param zos    zip 输出流
     */
    private static void zipDir(File file, File root, ZipOutputStream zos) throws IOException {
        File[] files = file.listFiles();

        if (files == null || files.length == 0) {
            // 空目录：建一个以 / 结尾的条目
            if (file != root) {
                String name = relativePath(file, root) + "/";
                zos.putNextEntry(new ZipEntry(name));
                zos.closeEntry();
            }
            return;
        }

        for (File f : files) {
            if (f.isDirectory()) {
                zipDir(f, root, zos);
            } else {
                // 相对路径：压缩包里不能出现绝对路径
                zos.putNextEntry(new ZipEntry(relativePath(f, root)));
                try (InputStream in = new FileInputStream(f)) {
                    byte[] buf = new byte[1024];
                    int len;
                    while ((len = in.read(buf)) != -1) {
                        zos.write(buf, 0, len);
                    }
                }
                zos.closeEntry();
            }
        }
    }

    /** 计算相对 root 的路径，比如 src/a.txt -> "a.txt"。 */
    private static String relativePath(File file, File root) {
        return file.getPath().substring(root.getPath().length() + 1).replace('\\', '/');
    }

    /** 读取流里的全部文本（用于打印条目内容）。 */
    private static String readAll(ZipInputStream zis) throws IOException {
        byte[] buf = new byte[1024];
        StringBuilder sb = new StringBuilder();
        int len;
        while ((len = zis.read(buf)) != -1) {
            sb.append(new String(buf, 0, len, StandardCharsets.UTF_8));
        }
        return sb.toString();
    }

    /** 列出 zip 里的条目名，用于验证压缩结果。 */
    private static List<String> listEntries(File zip) throws IOException {
        List<String> names = new ArrayList<>();
        try (ZipInputStream zis = new ZipInputStream(
                new FileInputStream(zip), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                names.add(entry.getName());
            }
        }
        return names;
    }

    /** 准备被压缩的目录结构：source/a.txt、source/sub/b.txt。 */
    private static void prepareDir(File dir) throws IOException {
        Files.createDirectories(new File(dir, "sub").toPath());
        Files.writeString(new File(dir, "a.txt").toPath(), "第一层的文件", StandardCharsets.UTF_8);
        Files.writeString(new File(dir, "sub/b.txt").toPath(), "子目录里的文件", StandardCharsets.UTF_8);
    }
}
