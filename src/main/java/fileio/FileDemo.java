package fileio;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class FileDemo {
    public static void main(String[] args) {
        // /home/iris/Study/Java/coding-diary/src/main/java
        // 练习一：创建文件
        File f = new File("/home/iris/Study/Java/coding-diary/src/main/java/a.txt");
        try {
            boolean bl = f.createNewFile();
            System.out.println("文件是否创建成功:" + bl);
        } catch (IOException e) {
            e.printStackTrace();
        }
        // 练习二：单个文件夹查找文件
        ArrayList<File> inDirFiles = findInDir(new File("/home/iris/Study/Java/coding-diary/src/main/java/"), ".txt");
        System.out.println(inDirFiles);

        // 练习三： 遍历所有层级查找
        ArrayList<File> allFiles = findAll(new File("/home/iris/Study/Java/coding-diary/src/main/java/"), ".txt");
        System.out.println(allFiles);

        // 练习四：删除单个文件
        deleteFile(new File("/home/iris/Study/Java/coding-diary/src/main/java/a.txt"));

        // 练习五：统计文件夹大小
        System.out.println(getSize(new File("/home/iris/Study/Java/coding-diary/src/main/java/")));

    }

    // 练习二：单个文件夹查找文件
    public static ArrayList<File> findInDir(File dir, String suffix) {
        ArrayList<File> result = new ArrayList<>();
        File[] files = dir.listFiles();
        if (files == null)
            return result;
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(suffix)) {
                result.add(f);
            }
        }
        return result;
    }

    // 练习三：遍历所有层级查找
    public static ArrayList<File> findAll(File dir, String suffix) {
        ArrayList<File> result = new ArrayList<>();
        File[] files = dir.listFiles();
        if (files == null)
            return result;
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(suffix)) {
                result.add(f);
            } else if (f.isDirectory()) {
                result.addAll(findAll(f, suffix));
            }
        }
        return result;
    }

    // 练习四： 删除文件
    public static void deleteFile(File f) {
        if (f.isFile())
            f.delete();
    }

    // 练习五：统计文件夹大小
    public static long getSize(File dir) {
        File[] files = dir.listFiles();
        if (files == null)
            return 0;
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
