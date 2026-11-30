package bg.tuvarna.wine.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Един EntityManagerFactory за цялото приложение (Singleton).
 *
 * Данните за връзка се четат от файла db.properties в папката, от която се
 * стартира приложението. Файлът НЕ е в git — копирайте db.properties.example.
 */
public final class JpaUtil {

    private static final Logger LOG = LogManager.getLogger(JpaUtil.class);
    private static final String PERSISTENCE_UNIT = "winePU";
    private static final Path DB_PROPERTIES = Path.of("db.properties");

    private static EntityManagerFactory emf;

    private JpaUtil() {
    }

    public static synchronized EntityManagerFactory getEntityManagerFactory() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT, loadConnectionSettings());
        }
        return emf;
    }

    public static EntityManager createEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    public static synchronized void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        emf = null;
    }

    private static Map<String, String> loadConnectionSettings() {
        if (!Files.exists(DB_PROPERTIES)) {
            throw new IllegalStateException(
                    "Липсва " + DB_PROPERTIES.toAbsolutePath() + " — копирайте db.properties.example");
        }
        Properties file = new Properties();
        try (InputStream in = Files.newInputStream(DB_PROPERTIES)) {
            file.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Не може да се прочете " + DB_PROPERTIES, e);
        }

        Map<String, String> settings = new HashMap<>();
        settings.put("jakarta.persistence.jdbc.url", required(file, "db.url"));
        settings.put("jakarta.persistence.jdbc.user", required(file, "db.user"));
        settings.put("jakarta.persistence.jdbc.password", file.getProperty("db.password", ""));
        LOG.info("Свързване към {}", settings.get("jakarta.persistence.jdbc.url"));
        return settings;
    }

    private static String required(Properties file, String key) {
        String value = file.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("В db.properties липсва " + key);
        }
        return value.trim();
    }
}
