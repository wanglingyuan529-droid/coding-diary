package network;

import java.io.IOException;
import java.net.InetAddress;

/**
 * InetAddress：IP 地址的封装，只做「查地址」，不涉及收发数据。
 * <p>
 * 注意 isReachable(timeout) 的单位是毫秒，默认走 ICMP echo，
 * 很多云主机或防火墙环境禁 ICMP，会一律返回 false —— 不代表网络不通。
 */
public class InetAddressDemo {

    public static void main(String[] args) throws IOException {
        InetAddress local = InetAddress.getLocalHost();
        System.out.println("本机名：" + local.getHostName());
        System.out.println("本机IP：" + local.getHostAddress());

        InetAddress localhost = InetAddress.getByName("localhost");
        System.out.println("localhost：" + localhost);

        InetAddress baidu = InetAddress.getByName("www.baidu.com");
        System.out.println("百度IP：" + baidu.getHostAddress());

        // 超时给足 5 秒，给 5 毫秒基本必然 false
        System.out.println("ping：" + baidu.isReachable(5000));
    }
}
