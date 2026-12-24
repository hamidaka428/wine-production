package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.UserDao;
import bg.tuvarna.wine.model.AppUser;
import bg.tuvarna.wine.model.Role;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserServiceTest {

    private EntityManagerFactory emf;
    private CurrentUser currentUser;
    private AuthService auth;
    private UserService service;
    private AppUser admin;

    @BeforeEach
    void setUp() {
        emf = Persistence.createEntityManagerFactory("testPU");
        UserDao userDao = new UserDao(emf);
        admin = userDao.save(new AppUser("admin", "hash", "Администратор", Role.ADMIN));

        currentUser = new CurrentUser();
        currentUser.set(admin);
        auth = new AuthService(userDao, currentUser);
        service = new UserService(userDao, currentUser);
    }

    @AfterEach
    void tearDown() {
        emf.close();
    }

    @Test
    void createdOperatorCanLogIn() {
        service.create("ivan", "parola123", "Иван Иванов", Role.OPERATOR);

        AppUser loggedIn = auth.login("ivan", "parola123");

        assertEquals(Role.OPERATOR, loggedIn.getRole());
    }

    @Test
    void rejectsDuplicateUsername() {
        service.create("ivan", "parola123", "Иван Иванов", Role.OPERATOR);

        assertThrows(ValidationException.class,
                () -> service.create("ivan", "druga123", "Иван Петров", Role.HOST));
    }

    @Test
    void rejectsInvalidInput() {
        assertThrows(ValidationException.class, () -> service.create("iv", "parola123", "Иван", Role.HOST));
        assertThrows(ValidationException.class, () -> service.create("ivan", "123", "Иван", Role.HOST));
        assertThrows(ValidationException.class, () -> service.create("ivan", "parola123", " ", Role.HOST));
        assertThrows(ValidationException.class, () -> service.create("ivan", "parola123", "Иван", null));
    }

    @Test
    void cannotCreateSecondAdmin() {
        assertThrows(ValidationException.class,
                () -> service.create("shef", "parola123", "Шеф", Role.ADMIN));
    }

    @Test
    void deactivatedUserCannotLogInUntilActivated() {
        AppUser maria = service.create("maria", "parola123", "Мария Петрова", Role.HOST);

        maria = service.setActive(maria, false);
        assertThrows(AuthException.class, () -> auth.login("maria", "parola123"));

        service.setActive(maria, true);
        assertEquals("maria", auth.login("maria", "parola123").getUsername());
    }

    @Test
    void adminCannotBeDeactivated() {
        assertThrows(ValidationException.class, () -> service.setActive(admin, false));
    }

    @Test
    void onlyAdminCanManageUsers() {
        service.create("ivan", "parola123", "Иван Иванов", Role.OPERATOR);
        auth.login("ivan", "parola123");

        assertThrows(ValidationException.class,
                () -> service.create("petar", "parola123", "Петър Петров", Role.HOST));
        assertThrows(ValidationException.class, () -> service.findAll());
    }

    @Test
    void findAllIsSortedByUsername() {
        service.create("maria", "parola123", "Мария Петрова", Role.HOST);
        service.create("ivan", "parola123", "Иван Иванов", Role.OPERATOR);

        List<String> names = service.findAll().stream().map(AppUser::getUsername).toList();

        assertEquals(List.of("admin", "ivan", "maria"), names);
    }
}