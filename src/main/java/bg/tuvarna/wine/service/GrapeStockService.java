package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.GrapeMovementDao;
import bg.tuvarna.wine.model.GrapeMovement;
import bg.tuvarna.wine.model.GrapeMovementReason;
import bg.tuvarna.wine.model.GrapeVariety;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;

public class GrapeStockService {

    private static final Logger LOG = LogManager.getLogger(GrapeStockService.class);

    private final GrapeMovementDao dao;
    private final CurrentUser currentUser;

    public GrapeStockService(GrapeMovementDao dao, CurrentUser currentUser) {
        this.dao = dao;
        this.currentUser = currentUser;
    }

    public GrapeMovement receive(GrapeVariety variety, BigDecimal kg) {
        requireVariety(variety);
        requirePositive(kg);

        GrapeMovement movement = dao.save(
                new GrapeMovement(variety, kg, GrapeMovementReason.DELIVERY, currentUser.require(), null));
        LOG.info("Приход {} kg {}", kg, variety.getName());
        return movement;
    }

    public GrapeMovement consume(GrapeVariety variety, BigDecimal kg, Long batchId) {
        requireVariety(variety);
        requirePositive(kg);
        if (batchId == null) {
            throw new ValidationException("Липсва партида за изписването");
        }

        BigDecimal available = currentStock(variety);
        if (available.compareTo(kg) < 0) {
            throw new ValidationException("Няма достатъчно грозде „" + variety.getName()
                    + "“: нужни " + kg + " kg, налични " + available + " kg");
        }

        GrapeMovement movement = dao.save(
                new GrapeMovement(variety, kg.negate(), GrapeMovementReason.PRODUCTION, currentUser.require(), batchId));
        LOG.info("Изписани {} kg {} за партида {}", kg, variety.getName(), batchId);
        return movement;
    }

    public BigDecimal currentStock(GrapeVariety variety) {
        requireVariety(variety);
        return dao.stockOf(variety.getId());
    }

    private static void requireVariety(GrapeVariety variety) {
        if (variety == null) {
            throw new ValidationException("Изберете сорт грозде");
        }
    }

    private static void requirePositive(BigDecimal kg) {
        if (kg == null || kg.signum() <= 0) {
            throw new ValidationException("Количеството трябва да е по-голямо от 0 kg");
        }
    }
}