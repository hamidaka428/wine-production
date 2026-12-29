package bg.tuvarna.wine.dao;

import bg.tuvarna.wine.model.BottleType;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class BottleTypeDao extends GenericDao<BottleType, Long> {

    public BottleTypeDao(EntityManagerFactory emf) {
        super(emf, BottleType.class);
    }

    public List<BottleType> findAllLargestFirst() {
        return read(em -> em.createQuery(
                        "SELECT b FROM BottleType b ORDER BY b.volumeMl DESC", BottleType.class)
                .getResultList());
    }
}