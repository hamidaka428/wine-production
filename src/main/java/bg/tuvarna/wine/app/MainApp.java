package bg.tuvarna.wine.app;

import bg.tuvarna.wine.dao.JpaUtil;
import jakarta.persistence.EntityManagerFactory;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MainApp extends Application {

    private static final Logger LOG = LogManager.getLogger(MainApp.class);

    @Override
    public void start(Stage stage) {
        LOG.info("Стартиране на приложението");

        EntityManagerFactory emf;
        try {
            emf = JpaUtil.getEntityManagerFactory();
            LOG.info("Връзката с базата е успешна");
        } catch (RuntimeException e) {
            LOG.error("Няма връзка с базата", e);
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Няма връзка с базата данни");
            alert.setContentText("Проверете db.properties и дали PostgreSQL работи.\n" + e.getMessage());
            alert.showAndWait();
            Platform.exit();
            return;
        }

        AppContext context = new AppContext(emf);
        context.setStage(stage);
        context.showLogin();
    }

    @Override
    public void stop() {
        JpaUtil.close();
        LOG.info("Приложението е затворено");
    }

    public static void main(String[] args) {
        launch(args);
    }
}