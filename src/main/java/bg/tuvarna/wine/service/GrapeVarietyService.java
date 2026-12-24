package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.GrapeVarietyDao;
import bg.tuvarna.wine.model.GrapeCategory;
import bg.tuvarna.wine.model.GrapeVariety;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.util.List;

public class GrapeVarietyService {

    private static final Logger LOG = LogManager.getLogger(GrapeVarietyService.class);
    private static final int MAX_NAME_LENGTH = 100;

    private final GrapeVarietyDao dao;

    public GrapeVarietyService(GrapeVarietyDao dao) {
        this.dao = dao;
    }

    public GrapeVariety create(String name, GrapeCategory category, BigDecimal yieldLitersPerKg, BigDecimal minKg) {
        String trimmed = name == null ? "" : name.trim();

        if (trimmed.isEmpty()) {
            throw new ValidationException("Въведете име на сорта");
        }
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Името е твърде дълго (до " + MAX_NAME_LENGTH + " символа)");
        }
        if (category == null) {
            throw new ValidationException("Изберете категория – бял или черен сорт");
        }
        if (yieldLitersPerKg == null || yieldLitersPerKg.signum() <= 0
                || yieldLitersPerKg.compareTo(BigDecimal.ONE) > 0) {
            throw new ValidationException("Добивът трябва да е между 0 и 1 литър от kg");
        }
        if (minKg == null || minKg.signum() < 0) {
            throw new ValidationException("Критичният минимум не може да е отрицателен");
        }
        if (dao.existsByName(trimmed)) {
            throw new ValidationException("Сорт с име „" + trimmed + "“ вече съществува");
        }

        GrapeVariety variety = dao.save(new GrapeVariety(trimmed, category, yieldLitersPerKg, minKg));
        LOG.info("Добавен сорт {} ({}), добив {} л/kg", variety.getName(), category, yieldLitersPerKg);
        return variety;
    }

    public List<GrapeVariety> findAll() {
        return dao.findAllOrdered();
    }
}