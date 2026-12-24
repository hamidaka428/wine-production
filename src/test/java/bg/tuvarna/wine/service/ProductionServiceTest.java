package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.GrapeMovementDao;
import bg.tuvarna.wine.dao.GrapeVarietyDao;
import bg.tuvarna.wine.dao.ProductionBatchDao;
import bg.tuvarna.wine.dao.UserDao;
import bg.tuvarna.wine.dao.WineTypeDao;
import bg.tuvarna.wine.model.AppUser;
import bg.tuvarna.wine.model.GrapeCategory;
import bg.tuvarna.wine.model.GrapeRequirement;
import bg.tuvarna.wine.model.GrapeVariety;
import bg.tuvarna.wine.model.ProductionBatch;
import bg.tuvarna.wine.model.RecipeItem;
import bg.tuvarna.wine.model.Role;
import bg.tuvarna.wine.model.WineType;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductionServiceTest {

    private EntityManagerFactory emf;
    private AppUser operator;
    private CurrentUser currentUser;
    private GrapeStockService stock;
    private ProductionBatchDao batchDao;
    private ProductionService service;
    private GrapeVariety mavrud;
    private GrapeVariety merlot;
    private WineType pureMavrud;
    private WineType blend;

    @BeforeEach
    void setUp() {
        emf = Persistence.createEntityManagerFactory("testPU");

        operator = new UserDao(emf).save(new AppUser("ivan", "hash", "Иван Иванов", Role.OPERATOR));
        currentUser = new CurrentUser();
        currentUser.set(operator);

        GrapeVarietyDao varietyDao = new GrapeVarietyDao(emf);
        mavrud = varietyDao.save(new GrapeVariety("Мавруд", GrapeCategory.RED, bd("0.65"), bd("0")));
        merlot = varietyDao.save(new GrapeVariety("Мерло", GrapeCategory.RED, bd("0.70"), bd("0")));

        WineTypeDao wineDao = new WineTypeDao(emf);
        pureMavrud = wineDao.save(new WineType("Мавруд", null,
                List.of(new RecipeItem(mavrud, bd("100")))));
        blend = wineDao.save(new WineType("Купаж", null,
                List.of(new RecipeItem(mavrud, bd("60")), new RecipeItem(merlot, bd("40")))));

        stock = new GrapeStockService(new GrapeMovementDao(emf), currentUser);
        batchDao = new ProductionBatchDao(emf);
        service = new ProductionService(batchDao, stock, currentUser);
    }

    @AfterEach
    void tearDown() {
        emf.close();
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }

    private static void assertNumber(String expected, BigDecimal actual) {
        assertEquals(0, bd(expected).compareTo(actual), "очаквано " + expected + ", а е " + actual);
    }

    private static BigDecimal requiredFor(List<GrapeRequirement> grapes, String varietyName) {
        return grapes.stream()
                .filter(grape -> grape.variety().getName().equals(varietyName))
                .findFirst().orElseThrow().requiredKg();
    }

    @Test
    void calculatesKgForOneVariety() {
        assertNumber("1000", requiredFor(service.calculate(pureMavrud, bd("650")), "Мавруд"));
    }

    @Test
    void calculatesKgForBlendAndRoundsUp() {
        List<GrapeRequirement> grapes = service.calculate(blend, bd("100"));

        assertNumber("92.308", requiredFor(grapes, "Мавруд"));
        assertNumber("57.143", requiredFor(grapes, "Мерло"));
    }

    @Test
    void produceSavesBatchAndTakesGrapesFromStock() {
        stock.receive(mavrud, bd("100"));
        stock.receive(merlot, bd("100"));

        service.produce(blend, bd("100"));

        assertEquals(1, service.findAll().size());
        assertNumber("7.692", stock.currentStock(mavrud));
        assertNumber("42.857", stock.currentStock(merlot));
    }

    @Test
    void notEnoughOfOneVarietyChangesNothing() {
        stock.receive(mavrud, bd("100"));
        stock.receive(merlot, bd("10"));

        assertThrows(ValidationException.class, () -> service.produce(blend, bd("100")));

        assertEquals(0, service.findAll().size());
        assertNumber("100", stock.currentStock(mavrud));
        assertNumber("10", stock.currentStock(merlot));
    }

    @Test
    void errorInTheMiddleRollsBackEverything() {
        stock.receive(mavrud, bd("100"));
        List<GrapeRequirement> brokenSecondRow = List.of(
                new GrapeRequirement(mavrud, bd("50"), bd("100")),
                new GrapeRequirement(merlot, null, bd("0")));

        assertThrows(RuntimeException.class, () -> batchDao.saveWithGrapeUsage(
                new ProductionBatch(blend, bd("100"), operator), brokenSecondRow));

        assertEquals(0, service.findAll().size());
        assertNumber("100", stock.currentStock(mavrud));
    }

    @Test
    void rejectsInvalidInput() {
        assertThrows(ValidationException.class, () -> service.calculate(null, bd("100")));
        assertThrows(ValidationException.class, () -> service.calculate(blend, bd("0")));
        assertThrows(ValidationException.class, () -> service.calculate(blend, bd("-5")));
        assertThrows(ValidationException.class, () -> service.calculate(blend, null));
    }

    @Test
    void onlyOperatorCanProduce() {
        stock.receive(mavrud, bd("2000"));
        currentUser.clear();

        assertThrows(ValidationException.class, () -> service.produce(pureMavrud, bd("100")));
    }
}