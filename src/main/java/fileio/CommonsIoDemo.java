package fileio;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.apache.commons.io.FileUtils;

import cn.hutool.core.io.FileUtil;

/**
 * 第三方 IO 工具类用法演示（commons-io + hutool）。
 * <p>
 * 对比点：同样的读写/复制/删除，用工具类一行就能做完，
 * 不用自己开流、关流、写循环。
 * <p>
 * ⚠️ 与 {@link RunCounter} 一起需要在 pom.xml 里引入 commons-io 与 hutool-all 依赖。
 */
public class CommonsIoDemo {

    /** 用户主目录，避免把 /home/iris 硬编码进代码。 */
    private static final String HOME = System.getProperty("user.home");

    /** 演示用目录：仍借用 ~/Study/Demo，跟前面的练习保持一致。 */
    private static final File SRC = new File(HOME, "Study/Demo/test1.txt");
    private static final File DEST = new File(HOME, "Study/Demo/test2.txt");

    public static void main(String[] args) throws IOException {
        // 1. commons-io：一行读完整个文件
        String content = FileUtils.readFileToString(SRC, StandardCharsets.UTF_8);
        System.out.println("commons-io 读出: " + content);

        // 2. hutool：写入 + 读取
        FileUtil.writeUtf8String("hello", SRC);
        String written = FileUtil.readUtf8String(SRC);
        System.out.println("hutool 写入后读出: " + written);

        // 3. hutool：复制文件（第三个参数 true 表示覆盖目标）
        FileUtil.copy(SRC, DEST, true);
        System.out.println("hutool 复制完成: " + DEST);

        // 4. hutool：删除文件
        //    注意：FileUtil.del 传目录时会递归删除整个目录，
        //    所以这里只删备份出来的 test2.txt，不碰真实目录。
        FileUtil.del(DEST);
        System.out.println("hutool 删除完成: " + DEST);
    }
}
