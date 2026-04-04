package hu.ppke.javagpt_javafx;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import protocol.Request;
import protocol.Response;

import java.io.IOException;

/**
 * A bejelentkezési / regisztrációs képernyő controllere.
 */
public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private Button registerButton;

    private HelloApplication app;

    public void init(HelloApplication app) {
        this.app = app;
    }

    @FXML
    private void handleLogin() {
        handleAuth(false);
    }

    @FXML
    private void handleRegister() {
        handleAuth(true);
    }

    private void handleAuth(boolean isRegister) {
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
                if (isRegister) {
                    Response reg = app.getConnection().send(Request.register(username, password));
                    if (!reg.isOk()) {
                        showError(reg.getMessage());
                        return;
                    }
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

    private void showError(String message) {
        Platform.runLater(() -> errorLabel.setText(message));
    }

    private void setButtonsDisabled(boolean disabled) {
        Platform.runLater(() -> {
            loginButton.setDisable(disabled);
            registerButton.setDisable(disabled);
        });
    }
}
