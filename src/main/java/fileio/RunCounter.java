package fileio;

import cn.hutool.core.io.FileUtil;
import cn.hutool.setting.dialect.Props;
import java.io.File;
import java.io.IOException;

public class RunCounter {
    private static final int MAX_TIMES = 1;
    private static final String CONFIG_PATH = "/tmp/iotest/count.properties";

    /** 配置里计数的 key：读和写必须用同一个，否则每次读到的都是 0。 */
    private static final String COUNT_KEY = "count";

    public static void main(String[] args) throws IOException {
        // 1. 确保文件和父目录存在（如果不存在会自动创建，不会报 FileNotFoundException）
        File config = FileUtil.touch(CONFIG_PATH);

        // 2. 加载配置文件（自带类型转换，读不到默认返回 0）
        Props props = new Props(config);
        int count = props.getInt(COUNT_KEY, 0);

        // 3. 判断次数
        if (count == MAX_TIMES) {
            System.out.println("试用次数已用完（" + MAX_TIMES + " 次），请购买");
            return;
        }

        // 4. 次数 +1 并直接持久化保存（无需手动开流关流）
        count++;
        props.setProperty(COUNT_KEY, count);
        props.store(config.getAbsolutePath());

        System.out.println("第 " + count + " 次运行，还剩 " + (MAX_TIMES - count) + " 次");
    }
}
