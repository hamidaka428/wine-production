package bg.tuvarna.wine.ui.controller;

import bg.tuvarna.wine.app.AppContext;
import bg.tuvarna.wine.model.AppUser;
import bg.tuvarna.wine.model.Role;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainController {

    @FXML
    private Label welcomeLabel;
    @FXML
    private Label roleLabel;

    private final AppContext context;

    public MainController(AppContext context) {
        this.context = context;
    }

    @FXML
    private void initialize() {
        AppUser user = context.currentUser().require();
        welcomeLabel.setText("Здравей, " + user.getFullName());
        roleLabel.setText("Роля: " + roleName(user.getRole()));
    }

    @FXML
    private void onLogout() {
        context.authService().logout();
        context.showLogin();
    }

    private static String roleName(Role role) {
        return switch (role) {
            case ADMIN -> "Администратор";
            case OPERATOR -> "Оператор";
            case HOST -> "Домакин";
        };
    }
}