import exceptions.ApiException;
import exceptions.PortException;
import java.net.InetAddress;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Honeypot {
    public void start(int port, int backlog, InetAddress address){
        try {
            ServerSocket serverSocket = new ServerSocket(port, backlog, address);
            while (true){
                Socket socket = serverSocket.accept();
                socket.getInetAddress();
                System.out.println(socket);
                socket.close();
            }
        } catch (IOException e) {
            throw new PortException("serverSocket hit an exception with cause: ", e);
        }
    }
}
