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
 * Egy chat session nézetének controllere.
 */
public class ChatController {

    @FXML private HBox header;
    @FXML private ScrollPane scrollPane;
    @FXML private VBox messagesBox;
    @FXML private TextField inputField;
    @FXML private Button sendButton;
    @FXML private Label statusLabel;

    private HelloApplication app;
    private String chatId;
    private double dragOffsetX;
    private double dragOffsetY;

    public void init(HelloApplication app, String chatId) {
        this.app = app;
        this.chatId = chatId;

        messagesBox.heightProperty().addListener((obs, oldVal, newVal) ->
                scrollPane.setVvalue(1.0));

        loadMessages();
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

    // --- Navigáció ---

    @FXML
    private void handleBack() {
        app.showChatList();
    }

    @FXML
    private void handleLogout() {
        app.showLogin();
    }

    // --- Üzenetküldés ---

    @FXML
    private void handleSend() {
        String content = inputField.getText().trim();
        if (content.isEmpty()) return;

        inputField.clear();
        inputField.setDisable(true);
        sendButton.setDisable(true);
        statusLabel.setText("Válasz generálása...");
        statusLabel.getStyleClass().removeAll("status-label-error");
        statusLabel.getStyleClass().add("status-label");

        addMessageBubble("USER", content);

        new Thread(() -> {
            try {
                Response response = app.getConnection().send(Request.sendMessage(chatId, content));
                Platform.runLater(() -> {
                    if (response.isOk()) {
                        addMessageBubble("ASSISTANT", response.getData().toString());
                        statusLabel.setText("");
                    } else {
                        statusLabel.getStyleClass().removeAll("status-label");
                        statusLabel.getStyleClass().add("status-label-error");
                        statusLabel.setText("Hiba: " + response.getMessage());
                        inputField.setText(content);
                    }
                    inputField.setDisable(false);
                    sendButton.setDisable(false);
                    inputField.requestFocus();
                });
            } catch (IOException e) {
                Platform.runLater(() -> {
                    statusLabel.getStyleClass().removeAll("status-label");
                    statusLabel.getStyleClass().add("status-label-error");
                    statusLabel.setText("Kapcsolódási hiba.");
                    inputField.setDisable(false);
                    sendButton.setDisable(false);
                });
            }
        }).start();
    }

    private void loadMessages() {
        new Thread(() -> {
            try {
                Response response = app.getConnection().send(Request.getChats());
                if (response.isOk()) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> chats = (List<Map<String, Object>>) response.getData();
                    if (chats == null) return;
                    for (Map<String, Object> chat : chats) {
                        if (chatId.equals(chat.get("id"))) {
                            @SuppressWarnings("unchecked")
                            List<Map<String, Object>> messages =
                                    (List<Map<String, Object>>) chat.get("messages");
                            Platform.runLater(() -> renderMessages(messages));
                            break;
                        }
                    }
                }
            } catch (IOException e) {
                Platform.runLater(() -> {
                    statusLabel.getStyleClass().add("status-label-error");
                    statusLabel.setText("Nem sikerült betölteni az üzeneteket.");
                });
            }
        }).start();
    }

    private void renderMessages(List<Map<String, Object>> messages) {
        messagesBox.getChildren().clear();
        if (messages == null) return;
        for (Map<String, Object> msg : messages) {
            addMessageBubble((String) msg.get("role"), (String) msg.get("content"));
        }
    }

    private void addMessageBubble(String role, String content) {
        boolean isUser = "USER".equals(role);

        Label bubble = new Label(content);
        bubble.setWrapText(true);
        bubble.getStyleClass().add(isUser ? "bubble-user" : "bubble-assistant");

        HBox row = new HBox(bubble);
        row.setAlignment(isUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        messagesBox.getChildren().add(row);
    }
}
