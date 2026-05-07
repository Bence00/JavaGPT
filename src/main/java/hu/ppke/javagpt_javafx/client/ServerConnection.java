package hu.ppke.javagpt_javafx.client;

import com.google.gson.Gson;
import hu.ppke.javagpt_javafx.util.GsonFactory;
import hu.ppke.javagpt_javafx.protocol.Request;
import hu.ppke.javagpt_javafx.protocol.Response;

import java.io.*;
import java.net.Socket;

/**
 * A szerver felé irányuló hálózati kapcsolatot kezeli.
 * Felelős a JSON kérések elküldéséért és a válaszok fogadásáért.
 */
public class ServerConnection {

    private final String host;
    private final int port;
    private final Gson gson;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    /**
     * @param host a szerver címe (pl. "localhost")
     * @param port a szerver portja (pl. 8081)
     */
    public ServerConnection(String host, int port) {
        this.host = host;
        this.port = port;
        this.gson = GsonFactory.create();
    }

    /**
     * Felépíti a kapcsolatot a szerverrel.
     *
     * @throws IOException ha a kapcsolat nem hozható létre
     */
    public void connect() throws IOException {
        socket = new Socket(host, port);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        System.out.println("Kapcsolódva a szerverhez: " + host + ":" + port);
    }

    /**
     * Elküld egy kérést a szervernek és visszaadja a választ.
     * Ez blokkoló hívás — a hívó szál várakozik amíg megérkezik a válasz.
     *
     * @param request az elküldendő kérés
     * @return a szerver válasza
     * @throws IOException ha a küldés vagy fogadás sikertelen
     */
    public synchronized Response send(Request request) throws IOException {
        out.println(gson.toJson(request));
        String responseLine = in.readLine();
        return gson.fromJson(responseLine, Response.class);
    }

    /**
     * Lezárja a kapcsolatot a szerverrel.
     */
    public void disconnect() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }

    public boolean isConnected() {
        return socket != null && !socket.isClosed();
    }
}
