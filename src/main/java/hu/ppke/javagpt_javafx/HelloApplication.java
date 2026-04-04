package hu.ppke.javagpt_javafx;

import client.ServerConnection;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import server.Server;

import java.io.IOException;

/**
 * A JavaFX alkalmazás belépési pontja.
 * Kezeli a képernyőváltásokat és tartja a szerver kapcsolatot.
 */
public class HelloApplication extends Application {

    private static final int SERVER_PORT = 8081;

    private Stage primaryStage;
    private ServerConnection connection;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Szerver indítása háttérszálon
        Thread serverThread = new Thread(() -> {
            try {
                new Server(SERVER_PORT).start();
            } catch (IOException e) {
                System.out.println("Szerver hiba: " + e.getMessage());
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();

        // Várunk hogy a szerver elinduljon
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}

        // Kapcsolódás a szerverhez
        connection = new ServerConnection("localhost", SERVER_PORT);
        try {
            connection.connect();
        } catch (IOException e) {
            System.out.println("Nem sikerült csatlakozni a szerverhez: " + e.getMessage());
        }

        stage.setTitle("JavaGPT");
        stage.setMinWidth(700);
        stage.setMinHeight(500);
        showLogin();
        stage.show();
    }

    /** Bejelentkezési képernyő megjelenítése. */
    public void showLogin() {
        LoginView view = new LoginView(this);
        primaryStage.setScene(new Scene(view, 700, 500));
    }

    /** Chat lista képernyő megjelenítése. */
    public void showChatList() {
        ChatListView view = new ChatListView(this);
        primaryStage.setScene(new Scene(view, 700, 500));
    }

    /**
     * Egy chat nézet megjelenítése.
     *
     * @param chatId a megnyitandó chat UUID-ja
     */
    public void showChat(String chatId) {
        ChatView view = new ChatView(this, chatId);
        primaryStage.setScene(new Scene(view, 700, 500));
    }

    public ServerConnection getConnection() {
        return connection;
    }
}
