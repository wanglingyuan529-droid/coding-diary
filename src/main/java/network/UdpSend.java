package network;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * UDP 发送端：把一句话打包发给本机 10086 端口，发完就关，不关心对方收没收到。
 * <p>
 * 与 TCP 的区别：不建连接、不确认、不重传，快但可能丢包。
 */
public class UdpSend {

    private static final int PORT = 10086;

    public static void main(String[] args) throws IOException {
        try (DatagramSocket socket = new DatagramSocket()) {   // 不指定端口，由系统随机分配
            String msg = "您好,UDP!";
            byte[] data = msg.getBytes(StandardCharsets.UTF_8);

            DatagramPacket packet = new DatagramPacket(
                    data, data.length, InetAddress.getByName("127.0.0.1"), PORT);
            socket.send(packet);

            System.out.println("已发送: " + msg);
        }
    }
}
