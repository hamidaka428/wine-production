package bg.tuvarna.wine.dao;

import bg.tuvarna.wine.model.AppUser;
import bg.tuvarna.wine.model.Role;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserDaoTest {

    private EntityManagerFactory emf;
    private UserDao dao;

    @BeforeEach
    void setUp() {
        emf = Persistence.createEntityManagerFactory("testPU");
        dao = new UserDao(emf);
    }

    @AfterEach
    void tearDown() {
        emf.close();
    }

    @Test
    void findByUsernameReturnsSavedUser() {
        dao.save(new AppUser("ivan", "hash", "Иван Иванов", Role.OPERATOR));

        AppUser found = dao.findByUsername("ivan").orElseThrow();

        assertEquals("Иван Иванов", found.getFullName());
        assertEquals(Role.OPERATOR, found.getRole());
        assertTrue(found.isActive());
        assertNotNull(found.getCreatedAt());
    }

    @Test
    void findByUsernameReturnsEmptyForUnknownUser() {
        assertTrue(dao.findByUsername("nobody").isEmpty());
    }

    @Test
    void existsByUsernameTellsIfNameIsTaken() {
        dao.save(new AppUser("maria", "hash", "Мария Петрова", Role.HOST));

        assertTrue(dao.existsByUsername("maria"));
        assertFalse(dao.existsByUsername("petar"));
    }
}