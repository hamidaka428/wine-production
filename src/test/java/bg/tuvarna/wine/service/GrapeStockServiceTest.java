package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.GrapeMovementDao;
import bg.tuvarna.wine.dao.GrapeVarietyDao;
import bg.tuvarna.wine.dao.UserDao;
import bg.tuvarna.wine.model.AppUser;
import bg.tuvarna.wine.model.GrapeCategory;
import bg.tuvarna.wine.model.GrapeMovement;
import bg.tuvarna.wine.model.GrapeMovementReason;
import bg.tuvarna.wine.model.GrapeVariety;
import bg.tuvarna.wine.model.Role;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GrapeStockServiceTest {

    private EntityManagerFactory emf;
    private CurrentUser currentUser;
    private GrapeStockService service;
    private GrapeVariety mavrud;

    @BeforeEach
    void setUp() {
        emf = Persistence.createEntityManagerFactory("testPU");

        AppUser host = new UserDao(emf).save(new AppUser("host", "hash", "Домакин Тест", Role.HOST));
        currentUser = new CurrentUser();
        currentUser.set(host);

        mavrud = new GrapeVarietyDao(emf).save(
                new GrapeVariety("Мавруд", GrapeCategory.RED, new BigDecimal("0.65"), new BigDecimal("100")));

        service = new GrapeStockService(new GrapeMovementDao(emf), currentUser);
    }

    @AfterEach
    void tearDown() {
        emf.close();
    }

    private static BigDecimal kg(String value) {
        return new BigDecimal(value);
    }

    private static void assertKg(String expected, BigDecimal actual) {
        assertEquals(0, kg(expected).compareTo(actual), "очаквани " + expected + " kg, а са " + actual);
    }

    @Test
    void newVarietyHasZeroStock() {
        assertKg("0", service.currentStock(mavrud));
    }

    @Test
    void receiveIncreasesStock() {
        service.receive(mavrud, kg("500"));
        service.receive(mavrud, kg("250.5"));

        assertKg("750.5", service.currentStock(mavrud));
    }

    @Test
    void receiveRemembersWhoAndWhy() {
        GrapeMovement movement = service.receive(mavrud, kg("100"));

        assertEquals("host", movement.getUser().getUsername());
        assertEquals(GrapeMovementReason.DELIVERY, movement.getReason());
    }

    @Test
    void receiveRejectsZeroOrNegative() {
        assertThrows(ValidationException.class, () -> service.receive(mavrud, kg("0")));
        assertThrows(ValidationException.class, () -> service.receive(mavrud, kg("-5")));
    }

    @Test
    void consumeDecreasesStock() {
        service.receive(mavrud, kg("500"));

        service.consume(mavrud, kg("200"), 1L);

        assertKg("300", service.currentStock(mavrud));
    }

    @Test
    void consumeMoreThanAvailableIsRejectedAndStockStaysTheSame() {
        service.receive(mavrud, kg("100"));

        assertThrows(ValidationException.class, () -> service.consume(mavrud, kg("150"), 1L));

        assertKg("100", service.currentStock(mavrud));
    }

    @Test
    void consumeWithoutBatchIsRejected() {
        service.receive(mavrud, kg("100"));

        assertThrows(ValidationException.class, () -> service.consume(mavrud, kg("50"), null));
    }

    @Test
    void receiveWithoutLoggedInUserFails() {
        currentUser.clear();

        assertThrows(IllegalStateException.class, () -> service.receive(mavrud, kg("100")));
    }
}