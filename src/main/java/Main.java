import config.HibernateConfig;
import dao.ConnectionDAO;
import exception.DatabaseException;
import exception.PortException;
import jakarta.persistence.EntityManagerFactory;

import java.net.InetAddress;

public class Main {
    public static void main(String[] args) {
        //Settings
        int port = 2323;
        int backlog = 50;
        //this var makes so only the pc the program runs on can use the honeypot
        InetAddress address = InetAddress.getLoopbackAddress();

        try {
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
        } catch (PortException e) {
            System.out.println("Could not open port " + port + ". Is it already in use?");
        } catch (DatabaseException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Could not start. Check your database and config.properties: " + e.getMessage());
        }
    }
}