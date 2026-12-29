package bg.tuvarna.wine.dao;

import bg.tuvarna.wine.model.BottleMovement;
import jakarta.persistence.EntityManagerFactory;

public class BottleMovementDao extends GenericDao<BottleMovement, Long> {

    public BottleMovementDao(EntityManagerFactory emf) {
        super(emf, BottleMovement.class);
    }

    public int stockOf(Long bottleTypeId) {
        Long sum = read(em -> em.createQuery(
                        "SELECT SUM(m.quantity) FROM BottleMovement m WHERE m.bottleType.id = :id", Long.class)
                .setParameter("id", bottleTypeId)
                .getSingleResult());
        return sum == null ? 0 : sum.intValue();
    }
}