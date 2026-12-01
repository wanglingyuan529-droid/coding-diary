package fileio;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomCaller {
    public static void main(String[] args) throws IOException {
        List<String> names = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader("/tmp/iotest/names.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line != null && !line.trim().isEmpty()) {
                    names.add(line.trim());
                }
            }
        }

        if (names.isEmpty()) {
            System.out.println("名单为空");
            return;
        }

        // 随机点名
        Random random = new Random();
        int index = random.nextInt(names.size());
        String picked = names.remove(index); // 点名后移除（不重复）

        System.out.println("点到: " + picked);
        System.out.println("剩余: " + names.size() + " 人");
    }
}