package bg.tuvarna.wine.service;

import bg.tuvarna.wine.model.AppUser;
import bg.tuvarna.wine.model.Role;

import java.util.Optional;

public class CurrentUser {

    private AppUser user;

    public Optional<AppUser> get() {
        return Optional.ofNullable(user);
    }

    public AppUser require() {
        if (user == null) {
            throw new IllegalStateException("Няма влязъл потребител");
        }
        return user;
    }

    public boolean hasRole(Role role) {
        return user != null && user.getRole() == role;
    }

    void set(AppUser user) {
        this.user = user;
    }

    void clear() {
        this.user = null;
    }
}