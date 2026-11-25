package fileio;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

/**
 * File 类常用操作练习。
 * <p>
 * 五个练习：创建文件、单层查找、递归查找、删除文件、统计文件夹大小。
 * <p>
 * 注意：这些操作作用在 BASE_DIR（本项目源码目录）上，程序结尾会删掉自己创建的 a.txt。
 */
public class FileDemo {

    /** 用户主目录，避免把 /home/iris 硬编码进代码。 */
    private static final String HOME = System.getProperty("user.home");

    /** 练习作用的目录：本项目源码目录。 */
    private static final File BASE_DIR = new File(HOME, "Study/Java/coding-diary/src/main/java");

    /** 练习用的临时文件（创建后会在最后被删除）。 */
    private static final File TEMP_FILE = new File(BASE_DIR, "a.txt");

    public static void main(String[] args) throws IOException {
        // 练习一：创建文件
        boolean created = TEMP_FILE.createNewFile();
        System.out.println("文件是否创建成功: " + created);

        // 练习二：单层查找 .txt 文件
        ArrayList<File> inDirFiles = findInDir(BASE_DIR, ".txt");
        System.out.println("单层查找: " + inDirFiles);

        // 练习三：递归查找所有层级
        ArrayList<File> allFiles = findAll(BASE_DIR, ".txt");
        System.out.println("递归查找: " + allFiles);

        // 练习四：删除文件
        deleteFile(TEMP_FILE);

        // 练习五：统计目录大小
        System.out.println("目录大小: " + getSize(BASE_DIR) + " 字节");
    }

    /** 单层查找：只扫当前目录，不进子目录。 */
    public static ArrayList<File> findInDir(File dir, String suffix) {
        ArrayList<File> result = new ArrayList<>();
        File[] files = dir.listFiles();
        if (files == null) {
            return result;
        }
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(suffix)) {
                result.add(f);
            }
        }
        return result;
    }

    /** 递归查找：子目录里的文件也算上。 */
    public static ArrayList<File> findAll(File dir, String suffix) {
        ArrayList<File> result = new ArrayList<>();
        File[] files = dir.listFiles();
        if (files == null) {
            return result;
        }
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(suffix)) {
                result.add(f);
            } else if (f.isDirectory()) {
                result.addAll(findAll(f, suffix));
            }
        }
        return result;
    }

    /** 删除文件（只能删文件，不能删目录）。 */
    public static void deleteFile(File file) {
        if (file.isFile()) {
            file.delete();
        }
    }

    /** 统计目录大小：递归累加所有文件字节数。 */
    public static long getSize(File dir) {
        File[] files = dir.listFiles();
        if (files == null) {
            return 0;
        }
        long total = 0;
        for (File f : files) {
            if (f.isFile()) {
                total += f.length();
            } else {
                total += getSize(f);
            }
        }
        return total;
    }
}
