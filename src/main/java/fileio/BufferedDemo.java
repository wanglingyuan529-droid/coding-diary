package fileio;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;

public class BufferedDemo {
    public static void main(String[] args) throws IOException {
        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream("/home/iris/Study/Demo/test1.txt"));
                BufferedOutputStream bos = new BufferedOutputStream(
                        new FileOutputStream("/home/iris/Study/Demo/test2.txt"))) {
            byte[] buf = new byte[1024];
            int len;
            while ((len = bis.read(buf)) != -1) {
                bos.write(buf, 0, len);
            }
        }
        try (BufferedReader br = new BufferedReader(new FileReader("/home/iris/Study/Demo/test1.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
            br.close();
        }
    }
}
