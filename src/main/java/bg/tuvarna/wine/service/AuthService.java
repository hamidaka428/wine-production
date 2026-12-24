package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.UserDao;
import bg.tuvarna.wine.model.AppUser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.mindrot.jbcrypt.BCrypt;

public class AuthService {

    private static final Logger LOG = LogManager.getLogger(AuthService.class);

    private final UserDao userDao;
    private final CurrentUser currentUser;


    public AuthService(UserDao userDao, CurrentUser currentUser) {
        this.userDao = userDao;
        this.currentUser = currentUser;
    }

    public AppUser login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new AuthException("Въведете потребителско име и парола");
        }

        AppUser user = userDao.findByUsername(username.trim())
                .filter(u -> BCrypt.checkpw(password, u.getPasswordHash()))
                .orElseThrow(() -> {
                    LOG.warn("Неуспешен вход за потребител {}", username);
                    return new AuthException("Грешно потребителско име или парола");
                });

        if (!user.isActive()) {
            LOG.warn("Опит за вход с деактивиран профил {}", username);
            throw new AuthException("Профилът е деактивиран");
        }

        currentUser.set(user);
        LOG.info("Вход: {} ({})", user.getUsername(), user.getRole());
        return user;
    }

    public void logout() {
        currentUser.get().ifPresent(u -> LOG.info("Изход: {}", u.getUsername()));
        currentUser.clear();
    }

    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }
}