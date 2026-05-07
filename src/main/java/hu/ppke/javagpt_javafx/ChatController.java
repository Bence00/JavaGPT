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
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ChatController {

    @FXML private ScrollPane scrollPane;
    @FXML private VBox messagesBox;
    @FXML private TextField inputField;
    @FXML private Button sendButton;
    @FXML private Button cancelButton;
    @FXML private Label statusLabel;

    private JavaGPTApplication app;
    private String chatId;

    private volatile boolean cancelled = false;
    private HBox lastUserMessageRow;
    private String pendingContent;

    private ScheduledExecutorService poller;
    private volatile int lastMessageCount = 0;

    public void init(JavaGPTApplication app, String chatId) {
        this.app = app;
        this.chatId = chatId;

        messagesBox.heightProperty().addListener((obs, oldVal, newVal) ->
                scrollPane.setVvalue(1.0));

        loadMessages();
        startPolling();
    }

    @FXML
    private void handleBack() {
        stopPolling();
        app.showChatList();
    }

    @FXML
    private void handleLogout() {
        stopPolling();
        app.showLogin();
    }

    private void startPolling() {
        poller = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        });
        poller.scheduleWithFixedDelay(this::pollMessages, 2, 2, TimeUnit.SECONDS);
    }

    public void stopPolling() {
        if (poller != null) poller.shutdownNow();
    }

    private void pollMessages() {
        if (!sendButton.isVisible()) return; // küldés közben ne poll-olj
        try {
            Response response = app.getConnection().send(Request.getChats());
            if (!response.isOk()) return;
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> chats = (List<Map<String, Object>>) response.getData();
            if (chats == null) return;
            for (Map<String, Object> chat : chats) {
                if (chatId.equals(chat.get("id"))) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> messages = (List<Map<String, Object>>) chat.get("messages");
                    int newCount = messages == null ? 0 : messages.size();
                    if (newCount > lastMessageCount) {
                        lastMessageCount = newCount;
                        Platform.runLater(() -> renderMessages(messages));
                    }
                    break;
                }
            }
        } catch (IOException ignored) {}
    }

    @FXML
    private void handleSend() {
        String content = inputField.getText().trim();
        if (content.isEmpty()) return;

        cancelled = false;
        pendingContent = content;

        inputField.clear();
        inputField.setDisable(true);
        sendButton.setVisible(false);
        cancelButton.setVisible(true);
        statusLabel.setText("Válasz generálása...");
        statusLabel.getStyleClass().removeAll("status-label-error");
        statusLabel.getStyleClass().add("status-label");

        lastUserMessageRow = addMessageBubble("USER", content);

        new Thread(() -> {
            try {
                Response response = app.getConnection().send(Request.sendMessage(chatId, content));
                Platform.runLater(() -> {
                    if (cancelled) return;
                    if (response.isOk()) {
                        addMessageBubble("ASSISTANT", response.getData().toString());
                        statusLabel.setText("");
                    } else {
                        addErrorBubble();
                        inputField.setText(content);
                        statusLabel.setText("");
                    }
                    resetInput();
                });
            } catch (IOException e) {
                Platform.runLater(() -> {
                    if (cancelled) return;
                    addErrorBubble();
                    inputField.setText(content);
                    statusLabel.setText("");
                    resetInput();
                });
            }
        }).start();
    }

    @FXML
    private void handleCancel() {
        cancelled = true;
        if (lastUserMessageRow != null) {
            messagesBox.getChildren().remove(lastUserMessageRow);
            lastUserMessageRow = null;
        }
        inputField.setText(pendingContent);
        statusLabel.setText("");
        statusLabel.getStyleClass().removeAll("status-label-error");
        statusLabel.getStyleClass().add("status-label");
        resetInput();
    }

    private void resetInput() {
        inputField.setDisable(false);
        sendButton.setVisible(true);
        cancelButton.setVisible(false);
        inputField.requestFocus();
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
        lastMessageCount = messages.size();
    }

    private void addErrorBubble() {
        addMessageBubble("ERROR", "Hiba.");
    }

    private HBox addMessageBubble(String role, String content) {
        boolean isUser = "USER".equals(role);
        boolean isError = "ERROR".equals(role);

        Label bubble = new Label(isError ? "Hiba." : content);
        bubble.setWrapText(true);
        bubble.getStyleClass().add(isUser ? "bubble-user" : isError ? "bubble-error" : "bubble-assistant");

        HBox row = new HBox(bubble);
        row.setAlignment(isUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        messagesBox.getChildren().add(row);
        return row;
    }
}
