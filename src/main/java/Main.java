import config.HibernateConfig;
import dao.ConnectionDAO;
import jakarta.persistence.EntityManagerFactory;

import java.net.InetAddress;

public class Main {
    public static void main(String[] args) {
        //Settings
        int port = 2323;
        int backlog = 50;
        //this var makes so only the pc the program runs on can use the honeypot
        InetAddress address = InetAddress.getLoopbackAddress();

        //Database
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        ConnectionDAO connectionDAO = new ConnectionDAO(emf);

        //Statistics(make test data first)
        System.out.println("Most used IPs: " + connectionDAO.readConnection("ip"));
        System.out.println("Most used usernames: " + connectionDAO.readConnection("loginName"));
        System.out.println("Most used passwords: " + connectionDAO.readConnection("password"));
        System.out.println("Most used combinations: " + connectionDAO.readLoginCombinations());

        //Start honeypot, runs until you stop the program
        System.out.println("Honeypot starting on port " + port);
        System.out.println("Test it with: nc 127.0.0.1 " + port);
        Honeypot honeypot = new Honeypot(connectionDAO);
        honeypot.start(port, backlog, address);
    }
}