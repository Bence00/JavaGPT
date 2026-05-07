package hu.ppke.javagpt_javafx;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import hu.ppke.javagpt_javafx.protocol.Request;
import hu.ppke.javagpt_javafx.protocol.Response;

import java.io.IOException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private Button goRegisterButton;

    private JavaGPTApplication app;

    public void init(JavaGPTApplication app) {
        this.app = app;
    }

    @FXML
    private void handleLogin() {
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
                Response response = app.getConnection().send(Request.login(username, password));
                if (response.isOk()) {
                    Platform.runLater(() -> app.showChatList());
                } else {
                    showError(response.getMessage());
                }
            } catch (IOException e) {
                showError("Kapcsolódási hiba.");
            } finally {
                Platform.runLater(() -> setButtonsDisabled(false));
            }
        }).start();
    }

    @FXML
    private void goToRegister() {
        app.showRegister();
    }

    private void showError(String message) {
        Platform.runLater(() -> errorLabel.setText(message));
    }

    private void setButtonsDisabled(boolean disabled) {
        Platform.runLater(() -> {
            loginButton.setDisable(disabled);
            goRegisterButton.setDisable(disabled);
        });
    }
}
