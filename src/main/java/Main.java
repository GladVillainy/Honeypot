import java.net.InetAddress;
public class Main {
    public static void main(String[] args) {
        int port = 2323;
        int backlog = 50;
        InetAddress address = InetAddress.getLoopbackAddress();

        Honeypot honeypot = new Honeypot();
        honeypot.start(port, backlog, address);

    }
}
