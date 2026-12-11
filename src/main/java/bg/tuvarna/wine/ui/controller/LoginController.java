package bg.tuvarna.wine.ui.controller;

import bg.tuvarna.wine.app.AppContext;
import bg.tuvarna.wine.service.AuthException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    private final AppContext context;

    public LoginController(AppContext context) {
        this.context = context;
    }

    @FXML
    private void onLogin() {
        try {
            context.authService().login(usernameField.getText(), passwordField.getText());
            context.showMain();
        } catch (AuthException e) {
            errorLabel.setText(e.getMessage());
            passwordField.clear();
        }
    }
}