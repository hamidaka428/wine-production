package bg.tuvarna.wine.app;

import bg.tuvarna.wine.dao.JpaUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * JavaFX приложението. Засега отваря празен главен прозорец и проверява
 * връзката с базата. Входът (login) и навигацията се добавят в седмица 2.
 */
public class MainApp extends Application {

    private static final Logger LOG = LogManager.getLogger(MainApp.class);

    @Override
    public void start(Stage stage) throws Exception {
        LOG.info("Стартиране на приложението");

        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/main.fxml"));
        Scene scene = new Scene(loader.load(), 900, 600);
        scene.getStylesheets().add(MainApp.class.getResource("/css/app.css").toExternalForm());

        stage.setTitle("Производство на вина");
        stage.setScene(scene);
        stage.show();

        checkDatabase();
    }

    private void checkDatabase() {
        try {
            JpaUtil.getEntityManagerFactory();
            LOG.info("Връзката с базата е успешна");
        } catch (RuntimeException e) {
            LOG.error("Няма връзка с базата", e);
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Няма връзка с базата данни");
            alert.setContentText("Проверете db.properties и дали PostgreSQL работи.\n" + e.getMessage());
            alert.showAndWait();
        }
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
