package hu.ppke.javagpt_javafx;

import hu.ppke.javagpt_javafx.client.ServerConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import hu.ppke.javagpt_javafx.server.Server;

import java.io.IOException;

/**
 * A JavaFX alkalmazás belépési pontja.
 * FXML-alapú nézeteket tölt be és kezeli a képernyőváltásokat.
 */
public class JavaGPTApplication extends Application {

    private static final int SERVER_PORT  = 8081;
    private static final int WINDOW_WIDTH  = 700;
    private static final int WINDOW_HEIGHT = 520;

    private Stage primaryStage;
    private ServerConnection connection;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        Thread serverThread = new Thread(() -> {
            try {
                new Server(SERVER_PORT).start();
            } catch (IOException e) {
                System.out.println("Szerver hiba: " + e.getMessage());
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();

        try { Thread.sleep(500); } catch (InterruptedException ignored) {}

        connection = new ServerConnection("localhost", SERVER_PORT);
        try {
            connection.connect();
        } catch (IOException e) {
            System.out.println("Nem sikerült csatlakozni a szerverhez: " + e.getMessage());
        }

        stage.setTitle("JavaGPT");
        stage.setMinWidth(WINDOW_WIDTH);
        stage.setMinHeight(WINDOW_HEIGHT);
        showLogin();
        stage.show();
    }

    /** Bejelentkezési képernyő megjelenítése. */
    public void showLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("login.fxml"));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.init(this);
            primaryStage.setScene(new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT));
        } catch (IOException e) {
            throw new RuntimeException("Nem sikerült betölteni a login nézetet", e);
        }
    }

    /** Regisztrációs képernyő megjelenítése. */
    public void showRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("register.fxml"));
            Parent root = loader.load();
            RegisterController controller = loader.getController();
            controller.init(this);
            primaryStage.setScene(new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT));
        } catch (IOException e) {
            throw new RuntimeException("Nem sikerült betölteni a regisztrációs nézetet", e);
        }
    }

    /** Chat lista képernyő megjelenítése. */
    public void showChatList() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("chat-list.fxml"));
            Parent root = loader.load();
            ChatListController controller = loader.getController();
            controller.init(this);
            primaryStage.setScene(new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT));
        } catch (IOException e) {
            throw new RuntimeException("Nem sikerült betölteni a chat lista nézetet", e);
        }
    }

    /**
     * Egy chat nézet megjelenítése.
     *
     * @param chatId a megnyitandó chat UUID-ja
     */
    public void showChat(String chatId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("chat.fxml"));
            Parent root = loader.load();
            ChatController controller = loader.getController();
            controller.init(this, chatId);
            primaryStage.setScene(new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT));
        } catch (IOException e) {
            throw new RuntimeException("Nem sikerült betölteni a chat nézetet", e);
        }
    }

    public ServerConnection getConnection() {
        return connection;
    }
}
