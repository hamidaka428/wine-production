package bg.tuvarna.wine.dao;

import bg.tuvarna.wine.model.GrapeVariety;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class GrapeVarietyDao extends GenericDao<GrapeVariety, Long> {

    public GrapeVarietyDao(EntityManagerFactory emf) {
        super(emf, GrapeVariety.class);
    }

    public boolean existsByName(String name) {
        return read(em -> em.createQuery(
                        "SELECT COUNT(v) FROM GrapeVariety v WHERE LOWER(v.name) = LOWER(:name)", Long.class)
                .setParameter("name", name)
                .getSingleResult() > 0);
    }

    public List<GrapeVariety> findAllOrdered() {
        return read(em -> em.createQuery(
                        "SELECT v FROM GrapeVariety v ORDER BY v.name", GrapeVariety.class)
                .getResultList());
    }
}