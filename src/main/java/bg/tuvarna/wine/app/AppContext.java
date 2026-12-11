package bg.tuvarna.wine.app;

import bg.tuvarna.wine.dao.UserDao;
import bg.tuvarna.wine.service.AuthService;
import bg.tuvarna.wine.service.CurrentUser;
import bg.tuvarna.wine.ui.controller.LoginController;
import bg.tuvarna.wine.ui.controller.MainController;
import jakarta.persistence.EntityManagerFactory;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

public class AppContext {

    private final CurrentUser currentUser = new CurrentUser();
    private final AuthService authService;
    private Stage stage;

    public AppContext(EntityManagerFactory emf) {
        UserDao userDao = new UserDao(emf);
        this.authService = new AuthService(userDao, currentUser);
    }

    public AuthService authService() {
        return authService;
    }

    public CurrentUser currentUser() {
        return currentUser;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void showLogin() {
        show("/fxml/login.fxml", "Вход", 420, 340);
    }

    public void showMain() {
        show("/fxml/main.fxml", "Производство на вина", 900, 600);
    }

    private void show(String fxml, String title, double width, double height) {
        FXMLLoader loader = new FXMLLoader(AppContext.class.getResource(fxml));
        loader.setControllerFactory(this::createController);
        try {
            Parent root = loader.load();
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(AppContext.class.getResource("/css/app.css").toExternalForm());
            stage.setTitle(title);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            throw new UncheckedIOException("Не може да се зареди " + fxml, e);
        }
    }

    private Object createController(Class<?> type) {
        if (type == LoginController.class) {
            return new LoginController(this);
        }
        if (type == MainController.class) {
            return new MainController(this);
        }
        throw new IllegalArgumentException("Непознат контролер: " + type.getName());
    }
}