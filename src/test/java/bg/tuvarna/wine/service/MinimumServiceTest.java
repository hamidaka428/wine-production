package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.BottleTypeDao;
import bg.tuvarna.wine.dao.GrapeVarietyDao;
import bg.tuvarna.wine.dao.UserDao;
import bg.tuvarna.wine.model.AppUser;
import bg.tuvarna.wine.model.BottleType;
import bg.tuvarna.wine.model.GrapeCategory;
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

class MinimumServiceTest {

    private EntityManagerFactory emf;
    private CurrentUser currentUser;
    private GrapeVarietyDao varietyDao;
    private BottleTypeDao bottleTypeDao;
    private MinimumService service;
    private GrapeVariety mavrud;
    private BottleType big;

    @BeforeEach
    void setUp() {
        emf = Persistence.createEntityManagerFactory("testPU");
        currentUser = new CurrentUser();
        currentUser.set(new UserDao(emf).save(new AppUser("admin", "hash", "Администратор", Role.ADMIN)));

        varietyDao = new GrapeVarietyDao(emf);
        bottleTypeDao = new BottleTypeDao(emf);
        mavrud = varietyDao.save(new GrapeVariety("Мавруд", GrapeCategory.RED, bd("0.65"), bd("0")));
        big = bottleTypeDao.save(new BottleType(750, 0));
        service = new MinimumService(varietyDao, bottleTypeDao, currentUser);
    }

    @AfterEach
    void tearDown() {
        emf.close();
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }

    @Test
    void savesGrapeMinimum() {
        service.setGrapeMinimum(mavrud, bd("250.5"));

        BigDecimal saved = varietyDao.findAllOrdered().get(0).getMinKg();
        assertEquals(0, bd("250.5").compareTo(saved));
    }

    @Test
    void savesBottleMinimum() {
        service.setBottleMinimum(big, 300);

        assertEquals(300, bottleTypeDao.findAllLargestFirst().get(0).getMinCount());
    }

    @Test
    void rejectsInvalidGrapeMinimum() {
        assertThrows(ValidationException.class, () -> service.setGrapeMinimum(null, bd("10")));
        assertThrows(ValidationException.class, () -> service.setGrapeMinimum(mavrud, null));
        assertThrows(ValidationException.class, () -> service.setGrapeMinimum(mavrud, bd("-1")));
        assertThrows(ValidationException.class, () -> service.setGrapeMinimum(mavrud, bd("1.2345")));
    }

    @Test
    void rejectsInvalidBottleMinimum() {
        assertThrows(ValidationException.class, () -> service.setBottleMinimum(null, 10));
        assertThrows(ValidationException.class, () -> service.setBottleMinimum(big, -1));
        assertThrows(ValidationException.class, () -> service.setBottleMinimum(big, 1_000_001));
    }

    @Test
    void onlyAdminCanSetMinimums() {
        currentUser.clear();

        assertThrows(ValidationException.class, () -> service.setGrapeMinimum(mavrud, bd("10")));
        assertThrows(ValidationException.class, () -> service.setBottleMinimum(big, 10));
    }
}