import dao.GenericDAO;
import entites.Connection;
import exception.HoneyPotException;
import exception.PortException;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
public class Honeypot {
    private final GenericDAO<Connection, Integer> genericDAO;

    public Honeypot(GenericDAO<Connection, Integer> genericDAO) {
        this.genericDAO = genericDAO;
    }

    /**
     * Starts the honeypot and listens for connections on the given port until the program is stopped
     * Also saves the {@link Connection} in the database using {@link Honeypot#handleConnection(Socket)}
     * @param port TCP port the application listings to
     * @param backlog maximum number of incoming connections that can wait inline before their are accepted
     * @param address the local address the honeypot the binds to
     * @throws PortException if port could not be opened
     * @throws HoneyPotException if the clients session was interrupted
     */
    public void start(int port, int backlog, InetAddress address){
        int timeoutTime = 30_000;

        try {
            ServerSocket serverSocket = new ServerSocket(port, backlog, address);
            while (true){
                try(Socket socket = serverSocket.accept()) {
                    socket.setSoTimeout(timeoutTime);

                    Connection connection = handleConnection(socket);

                    genericDAO.create(connection);


                } catch (IOException e){
                    throw new HoneyPotException("Session interrupted with: ", e);
                }
            }
        } catch (IOException e) {
            throw new PortException("serverSocket hit an exception with cause: ", e);
        }
    }

    /**
     * Handles a single client connection, asks for a username and password and returns a {@link Connection} entity
     * @param socket the socket connected to the client
     * @return the socket as an {@link Connection} entity
     */
    private Connection handleConnection(Socket socket){
        String loginPrompt = "login: ";
        String passwordPrompt = "Password: ";
        String loginFailed = "Login incorrect";

        try {
            LocalDateTime attemptedAt = LocalDateTime.now();
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.print(loginPrompt);
            out.flush();
            String login = input.readLine();

            out.print(passwordPrompt);
            out.flush();
            String password = input.readLine();

            out.println(loginFailed);

            return Connection.builder()
                    .ip(socket.getInetAddress().getHostAddress())
                    .loginName(login)
                    .password(password)
                    .timeStamp(attemptedAt)
                    .build();
        } catch (IOException e){
            throw new HoneyPotException("Handle connection got interrupted with:", e);
        }
    }
}
