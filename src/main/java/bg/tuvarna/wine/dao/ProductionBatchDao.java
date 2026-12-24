package bg.tuvarna.wine.dao;

import bg.tuvarna.wine.model.GrapeMovement;
import bg.tuvarna.wine.model.GrapeMovementReason;
import bg.tuvarna.wine.model.GrapeRequirement;
import bg.tuvarna.wine.model.ProductionBatch;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class ProductionBatchDao extends GenericDao<ProductionBatch, Long> {

    public ProductionBatchDao(EntityManagerFactory emf) {
        super(emf, ProductionBatch.class);
    }

    public ProductionBatch saveWithGrapeUsage(ProductionBatch batch, List<GrapeRequirement> grapes) {
        return inTransaction(em -> {
            em.persist(batch);
            for (GrapeRequirement grape : grapes) {
                em.persist(new GrapeMovement(grape.variety(), grape.requiredKg().negate(),
                        GrapeMovementReason.PRODUCTION, batch.getUser(), batch.getId()));
            }
            return batch;
        });
    }

    public List<ProductionBatch> findAllNewestFirst() {
        return read(em -> em.createQuery(
                        "SELECT b FROM ProductionBatch b ORDER BY b.producedAt DESC, b.id DESC", ProductionBatch.class)
                .getResultList());
    }
}