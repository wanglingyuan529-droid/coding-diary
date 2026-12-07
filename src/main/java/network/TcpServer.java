package network;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * TCP 服务端：accept 阻塞等一个客户端连上来，读一行、回一行，然后退出。
 * <p>
 * TCP 是「三次握手 + 可靠传输 + 面向连接」，所以必须先启动服务端，
 * 再用 TcpClient 连它；直接单独跑本类会一直卡在 accept()。
 */
public class TcpServer {

    private static final int PORT = 10087;

    public static void main(String[] args) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("服务端启动，端口 " + PORT + "，等待连接...");

            try (Socket socket = serverSocket.accept()) {
                System.out.println("客户端连入: " + socket.getInetAddress().getHostAddress());

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                String msg = reader.readLine();
                System.out.println("收到: " + msg);

                BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
                writer.write("收到你的消息了：" + msg);
                writer.newLine();
                writer.flush();
            }
        }
    }
}
