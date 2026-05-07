package hu.ppke.javagpt_javafx.server;

import hu.ppke.javagpt_javafx.repository.UserRepository;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * A szerver főosztálya.
 * Elindít egy ServerSocket-et, és minden csatlakozó klienshez
 * egy új szálat indít (ClientHandler).
 */
public class Server {

    private final int port;

    /**
     * @param port a port amelyen a szerver figyel (pl. 8080)
     */
    public Server(int port) {
        this.port = port;
    }

    /**
     * Elindítja a szervert. Végtelen ciklusban fogadja a klienseket,
     * és mindegyikhez új szálat indít.
     *
     * @throws IOException ha a port nem nyitható meg
     */
    public void start() throws IOException {
        UserService userService = new UserService(new UserRepository("data/users"));
        OllamaService ollamaService = new OllamaService();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Szerver elindult a " + port + " porton.");

            while (true) {
                Socket clientSocket = serverSocket.accept(); // megvárja a következő klienst
                System.out.println("Új kliens csatlakozott: " + clientSocket.getInetAddress());

                ClientHandler handler = new ClientHandler(clientSocket, userService, ollamaService);
                Thread thread = new Thread(handler);
                thread.start();
            }
        }
    }
}
