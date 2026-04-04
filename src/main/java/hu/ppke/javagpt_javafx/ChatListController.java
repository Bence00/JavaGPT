package hu.ppke.javagpt_javafx;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import protocol.Request;
import protocol.Response;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * A chat-lista képernyő controllere.
 */
public class ChatListController {

    @FXML private HBox header;
    @FXML private Label errorLabel;
    @FXML private TextField titleField;
    @FXML private VBox chatListBox;

    private HelloApplication app;
    private double dragOffsetX;
    private double dragOffsetY;

    public void init(HelloApplication app) {
        this.app = app;
        loadChats();
    }

    // --- Ablak húzás ---

    @FXML
    private void onHeaderPressed(MouseEvent e) {
        dragOffsetX = e.getSceneX();
        dragOffsetY = e.getSceneY();
    }

    @FXML
    private void onHeaderDragged(MouseEvent e) {
        Stage stage = (Stage) header.getScene().getWindow();
        stage.setX(e.getScreenX() - dragOffsetX);
        stage.setY(e.getScreenY() - dragOffsetY);
    }

    // --- Ablak vezérlők ---

    @FXML
    private void handleMinimize() {
        ((Stage) header.getScene().getWindow()).setIconified(true);
    }

    @FXML
    private void handleClose() {
        Platform.exit();
    }

    // --- Chat műveletek ---

    @FXML
    private void handleLogout() {
        app.showLogin();
    }

    @FXML
    private void handleCreateChat() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) return;

        new Thread(() -> {
            try {
                Response response = app.getConnection().send(Request.createChat(title));
                if (response.isOk()) {
                    Platform.runLater(() -> {
                        titleField.clear();
                        loadChats();
                    });
                } else {
                    showError(response.getMessage());
                }
            } catch (IOException e) {
                showError("Kapcsolódási hiba.");
            }
        }).start();
    }

    private void loadChats() {
        new Thread(() -> {
            try {
                Response response = app.getConnection().send(Request.getChats());
                if (response.isOk()) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> chats = (List<Map<String, Object>>) response.getData();
                    Platform.runLater(() -> renderChats(chats));
                } else {
                    showError(response.getMessage());
                }
            } catch (IOException e) {
                showError("Kapcsolódási hiba.");
            }
        }).start();
    }

    private void renderChats(List<Map<String, Object>> chats) {
        chatListBox.getChildren().clear();

        if (chats == null || chats.isEmpty()) {
            Label empty = new Label("Nincs még chat. Hozz létre egyet!");
            empty.getStyleClass().add("empty-label");
            chatListBox.getChildren().add(empty);
            return;
        }

        for (Map<String, Object> chat : chats) {
            String id = (String) chat.get("id");
            String name = (String) chat.get("title");
            chatListBox.getChildren().add(buildChatRow(id, name));
        }
    }

    private HBox buildChatRow(String id, String name) {
        HBox row = new HBox(10);
        row.getStyleClass().add("chat-row");
        row.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("chat-name");
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        Button openButton = new Button("Megnyitás");
        openButton.getStyleClass().add("btn-open");
        openButton.setOnAction(e -> app.showChat(id));

        Button deleteButton = new Button("Törlés");
        deleteButton.getStyleClass().add("btn-danger");
        deleteButton.setOnAction(e -> deleteChat(id));

        row.getChildren().addAll(nameLabel, openButton, deleteButton);
        return row;
    }

    private void deleteChat(String chatId) {
        new Thread(() -> {
            try {
                Response response = app.getConnection().send(Request.deleteChat(chatId));
                if (response.isOk()) {
                    Platform.runLater(this::loadChats);
                } else {
                    showError(response.getMessage());
                }
            } catch (IOException e) {
                showError("Kapcsolódási hiba.");
            }
        }).start();
    }

    private void showError(String message) {
        Platform.runLater(() -> errorLabel.setText(message));
    }
}
