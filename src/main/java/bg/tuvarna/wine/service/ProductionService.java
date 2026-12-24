package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.ProductionBatchDao;
import bg.tuvarna.wine.model.GrapeRequirement;
import bg.tuvarna.wine.model.GrapeVariety;
import bg.tuvarna.wine.model.ProductionBatch;
import bg.tuvarna.wine.model.RecipeItem;
import bg.tuvarna.wine.model.Role;
import bg.tuvarna.wine.model.WineType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

public class ProductionService {

    private static final Logger LOG = LogManager.getLogger(ProductionService.class);
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal MAX_LITERS = new BigDecimal("1000000");

    private final ProductionBatchDao dao;
    private final GrapeStockService grapeStock;
    private final CurrentUser currentUser;

    public ProductionService(ProductionBatchDao dao, GrapeStockService grapeStock, CurrentUser currentUser) {
        this.dao = dao;
        this.grapeStock = grapeStock;
        this.currentUser = currentUser;
    }

    public List<GrapeRequirement> calculate(WineType wine, BigDecimal liters) {
        if (wine == null) {
            throw new ValidationException("Изберете вино");
        }
        if (liters == null || liters.signum() <= 0 || liters.compareTo(MAX_LITERS) > 0) {
            throw new ValidationException("Литрите трябва да са над 0 и до " + MAX_LITERS);
        }
        if (liters.stripTrailingZeros().scale() > 3) {
            throw new ValidationException("Литрите може да имат най-много 3 цифри след запетаята");
        }
        return wine.getRecipe().stream()
                .map(item -> new GrapeRequirement(item.getVariety(), requiredKg(item, liters),
                        grapeStock.currentStock(item.getVariety())))
                .toList();
    }

    public ProductionBatch produce(WineType wine, BigDecimal liters) {
        if (!currentUser.hasRole(Role.OPERATOR)) {
            throw new ValidationException("Само оператор може да произвежда вино");
        }
        List<GrapeRequirement> grapes = calculate(wine, liters);

        String missing = grapes.stream()
                .filter(grape -> !grape.isEnough())
                .map(grape -> grape.variety().getName() + " – нужни " + grape.requiredKg().toPlainString()
                        + " kg, налични " + grape.availableKg().toPlainString() + " kg")
                .collect(Collectors.joining("; "));
        if (!missing.isEmpty()) {
            throw new ValidationException("Няма достатъчно грозде: " + missing);
        }

        ProductionBatch batch = dao.saveWithGrapeUsage(
                new ProductionBatch(wine, liters, currentUser.require()), grapes);
        LOG.info("Произведена партида {}: {} л {}", batch.getId(), liters, wine.getName());
        return batch;
    }

    public List<ProductionBatch> findAll() {
        return dao.findAllNewestFirst();
    }

    private static BigDecimal requiredKg(RecipeItem item, BigDecimal liters) {
        GrapeVariety variety = item.getVariety();
        return liters.multiply(item.getSharePercent())
                .divide(HUNDRED.multiply(variety.getYieldLitersPerKg()), 3, RoundingMode.CEILING);
    }
}