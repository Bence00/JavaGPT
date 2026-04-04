package hu.ppke.javagpt_javafx;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import protocol.Request;
import protocol.Response;

import java.io.IOException;

/**
 * A bejelentkezési / regisztrációs képernyő controllere.
 */
public class LoginController {

    @FXML private HBox titleBar;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private Button registerButton;

    private HelloApplication app;
    private double dragOffsetX;
    private double dragOffsetY;

    public void init(HelloApplication app) {
        this.app = app;
    }

    // --- Ablak húzás ---

    @FXML
    private void onTitleBarPressed(MouseEvent e) {
        dragOffsetX = e.getSceneX();
        dragOffsetY = e.getSceneY();
    }

    @FXML
    private void onTitleBarDragged(MouseEvent e) {
        Stage stage = (Stage) titleBar.getScene().getWindow();
        stage.setX(e.getScreenX() - dragOffsetX);
        stage.setY(e.getScreenY() - dragOffsetY);
    }

    // --- Ablak vezérlők ---

    @FXML
    private void handleMinimize() {
        ((Stage) titleBar.getScene().getWindow()).setIconified(true);
    }

    @FXML
    private void handleClose() {
        Platform.exit();
    }

    // --- Auth ---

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
