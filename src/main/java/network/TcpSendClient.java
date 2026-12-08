package network;

import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class TcpSendClient {
    public static void main(String[] args) throws Exception {
        try (Socket socket = new Socket("localhost", 8899);
                OutputStream os = socket.getOutputStream()) {
                    os.write("你好".getBytes(StandardCharsets.UTF_8));
                    os.flush();
                    socket.shutdownOutput();
        }
    }
}
