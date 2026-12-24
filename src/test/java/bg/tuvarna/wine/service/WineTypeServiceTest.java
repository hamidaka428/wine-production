package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.GrapeVarietyDao;
import bg.tuvarna.wine.dao.UserDao;
import bg.tuvarna.wine.dao.WineTypeDao;
import bg.tuvarna.wine.model.AppUser;
import bg.tuvarna.wine.model.GrapeCategory;
import bg.tuvarna.wine.model.GrapeVariety;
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

class WineTypeServiceTest {

    private EntityManagerFactory emf;
    private CurrentUser currentUser;
    private WineTypeService service;
    private GrapeVariety mavrud;
    private GrapeVariety merlot;

    @BeforeEach
    void setUp() {
        emf = Persistence.createEntityManagerFactory("testPU");

        currentUser = new CurrentUser();
        currentUser.set(new UserDao(emf).save(new AppUser("ivan", "hash", "Иван Иванов", Role.OPERATOR)));

        GrapeVarietyDao varietyDao = new GrapeVarietyDao(emf);
        mavrud = varietyDao.save(new GrapeVariety("Мавруд", GrapeCategory.RED,
                new BigDecimal("0.65"), BigDecimal.ZERO));
        merlot = varietyDao.save(new GrapeVariety("Мерло", GrapeCategory.RED,
                new BigDecimal("0.70"), BigDecimal.ZERO));

        service = new WineTypeService(new WineTypeDao(emf), currentUser);
    }

    @AfterEach
    void tearDown() {
        emf.close();
    }

    private static RecipeItem item(GrapeVariety variety, String share) {
        return new RecipeItem(variety, new BigDecimal(share));
    }

    private void assertRejected(List<RecipeItem> recipe) {
        assertThrows(ValidationException.class, () -> service.create("Купаж", null, recipe));
        assertEquals(0, service.findAll().size());
    }

    @Test
    void savesWineTogetherWithItsRecipe() {
        service.create("  Купаж  ", "Червено вино", List.of(item(mavrud, "60"), item(merlot, "40")));

        WineType saved = service.findAll().get(0);

        assertEquals("Купаж", saved.getName());
        assertEquals(2, saved.getRecipe().size());
        BigDecimal total = saved.getRecipe().stream()
                .map(RecipeItem::getSharePercent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, new BigDecimal("100").compareTo(total));
    }

    @Test
    void rejectsEmptyRecipe() {
        assertRejected(List.of());
    }

    @Test
    void rejectsSharesThatDoNotSumToHundred() {
        assertRejected(List.of(item(mavrud, "60"), item(merlot, "39.99")));
        assertRejected(List.of(item(mavrud, "60"), item(merlot, "50")));
    }

    @Test
    void rejectsZeroOrNegativeShare() {
        assertRejected(List.of(item(mavrud, "100"), item(merlot, "0")));
        assertRejected(List.of(item(mavrud, "110"), item(merlot, "-10")));
    }

    @Test
    void rejectsSameVarietyTwice() {
        assertRejected(List.of(item(mavrud, "50"), item(mavrud, "50")));
    }

    @Test
    void rejectsDuplicateNameIgnoringCase() {
        service.create("Купаж", null, List.of(item(mavrud, "100")));

        assertThrows(ValidationException.class,
                () -> service.create("купаж", null, List.of(item(merlot, "100"))));
    }

    @Test
    void onlyOperatorCanCreateWine() {
        currentUser.clear();

        assertRejected(List.of(item(mavrud, "100")));
    }
}