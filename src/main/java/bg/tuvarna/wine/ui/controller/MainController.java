package bg.tuvarna.wine.ui.controller;

import bg.tuvarna.wine.app.AppContext;
import bg.tuvarna.wine.model.AppUser;
import bg.tuvarna.wine.model.Role;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainController {

    @FXML
    private Label welcomeLabel;
    @FXML
    private Label roleLabel;
    @FXML
    private VBox menuBox;
    @FXML
    private StackPane contentArea;

    private final AppContext context;

    public MainController(AppContext context) {
        this.context = context;
    }

    @FXML
    private void initialize() {
        AppUser user = context.currentUser().require();
        welcomeLabel.setText("Здравей, " + user.getFullName());
        roleLabel.setText("Роля: " + roleName(user.getRole()));

        for (MainMenuItem item : MainMenuItem.forRole(user.getRole())) {
            Button button = new Button(item.getTitle());
            button.setMaxWidth(Double.MAX_VALUE);
            button.setOnAction(event -> open(item));
            menuBox.getChildren().add(button);
        }
    }

    private void open(MainMenuItem item) {
        if (context.hasView(item.getFxml())) {
            contentArea.getChildren().setAll(context.loadView(item.getFxml()));
        } else {
            contentArea.getChildren().setAll(new Label("Екранът „" + item.getTitle() + "“ още не е готов"));
        }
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