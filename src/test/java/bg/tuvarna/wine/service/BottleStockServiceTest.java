package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.BottleMovementDao;
import bg.tuvarna.wine.dao.BottleTypeDao;
import bg.tuvarna.wine.dao.UserDao;
import bg.tuvarna.wine.model.AppUser;
import bg.tuvarna.wine.model.BottleMovement;
import bg.tuvarna.wine.model.BottleMovementReason;
import bg.tuvarna.wine.model.BottleType;
import bg.tuvarna.wine.model.Role;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BottleStockServiceTest {

    private EntityManagerFactory emf;
    private AppUser host;
    private CurrentUser currentUser;
    private BottleMovementDao movementDao;
    private BottleStockService service;
    private BottleType small;
    private BottleType big;

    @BeforeEach
    void setUp() {
        emf = Persistence.createEntityManagerFactory("testPU");
        host = new UserDao(emf).save(new AppUser("maria", "hash", "Мария Петрова", Role.HOST));
        currentUser = new CurrentUser();
        currentUser.set(host);

        BottleTypeDao typeDao = new BottleTypeDao(emf);
        small = typeDao.save(new BottleType(187, 0));
        big = typeDao.save(new BottleType(750, 0));

        movementDao = new BottleMovementDao(emf);
        service = new BottleStockService(typeDao, movementDao, currentUser);
    }

    @AfterEach
    void tearDown() {
        emf.close();
    }

    @Test
    void stockIsZeroAtStart() {
        assertEquals(0, service.currentStock(big));
    }

    @Test
    void receiveIncreasesOnlyThatType() {
        service.receive(big, 100);
        service.receive(big, 50);

        assertEquals(150, service.currentStock(big));
        assertEquals(0, service.currentStock(small));
    }

    @Test
    void usageDecreasesStock() {
        service.receive(big, 100);
        movementDao.save(new BottleMovement(big, -30, BottleMovementReason.BOTTLING, host, 1L));

        assertEquals(70, service.currentStock(big));
    }

    @Test
    void typesAreSortedLargestFirst() {
        List<Integer> volumes = service.findTypes().stream().map(BottleType::getVolumeMl).toList();

        assertEquals(List.of(750, 187), volumes);
    }

    @Test
    void rejectsInvalidInput() {
        assertThrows(ValidationException.class, () -> service.receive(null, 10));
        assertThrows(ValidationException.class, () -> service.receive(big, 0));
        assertThrows(ValidationException.class, () -> service.receive(big, -5));
        assertThrows(ValidationException.class, () -> service.receive(big, 1_000_001));
    }

    @Test
    void onlyHostCanReceive() {
        currentUser.clear();

        assertThrows(ValidationException.class, () -> service.receive(big, 10));
    }
}