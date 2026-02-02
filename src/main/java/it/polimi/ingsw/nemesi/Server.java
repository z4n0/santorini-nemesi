package it.polimi.ingsw.nemesi;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 *  Server wait for clients and instance a ServerThread for each of them
 */
public class Server {
    /**
     * This is the fetcher of the server, that combine all the client to his own game
     */
    private Fetcher fetcher;

    /**
     * This is the port for the connection to the socket
     */
    public static int PORT = 30020;

    /**
     * This is the server method that very connection received (client) create a new ServerThread
     */
    public Server(){

        ServerSocket serverSocket = null;
        fetcher = new Fetcher();

        try {
            serverSocket = new ServerSocket(PORT);

            while (true) {
                Socket socket = serverSocket.accept();
                new Thread(new ServerThread(socket,fetcher)).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
            try {
                serverSocket.close();
            } catch (IOException e1) {
                e1.printStackTrace();
            }
        }

    }
}
