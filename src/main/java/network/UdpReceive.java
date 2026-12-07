package network;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

/**
 * UDP 接收端：绑定 10086 端口，收到一个包就打印并退出。
 * <p>
 * 先启动本类，再运行 UdpSend。UDP 是无连接的，对方发之前不需要握手，
 * 所以必须先有接收端在监听，否则包直接丢掉，什么也收不到。
 */
public class UdpReceive {

    private static final int PORT = 10086;

    public static void main(String[] args) throws IOException {
        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            byte[] buf = new byte[1024];
            DatagramPacket packet = new DatagramPacket(buf, buf.length);

            System.out.println("等待数据（端口 " + PORT + "）...");
            socket.receive(packet);   // 阻塞直到收到一个包

            String msg = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
            System.out.println("收到: " + msg);
            System.out.println("来自: " + packet.getAddress().getHostAddress() + ":" + packet.getPort());
        }
    }
}
