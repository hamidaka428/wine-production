package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.UserDao;
import bg.tuvarna.wine.model.AppUser;
import bg.tuvarna.wine.model.Role;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    private EntityManagerFactory emf;
    private UserDao userDao;
    private CurrentUser currentUser;
    private AuthService auth;

    @BeforeEach
    void setUp() {
        emf = Persistence.createEntityManagerFactory("testPU");
        userDao = new UserDao(emf);
        currentUser = new CurrentUser();
        auth = new AuthService(userDao, currentUser);

        userDao.save(new AppUser("ivan", AuthService.hashPassword("parola123"), "Иван Иванов", Role.OPERATOR));
    }

    @AfterEach
    void tearDown() {
        emf.close();
    }

    @Test
    void correctPasswordLogsInAndRemembersUser() {
        AppUser user = auth.login("ivan", "parola123");

        assertEquals("ivan", user.getUsername());
        assertTrue(currentUser.hasRole(Role.OPERATOR));
    }

    @Test
    void wrongPasswordIsRejected() {
        AuthException e = assertThrows(AuthException.class, () -> auth.login("ivan", "greshna"));

        assertEquals("Грешно потребителско име или парола", e.getMessage());
        assertTrue(currentUser.get().isEmpty());
    }

    @Test
    void unknownUserGetsTheSameMessage() {
        AuthException e = assertThrows(AuthException.class, () -> auth.login("nobody", "parola123"));

        assertEquals("Грешно потребителско име или парола", e.getMessage());
    }

    @Test
    void deactivatedUserIsRejected() {
        AppUser maria = new AppUser("maria", AuthService.hashPassword("tajna"), "Мария Петрова", Role.HOST);
        maria.setActive(false);
        userDao.save(maria);

        AuthException e = assertThrows(AuthException.class, () -> auth.login("maria", "tajna"));

        assertEquals("Профилът е деактивиран", e.getMessage());
        assertTrue(currentUser.get().isEmpty());
    }

    @Test
    void emptyFieldsAreRejected() {
        assertThrows(AuthException.class, () -> auth.login("", ""));
    }

    @Test
    void logoutForgetsTheUser() {
        auth.login("ivan", "parola123");

        auth.logout();

        assertTrue(currentUser.get().isEmpty());
    }
}