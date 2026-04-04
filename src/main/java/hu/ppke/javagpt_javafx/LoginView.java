package hu.ppke.javagpt_javafx;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import protocol.Request;
import protocol.Response;

import java.io.IOException;

/**
 * Bejelentkezési és regisztrációs képernyő.
 */
public class LoginView extends VBox {

    private final HelloApplication app;
    private final TextField usernameField;
    private final PasswordField passwordField;
    private final Label errorLabel;
    private final Button loginButton;
    private final Button registerButton;

    public LoginView(HelloApplication app) {
        this.app = app;

        setAlignment(Pos.CENTER);
        setSpacing(12);
        setPadding(new Insets(40));

        Label title = new Label("JavaGPT");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");

        usernameField = new TextField();
        usernameField.setPromptText("Felhasználónév");
        usernameField.setMaxWidth(300);

        passwordField = new PasswordField();
        passwordField.setPromptText("Jelszó");
        passwordField.setMaxWidth(300);

        errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);

        loginButton = new Button("Bejelentkezés");
        loginButton.setDefaultButton(true);
        loginButton.setMinWidth(140);

        registerButton = new Button("Regisztráció");
        registerButton.setMinWidth(140);

        loginButton.setOnAction(e -> handleAuth(false));
        registerButton.setOnAction(e -> handleAuth(true));

        getChildren().addAll(title, usernameField, passwordField, errorLabel, loginButton, registerButton);
    }

    /**
     * Kezeli a bejelentkezést vagy regisztrációt háttérszálon.
     *
     * @param isRegister true ha regisztráció, false ha bejelentkezés
     */
    private void handleAuth(boolean isRegister) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Felhasználónév és jelszó kötelező.");
            return;
        }

        setButtonsDisabled(true);
        errorLabel.setText("");

        // Hálózati hívás háttérszálon — ne fagyassza be a GUI-t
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
        loginButton.setDisable(disabled);
        registerButton.setDisable(disabled);
    }
}
