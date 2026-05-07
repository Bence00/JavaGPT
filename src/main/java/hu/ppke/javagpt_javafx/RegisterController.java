package hu.ppke.javagpt_javafx;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import hu.ppke.javagpt_javafx.protocol.Request;
import hu.ppke.javagpt_javafx.protocol.Response;

import java.io.IOException;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button registerButton;
    @FXML private Button cancelButton;

    private JavaGPTApplication app;

    public void init(JavaGPTApplication app) {
        this.app = app;
    }

    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Felhasználónév és jelszó kötelező.");
            return;
        }

        setButtonsDisabled(true);
        errorLabel.setText("");

        new Thread(() -> {
            try {
                Response reg = app.getConnection().send(Request.register(username, password));
                if (!reg.isOk()) {
                    showError(reg.getMessage());
                    return;
                }
                Response login = app.getConnection().send(Request.login(username, password));
                if (login.isOk()) {
                    Platform.runLater(() -> app.showChatList());
                } else {
                    showError(login.getMessage());
                }
            } catch (IOException e) {
                showError("Kapcsolódási hiba.");
            } finally {
                Platform.runLater(() -> setButtonsDisabled(false));
            }
        }).start();
    }

    @FXML
    private void handleCancel() {
        app.showLogin();
    }

    private void showError(String message) {
        Platform.runLater(() -> errorLabel.setText(message));
    }

    private void setButtonsDisabled(boolean disabled) {
        Platform.runLater(() -> {
            registerButton.setDisable(disabled);
            cancelButton.setDisable(disabled);
        });
    }
}
