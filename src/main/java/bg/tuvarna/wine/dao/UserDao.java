package bg.tuvarna.wine.dao;

import bg.tuvarna.wine.model.AppUser;
import jakarta.persistence.EntityManagerFactory;

import java.util.Optional;

public class UserDao extends GenericDao<AppUser, Long> {

    public UserDao(EntityManagerFactory emf) {
        super(emf, AppUser.class);
    }

    public Optional<AppUser> findByUsername(String username) {
        return read(em -> em.createQuery(
                        "SELECT u FROM AppUser u WHERE u.username = :username", AppUser.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst());
    }

    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }
}