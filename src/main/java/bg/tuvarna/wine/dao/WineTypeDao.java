package bg.tuvarna.wine.dao;

import bg.tuvarna.wine.model.WineType;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class WineTypeDao extends GenericDao<WineType, Long> {

    public WineTypeDao(EntityManagerFactory emf) {
        super(emf, WineType.class);
    }

    public boolean existsByName(String name) {
        return read(em -> em.createQuery(
                        "SELECT COUNT(w) FROM WineType w WHERE LOWER(w.name) = LOWER(:name)", Long.class)
                .setParameter("name", name)
                .getSingleResult() > 0);
    }

    public List<WineType> findAllOrdered() {
        return read(em -> em.createQuery(
                        "SELECT w FROM WineType w ORDER BY w.name", WineType.class)
                .getResultList());
    }
}