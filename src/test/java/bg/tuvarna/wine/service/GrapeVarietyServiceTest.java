package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.GrapeVarietyDao;
import bg.tuvarna.wine.model.GrapeCategory;
import bg.tuvarna.wine.model.GrapeVariety;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GrapeVarietyServiceTest {

    private EntityManagerFactory emf;
    private GrapeVarietyService service;

    @BeforeEach
    void setUp() {
        emf = Persistence.createEntityManagerFactory("testPU");
        service = new GrapeVarietyService(new GrapeVarietyDao(emf));
    }

    @AfterEach
    void tearDown() {
        emf.close();
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }

    @Test
    void createsValidVarietyAndTrimsName() {
        GrapeVariety variety = service.create("  Мавруд  ", GrapeCategory.RED, bd("0.65"), bd("500"));

        assertNotNull(variety.getId());
        assertEquals("Мавруд", variety.getName());
    }

    @Test
    void rejectsEmptyName() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.create("   ", GrapeCategory.RED, bd("0.65"), bd("0")));

        assertEquals("Въведете име на сорта", e.getMessage());
    }

    @Test
    void rejectsMissingCategory() {
        assertThrows(ValidationException.class,
                () -> service.create("Мавруд", null, bd("0.65"), bd("0")));
    }

    @Test
    void rejectsYieldOutsideZeroToOne() {
        assertThrows(ValidationException.class,
                () -> service.create("Мавруд", GrapeCategory.RED, bd("0"), bd("0")));
        assertThrows(ValidationException.class,
                () -> service.create("Мавруд", GrapeCategory.RED, bd("1.2"), bd("0")));
    }

    @Test
    void rejectsNegativeMinimum() {
        assertThrows(ValidationException.class,
                () -> service.create("Мавруд", GrapeCategory.RED, bd("0.65"), bd("-1")));
    }

    @Test
    void rejectsDuplicateNameIgnoringCase() {
        service.create("Мавруд", GrapeCategory.RED, bd("0.65"), bd("0"));

        assertThrows(ValidationException.class,
                () -> service.create("мавруд", GrapeCategory.RED, bd("0.70"), bd("0")));
    }

    @Test
    void findAllReturnsVarietiesSortedByName() {
        service.create("Мавруд", GrapeCategory.RED, bd("0.65"), bd("0"));
        service.create("Димят", GrapeCategory.WHITE, bd("0.70"), bd("0"));
        service.create("Каберне", GrapeCategory.RED, bd("0.60"), bd("0"));

        List<String> names = service.findAll().stream().map(GrapeVariety::getName).toList();

        assertEquals(List.of("Димят", "Каберне", "Мавруд"), names);
    }
}