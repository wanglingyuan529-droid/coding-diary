package network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * UDP 收发同进程演示：后台线程负责收，主线程从控制台读一行发一行。
 * <p>
 * 输入任意内容回车发送，Ctrl+D（Windows 是 Ctrl+Z）结束。
 * 接收线程设为 daemon，主线程退出后它自动结束，不会把进程拖住。
 */
public class UdpThreadDemo {

    private static final int PORT = 10086;

    public static void main(String[] args) throws Exception {
        Thread receiver = new Thread(UdpThreadDemo::receiveLoop, "receiver");
        receiver.setDaemon(true);
        receiver.start();

        try (DatagramSocket socket = new DatagramSocket();
             BufferedReader br = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            String line;
            while ((line = br.readLine()) != null) {
                byte[] data = line.getBytes(StandardCharsets.UTF_8);
                DatagramPacket packet = new DatagramPacket(
                        data, data.length, InetAddress.getByName("127.0.0.1"), PORT);
                socket.send(packet);
            }
        }

        // 留一点时间让接收线程把最后一条包打印出来，否则进程立刻退出一行都看不到
        Thread.sleep(300);
    }

    /** 后台常驻接收：死循环收包，收到就打印。 */
    private static void receiveLoop() {
        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            byte[] buf = new byte[1024];
            while (true) {
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                socket.receive(packet);
                String msg = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                System.out.println("【收到】" + msg);
            }
        } catch (IOException e) {
            System.out.println("接收端退出: " + e.getMessage());
        }
    }
}
