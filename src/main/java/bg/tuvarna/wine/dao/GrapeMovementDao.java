package bg.tuvarna.wine.dao;

import bg.tuvarna.wine.model.GrapeMovement;
import jakarta.persistence.EntityManagerFactory;

import java.math.BigDecimal;

public class GrapeMovementDao extends GenericDao<GrapeMovement, Long> {

    public GrapeMovementDao(EntityManagerFactory emf) {
        super(emf, GrapeMovement.class);
    }

    public BigDecimal stockOf(Long varietyId) {
        return read(em -> em.createQuery(
                        "SELECT COALESCE(SUM(m.quantityKg), 0) FROM GrapeMovement m WHERE m.variety.id = :id",
                        BigDecimal.class)
                .setParameter("id", varietyId)
                .getSingleResult());
    }
}