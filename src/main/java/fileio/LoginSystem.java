package fileio;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class LoginSystem {
    private static final String USER_FILE = "/tmp/iotest/users.properties";

    public static void main(String[] args) throws IOException {
        // 注册
        register("张三", "123456");
        // 登录
        login("张三", "123456");
    }

    /** 注册：用户名已存在则失败 */
    static void register(String username, String password) throws IOException {
        Properties props = new Properties();
        File file = new File(USER_FILE);
        if (file.exists()) {
            try (FileInputStream in = new FileInputStream(file)) {
                props.load(in);
            }
        }

        if (props.containsKey(username)) {
            System.out.println("注册失败：用户名已存在");
            return;
        }

        props.setProperty(username, password);
        try (FileOutputStream out = new FileOutputStream(file)) {
            props.store(out, "用户信息");
        }
        System.out.println("注册成功: " + username);
    }

    /** 登录：用户名密码都对才算成功 */
    static void login(String username, String password) throws IOException {
        Properties props = new Properties();
        File file = new File(USER_FILE);
        if (!file.exists()) {
            System.out.println("登录失败：没有用户数据");
            return;
        }

        try (FileInputStream in = new FileInputStream(file)) {
            props.load(in);
        }

        String saved = props.getProperty(username);
        if (saved == null) {
            System.out.println("登录失败：用户不存在");
        } else if (!saved.equals(password)) {
            System.out.println("登录失败：密码错误");
        } else {
            System.out.println("登录成功: " + username);
        }
    }
}