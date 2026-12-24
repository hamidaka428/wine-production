package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.UserDao;
import bg.tuvarna.wine.model.AppUser;
import bg.tuvarna.wine.model.Role;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Comparator;
import java.util.List;

public class UserService {

    private static final Logger LOG = LogManager.getLogger(UserService.class);
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MAX_FULL_NAME_LENGTH = 100;

    private final UserDao userDao;
    private final CurrentUser currentUser;

    public UserService(UserDao userDao, CurrentUser currentUser) {
        this.userDao = userDao;
        this.currentUser = currentUser;
    }

    public AppUser create(String username, String password, String fullName, Role role) {
        requireAdmin();
        String login = username == null ? "" : username.trim();
        String name = fullName == null ? "" : fullName.trim();

        if (!login.matches("[A-Za-z0-9._-]{3,50}")) {
            throw new ValidationException("Потребителското име трябва да е от 3 до 50 латински букви или цифри");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Паролата трябва да е поне " + MIN_PASSWORD_LENGTH + " символа");
        }
        if (name.isEmpty() || name.length() > MAX_FULL_NAME_LENGTH) {
            throw new ValidationException("Въведете име и фамилия (до " + MAX_FULL_NAME_LENGTH + " символа)");
        }
        if (role != Role.OPERATOR && role != Role.HOST) {
            throw new ValidationException("Изберете роля – оператор или домакин");
        }
        if (userDao.existsByUsername(login)) {
            throw new ValidationException("Потребител „" + login + "“ вече съществува");
        }

        AppUser user = userDao.save(new AppUser(login, AuthService.hashPassword(password), name, role));
        LOG.info("Създаден потребител {} ({})", login, role);
        return user;
    }

    public AppUser setActive(AppUser user, boolean active) {
        requireAdmin();
        if (user == null) {
            throw new ValidationException("Изберете потребител от таблицата");
        }
        if (user.getRole() == Role.ADMIN) {
            throw new ValidationException("Администраторът не може да бъде деактивиран");
        }
        user.setActive(active);
        AppUser updated = userDao.update(user);
        LOG.info("Потребител {} е {}", user.getUsername(), active ? "активиран" : "деактивиран");
        return updated;
    }

    public List<AppUser> findAll() {
        requireAdmin();
        return userDao.findAll().stream()
                .sorted(Comparator.comparing(AppUser::getUsername))
                .toList();
    }

    private void requireAdmin() {
        if (!currentUser.hasRole(Role.ADMIN)) {
            throw new ValidationException("Само администратор може да управлява потребители");
        }
    }
}