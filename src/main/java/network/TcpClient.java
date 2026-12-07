package network;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * TCP 客户端：连上本机 10087 端口，发一行、收一行。
 * <p>
 * 先启动 TcpServer，再运行本类。写入后必须 flush()，
 * 否则数据还留在缓冲区里，服务端的 readLine() 会一直等。
 */
public class TcpClient {

    private static final int PORT = 10087;

    public static void main(String[] args) throws IOException {
        try (Socket socket = new Socket("127.0.0.1", PORT);
             BufferedWriter writer = new BufferedWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {

            writer.write("你好，我是客户端");
            writer.newLine();
            writer.flush();

            System.out.println("服务端回复: " + reader.readLine());
        }
    }
}
