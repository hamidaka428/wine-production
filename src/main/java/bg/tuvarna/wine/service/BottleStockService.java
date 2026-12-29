package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.BottleMovementDao;
import bg.tuvarna.wine.dao.BottleTypeDao;
import bg.tuvarna.wine.model.BottleMovement;
import bg.tuvarna.wine.model.BottleMovementReason;
import bg.tuvarna.wine.model.BottleType;
import bg.tuvarna.wine.model.Role;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class BottleStockService {

    private static final Logger LOG = LogManager.getLogger(BottleStockService.class);
    private static final int MAX_COUNT = 1_000_000;

    private final BottleTypeDao typeDao;
    private final BottleMovementDao movementDao;
    private final CurrentUser currentUser;

    public BottleStockService(BottleTypeDao typeDao, BottleMovementDao movementDao, CurrentUser currentUser) {
        this.typeDao = typeDao;
        this.movementDao = movementDao;
        this.currentUser = currentUser;
    }

    public List<BottleType> findTypes() {
        return typeDao.findAllLargestFirst();
    }

    public int currentStock(BottleType type) {
        return movementDao.stockOf(type.getId());
    }

    public void receive(BottleType type, int count) {
        if (!currentUser.hasRole(Role.HOST)) {
            throw new ValidationException("Само домакин може да приема бутилки");
        }
        if (type == null) {
            throw new ValidationException("Изберете вид бутилка");
        }
        if (count <= 0 || count > MAX_COUNT) {
            throw new ValidationException("Броят трябва да е от 1 до " + MAX_COUNT);
        }
        movementDao.save(new BottleMovement(type, count, BottleMovementReason.DELIVERY,
                currentUser.require(), null));
        LOG.info("Приети {} бутилки от {}", count, type);
    }
}