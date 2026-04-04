package hu.ppke.javagpt_javafx;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import protocol.Request;
import protocol.Response;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * A bejelentkezett felhasználó chatjeinek listázó képernyője.
 * Lehetővé teszi új chat létrehozását, törlését és megnyitását.
 */
public class ChatListView extends VBox {

    private final HelloApplication app;
    private final VBox chatListBox;
    private final Label errorLabel;

    public ChatListView(HelloApplication app) {
        this.app = app;

        setSpacing(0);

        // Fejléc
        HBox header = new HBox();
        header.setPadding(new Insets(16));
        header.setSpacing(10);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #2b2b2b;");

        Label title = new Label("JavaGPT");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutButton = new Button("Kijelentkezés");
        logoutButton.setOnAction(e -> app.showLogin());

        header.getChildren().addAll(title, spacer, logoutButton);

        // Tartalom
        VBox content = new VBox(12);
        content.setPadding(new Insets(20));
        VBox.setVgrow(content, Priority.ALWAYS);

        errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);

        HBox newChatBox = new HBox(10);
        newChatBox.setAlignment(Pos.CENTER_LEFT);
        TextField titleField = new TextField();
        titleField.setPromptText("Új chat neve...");
        HBox.setHgrow(titleField, Priority.ALWAYS);

        Button createButton = new Button("+ Új chat");
        createButton.setOnAction(e -> {
            String chatTitle = titleField.getText().trim();
            if (!chatTitle.isEmpty()) {
                createChat(chatTitle, titleField);
            }
        });

        newChatBox.getChildren().addAll(titleField, createButton);

        chatListBox = new VBox(8);

        ScrollPane scrollPane = new ScrollPane(chatListBox);
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        content.getChildren().addAll(errorLabel, newChatBox, scrollPane);
        getChildren().addAll(header, content);

        loadChats();
    }

    /**
     * Betölti a chat listát a szerverről háttérszálon.
     */
    private void loadChats() {
        new Thread(() -> {
            try {
                Response response = app.getConnection().send(Request.getChats());
                if (response.isOk()) {
                    List<Map<String, Object>> chats = (List<Map<String, Object>>) response.getData();
                    Platform.runLater(() -> renderChats(chats));
                } else {
                    Platform.runLater(() -> errorLabel.setText(response.getMessage()));
                }
            } catch (IOException e) {
                Platform.runLater(() -> errorLabel.setText("Kapcsolódási hiba."));
            }
        }).start();
    }

    /**
     * Megjeleníti a chat listát.
     */
    private void renderChats(List<Map<String, Object>> chats) {
        chatListBox.getChildren().clear();
        if (chats == null || chats.isEmpty()) {
            chatListBox.getChildren().add(new Label("Nincs még chat. Hozz létre egyet!"));
            return;
        }
        for (Map<String, Object> chat : chats) {
            String id = (String) chat.get("id");
            String title = (String) chat.get("title");

            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(10));
            row.setStyle("-fx-background-color: #f4f4f4; -fx-background-radius: 6;");

            Label nameLabel = new Label(title);
            nameLabel.setStyle("-fx-font-size: 14px;");
            HBox.setHgrow(nameLabel, Priority.ALWAYS);

            Button openButton = new Button("Megnyitás");
            openButton.setOnAction(e -> app.showChat(id));

            Button deleteButton = new Button("Törlés");
            deleteButton.setStyle("-fx-text-fill: red;");
            deleteButton.setOnAction(e -> deleteChat(id));

            row.getChildren().addAll(nameLabel, openButton, deleteButton);
            chatListBox.getChildren().add(row);
        }
    }

    private void createChat(String title, TextField titleField) {
        new Thread(() -> {
            try {
                Response response = app.getConnection().send(Request.createChat(title));
                if (response.isOk()) {
                    Platform.runLater(() -> {
                        titleField.clear();
                        loadChats();
                    });
                } else {
                    Platform.runLater(() -> errorLabel.setText(response.getMessage()));
                }
            } catch (IOException e) {
                Platform.runLater(() -> errorLabel.setText("Kapcsolódási hiba."));
            }
        }).start();
    }

    private void deleteChat(String chatId) {
        new Thread(() -> {
            try {
                Response response = app.getConnection().send(Request.deleteChat(chatId));
                if (response.isOk()) {
                    Platform.runLater(this::loadChats);
                } else {
                    Platform.runLater(() -> errorLabel.setText(response.getMessage()));
                }
            } catch (IOException e) {
                Platform.runLater(() -> errorLabel.setText("Kapcsolódási hiba."));
            }
        }).start();
    }
}
