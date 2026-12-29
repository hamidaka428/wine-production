package bg.tuvarna.wine.app;

import bg.tuvarna.wine.dao.UserDao;
import bg.tuvarna.wine.service.AuthService;
import bg.tuvarna.wine.service.CurrentUser;
import bg.tuvarna.wine.ui.controller.LoginController;
import bg.tuvarna.wine.ui.controller.MainController;
import bg.tuvarna.wine.service.UserService;
import bg.tuvarna.wine.ui.controller.UserController;
import bg.tuvarna.wine.dao.GrapeVarietyDao;
import bg.tuvarna.wine.dao.WineTypeDao;
import bg.tuvarna.wine.service.GrapeVarietyService;
import bg.tuvarna.wine.service.WineTypeService;
import bg.tuvarna.wine.ui.controller.WineController;
import bg.tuvarna.wine.dao.GrapeMovementDao;
import bg.tuvarna.wine.dao.ProductionBatchDao;
import bg.tuvarna.wine.service.GrapeStockService;
import bg.tuvarna.wine.service.ProductionService;
import bg.tuvarna.wine.ui.controller.ProductionController;
import bg.tuvarna.wine.dao.BottleMovementDao;
import bg.tuvarna.wine.dao.BottleTypeDao;
import bg.tuvarna.wine.service.BottleStockService;
import bg.tuvarna.wine.ui.controller.BottleController;
import bg.tuvarna.wine.ui.controller.GrapeIntakeController;
import bg.tuvarna.wine.ui.controller.GrapeVarietyController;
import bg.tuvarna.wine.service.MinimumService;
import bg.tuvarna.wine.ui.controller.MinimumController;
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
    private final UserService userService;
    private final GrapeVarietyService grapeVarietyService;
    private final WineTypeService wineTypeService;
    private final GrapeStockService grapeStockService;
    private final ProductionService productionService;
    private Stage stage;
    private final BottleStockService bottleStockService;
    private final MinimumService minimumService;

    public AppContext(EntityManagerFactory emf) {
        UserDao userDao = new UserDao(emf);
        this.authService = new AuthService(userDao, currentUser);
        this.userService = new UserService(userDao, currentUser);
        this.grapeVarietyService = new GrapeVarietyService(new GrapeVarietyDao(emf));
        this.wineTypeService = new WineTypeService(new WineTypeDao(emf), currentUser);
        this.grapeStockService = new GrapeStockService(new GrapeMovementDao(emf), currentUser);
        this.productionService = new ProductionService(new ProductionBatchDao(emf), grapeStockService, currentUser);
        this.bottleStockService = new BottleStockService(
                new BottleTypeDao(emf), new BottleMovementDao(emf), currentUser);
        this.minimumService = new MinimumService(
                new GrapeVarietyDao(emf), new BottleTypeDao(emf), currentUser);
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
        show("/fxml/main.fxml", "Производство на вина", 1000, 650);
    }

    public boolean hasView(String fxml) {
        return AppContext.class.getResource(fxml) != null;
    }

    public Parent loadView(String fxml) {
        FXMLLoader loader = new FXMLLoader(AppContext.class.getResource(fxml));
        loader.setControllerFactory(this::createController);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Не може да се зареди " + fxml, e);
        }
    }

    private void show(String fxml, String title, double width, double height) {
        Scene scene = new Scene(loadView(fxml), width, height);
        scene.getStylesheets().add(AppContext.class.getResource("/css/app.css").toExternalForm());
        stage.setTitle(title);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    private Object createController(Class<?> type) {
        if (type == LoginController.class) {
            return new LoginController(this);
        }
        if (type == MainController.class) {
            return new MainController(this);
        }
        if (type == UserController.class) {
            return new UserController(userService);
        }
        if (type == WineController.class) {
            return new WineController(wineTypeService, grapeVarietyService);
        }
        if (type == ProductionController.class) {
            return new ProductionController(productionService, wineTypeService);
        }
        if (type == BottleController.class) {
            return new BottleController(bottleStockService);
        }
        if (type == GrapeVarietyController.class) {
            return new GrapeVarietyController(grapeVarietyService);
        }
        if (type == GrapeIntakeController.class) {
            return new GrapeIntakeController(grapeStockService, grapeVarietyService);
        }
        if (type == MinimumController.class) {
            return new MinimumController(minimumService, grapeVarietyService, bottleStockService);
        }
        throw new IllegalArgumentException("Непознат контролер: " + type.getName());
    }
}