package fileio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * 练习：用转换流做编码转换（IO 流笔记第二篇 §6-§9）。
 * <p>
 * 场景：老文件是 GBK 编码，要转成 UTF-8 保存。
 * <p>
 * 为什么必须用转换流：FileReader / FileWriter 用的是系统默认编码，改不了；
 * 要指定编码就得用 InputStreamReader / OutputStreamWriter 包一层字节流。
 */
public class TranscodeDemo {

    /** 练习目录。 */
    private static final String DIR = "/tmp/iotest/transcode";

    public static void main(String[] args) throws IOException {
        File dir = new File(DIR);
        dir.mkdirs();
        File gbkFile = new File(dir, "gbk.txt");
        File utf8File = new File(dir, "utf8.txt");

        // 准备：写一个 GBK 编码的文件（模拟老文件）
        writeGbk(gbkFile);
        System.out.println("源文件(GBK): " + gbkFile.getPath());

        // 转码：GBK 读入 -> UTF-8 写出
        transcode(gbkFile, utf8File);
        System.out.println("目标文件(UTF-8): " + utf8File.getPath());

        // 验证：用 UTF-8 读回来，中文应正常显示
        String content = Files.readString(utf8File.toPath(), StandardCharsets.UTF_8);
        System.out.println("UTF-8 读回内容:\n" + content);
    }

    /** 写 GBK 编码文件。 */
    private static void writeGbk(File file) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), Charset.forName("GBK")))) {
            bw.write("第一行：中文测试");
            bw.newLine();
            bw.write("第二行：转码演示");
            bw.newLine();
        }
    }

    /** 用转换流把 GBK 文件转成 UTF-8。 */
    private static void transcode(File src, File dest) throws IOException {
        Charset gbk = Charset.forName("GBK");
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(src), gbk));
                BufferedWriter bw = new BufferedWriter(
                        new OutputStreamWriter(new FileOutputStream(dest), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                bw.write(line);
                bw.newLine();   // 跨平台换行，不用自己判断 \n 还是 \r\n
            }
        }
        System.out.println("转码完成");
    }
}
