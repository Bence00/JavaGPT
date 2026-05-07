package hu.ppke.javagpt_javafx;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import hu.ppke.javagpt_javafx.protocol.Request;
import hu.ppke.javagpt_javafx.protocol.Response;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * A chat-lista képernyő controllere.
 * Listázza a felhasználó chatjeit, lehetővé teszi új chat létrehozását és törlését.
 */
public class ChatListController {

    @FXML private Label errorLabel;
    @FXML private TextField titleField;
    @FXML private VBox chatListBox;

    private JavaGPTApplication app;

    public void init(JavaGPTApplication app) {
        this.app = app;
        loadChats();
    }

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
            String id   = (String) chat.get("id");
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
