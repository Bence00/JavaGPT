package hu.ppke.javagpt_javafx;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import protocol.Request;
import protocol.Response;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Egy chat session nézetét megjelenítő képernyő.
 * Megjeleníti az üzenet előzményeket és lehetővé teszi új üzenet küldését.
 */
public class ChatView extends VBox {

    private final HelloApplication app;
    private final String chatId;
    private final VBox messagesBox;
    private final TextField inputField;
    private final Button sendButton;
    private final Label statusLabel;

    public ChatView(HelloApplication app, String chatId) {
        this.app = app;
        this.chatId = chatId;

        setSpacing(0);

        // Fejléc
        HBox header = new HBox(10);
        header.setPadding(new Insets(12, 16, 12, 16));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #2b2b2b;");

        Button backButton = new Button("← Vissza");
        backButton.setOnAction(e -> app.showChatList());
        backButton.setStyle("-fx-text-fill: white; -fx-background-color: transparent;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutButton = new Button("Kijelentkezés");
        logoutButton.setOnAction(e -> app.showLogin());

        header.getChildren().addAll(backButton, spacer, logoutButton);

        // Üzenetek területe
        messagesBox = new VBox(10);
        messagesBox.setPadding(new Insets(16));

        ScrollPane scrollPane = new ScrollPane(messagesBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #ffffff;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        // Automatikus görgetés az aljára
        messagesBox.heightProperty().addListener((obs, old, newVal) ->
                scrollPane.setVvalue(1.0));

        // Input terület
        HBox inputBox = new HBox(10);
        inputBox.setPadding(new Insets(12));
        inputBox.setAlignment(Pos.CENTER);
        inputBox.setStyle("-fx-background-color: #f4f4f4;");

        inputField = new TextField();
        inputField.setPromptText("Írj üzenetet...");
        HBox.setHgrow(inputField, Priority.ALWAYS);

        sendButton = new Button("Küldés");
        sendButton.setDefaultButton(true);
        sendButton.setOnAction(e -> sendMessage());

        statusLabel = new Label();
        statusLabel.setTextFill(Color.GRAY);

        inputBox.getChildren().addAll(inputField, sendButton);

        VBox bottomArea = new VBox(4, statusLabel, inputBox);
        bottomArea.setPadding(new Insets(0, 12, 4, 12));

        getChildren().addAll(header, scrollPane, bottomArea);

        loadMessages();
    }

    /**
     * Betölti a chat üzeneteit a szerverről.
     */
    private void loadMessages() {
        new Thread(() -> {
            try {
                Response response = app.getConnection().send(Request.getChats());
                if (response.isOk()) {
                    List<Map<String, Object>> chats = (List<Map<String, Object>>) response.getData();
                    if (chats == null) return;
                    for (Map<String, Object> chat : chats) {
                        if (chatId.equals(chat.get("id"))) {
                            List<Map<String, Object>> messages =
                                    (List<Map<String, Object>>) chat.get("messages");
                            Platform.runLater(() -> renderMessages(messages));
                            break;
                        }
                    }
                }
            } catch (IOException e) {
                Platform.runLater(() -> statusLabel.setText("Nem sikerült betölteni az üzeneteket."));
            }
        }).start();
    }

    /**
     * Megjeleníti az üzeneteket.
     */
    private void renderMessages(List<Map<String, Object>> messages) {
        messagesBox.getChildren().clear();
        if (messages == null) return;
        for (Map<String, Object> msg : messages) {
            String role = (String) msg.get("role");
            String content = (String) msg.get("content");
            addMessageBubble(role, content);
        }
    }

    /**
     * Küld egy üzenetet a szervernek háttérszálon.
     */
    private void sendMessage() {
        String content = inputField.getText().trim();
        if (content.isEmpty()) return;

        inputField.clear();
        inputField.setDisable(true);
        sendButton.setDisable(true);
        statusLabel.setText("Válasz generálása...");

        addMessageBubble("USER", content);

        new Thread(() -> {
            try {
                Response response = app.getConnection().send(Request.sendMessage(chatId, content));
                Platform.runLater(() -> {
                    if (response.isOk()) {
                        addMessageBubble("ASSISTANT", response.getData().toString());
                        statusLabel.setText("");
                    } else {
                        statusLabel.setTextFill(Color.RED);
                        statusLabel.setText("Hiba: " + response.getMessage());
                        inputField.setText(content); // visszakerül a promptba
                    }
                    inputField.setDisable(false);
                    sendButton.setDisable(false);
                    inputField.requestFocus();
                });
            } catch (IOException e) {
                Platform.runLater(() -> {
                    statusLabel.setTextFill(Color.RED);
                    statusLabel.setText("Kapcsolódási hiba.");
                    inputField.setDisable(false);
                    sendButton.setDisable(false);
                });
            }
        }).start();
    }

    /**
     * Hozzáad egy üzenet buborékot a chat nézethez.
     *
     * @param role    "USER" vagy "ASSISTANT"
     * @param content az üzenet szövege
     */
    private void addMessageBubble(String role, String content) {
        boolean isUser = "USER".equals(role);

        Label bubble = new Label(content);
        bubble.setWrapText(true);
        bubble.setMaxWidth(480);
        bubble.setPadding(new Insets(10, 14, 10, 14));
        bubble.setStyle(isUser
                ? "-fx-background-color: #0084ff; -fx-text-fill: white; -fx-background-radius: 16;"
                : "-fx-background-color: #e9e9eb; -fx-text-fill: black; -fx-background-radius: 16;");

        HBox row = new HBox(bubble);
        row.setPadding(new Insets(2, 0, 2, 0));
        row.setAlignment(isUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        messagesBox.getChildren().add(row);
    }
}
