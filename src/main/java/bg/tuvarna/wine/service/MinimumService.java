package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.BottleTypeDao;
import bg.tuvarna.wine.dao.GrapeVarietyDao;
import bg.tuvarna.wine.model.BottleType;
import bg.tuvarna.wine.model.GrapeVariety;
import bg.tuvarna.wine.model.Role;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;

public class MinimumService {

    private static final Logger LOG = LogManager.getLogger(MinimumService.class);
    private static final BigDecimal MAX_KG = new BigDecimal("1000000");
    private static final int MAX_COUNT = 1_000_000;

    private final GrapeVarietyDao varietyDao;
    private final BottleTypeDao bottleTypeDao;
    private final CurrentUser currentUser;

    public MinimumService(GrapeVarietyDao varietyDao, BottleTypeDao bottleTypeDao, CurrentUser currentUser) {
        this.varietyDao = varietyDao;
        this.bottleTypeDao = bottleTypeDao;
        this.currentUser = currentUser;
    }

    public void setGrapeMinimum(GrapeVariety variety, BigDecimal minKg) {
        requireAdmin();
        if (variety == null) {
            throw new ValidationException("Изберете сорт от таблицата");
        }
        if (minKg == null || minKg.signum() < 0 || minKg.compareTo(MAX_KG) > 0) {
            throw new ValidationException("Минимумът трябва да е от 0 до " + MAX_KG + " kg");
        }
        if (minKg.stripTrailingZeros().scale() > 3) {
            throw new ValidationException("Минимумът може да има най-много 3 цифри след запетаята");
        }
        variety.setMinKg(minKg);
        varietyDao.update(variety);
        LOG.info("Минимум за {}: {} kg", variety.getName(), minKg);
    }

    public void setBottleMinimum(BottleType type, int minCount) {
        requireAdmin();
        if (type == null) {
            throw new ValidationException("Изберете вид бутилка от таблицата");
        }
        if (minCount < 0 || minCount > MAX_COUNT) {
            throw new ValidationException("Минимумът трябва да е от 0 до " + MAX_COUNT + " броя");
        }
        type.setMinCount(minCount);
        bottleTypeDao.update(type);
        LOG.info("Минимум за {}: {} бр.", type, minCount);
    }

    private void requireAdmin() {
        if (!currentUser.hasRole(Role.ADMIN)) {
            throw new ValidationException("Само администратор може да задава минимуми");
        }
    }
}