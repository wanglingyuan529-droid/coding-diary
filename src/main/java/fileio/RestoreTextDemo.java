package fileio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;

/**
 * 练习：恢复被打乱顺序的文本（IO 流笔记第二篇 §5）。
 * <p>
 * 场景：老师把《出师表》每句拆开、打乱顺序存成多个文件，文件名带序号，
 * 要求按序号还原成原文。
 * <p>
 * 关键点：文件名排序必须按数字排，不能按字符串排
 * —— 字符串排序会把 10.txt 排在 2.txt 前面。
 */
public class RestoreTextDemo {

    /** 练习目录。 */
    private static final String DIR = "/tmp/iotest/chushi";

    /** 《出师表》片段，按正确顺序。 */
    private static final String[] SENTENCES = {
        "先帝创业未半而中道崩殂，",
        "今天下三分，益州疲弊，",
        "此诚危急存亡之秋也。",
        "然侍卫之臣不懈于内，",
        "忠志之士忘身于外者，"
    };

    public static void main(String[] args) throws IOException {
        prepare();

        File dir = new File(DIR);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".txt"));
        if (files == null || files.length == 0) {
            System.out.println("没有找到待恢复的文件");
            return;
        }

        // 按文件名里的数字排序（不是按字符串排序）
        Arrays.sort(files, (a, b) -> number(a.getName()) - number(b.getName()));

        StringBuilder sb = new StringBuilder();
        for (File f : files) {
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
            }
        }

        File restored = new File(dir, "restored.txt");
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(restored))) {
            bw.write(sb.toString());
        }

        System.out.println("恢复完成，共 " + files.length + " 句：");
        System.out.println(sb);
        System.out.println("\n已写入: " + restored.getPath());
    }

    /** 从文件名 "3.txt" 里取出数字 3。 */
    private static int number(String fileName) {
        return Integer.parseInt(fileName.replace(".txt", ""));
    }

    /** 准备数据：1.txt 存第 1 句、2.txt 存第 2 句……但创建顺序故意打乱。
     *  这样目录里的文件顺序是乱的，只有按文件名里的编号排序才能还原原文。 */
    private static void prepare() throws IOException {
        File dir = new File(DIR);
        dir.mkdirs();

        // 乱序创建：先建 4.txt、2.txt……，模拟"打乱顺序存成多个文件"
        int[] order = {4, 2, 0, 3, 1};
        for (int idx : order) {
            File target = new File(dir, (idx + 1) + ".txt");
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(target))) {
                bw.write(SENTENCES[idx]);
                bw.newLine();
            }
        }
    }
}
