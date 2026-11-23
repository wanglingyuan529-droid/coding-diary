package fileio;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class CopyDir {
    public static void main(String[] args) throws IOException {
        File src = new File("/home/iris/Study/Demo/");
        File dest = new File("/home/iris/Study/Test/");
        copyDir(src, dest);
    }

    static void copyDir(File src, File dest) throws IOException {
        dest.mkdirs();
        File[] files = src.listFiles();
        if (files == null)
            return;
        for (File f : files) {
            if (f.isFile()) {
                copyFile(f, new File(dest, f.getName()));
            } else {
                copyDir(f, new File(dest, f.getName()));
            }
        }
    }

    static void copyFile(File src, File dest) throws IOException {
        try (FileInputStream in = new FileInputStream(src);
                FileOutputStream out = new FileOutputStream(dest)) {
            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
        }
    }
}