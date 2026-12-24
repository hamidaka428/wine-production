package bg.tuvarna.wine.service;

import bg.tuvarna.wine.dao.WineTypeDao;
import bg.tuvarna.wine.model.RecipeItem;
import bg.tuvarna.wine.model.Role;
import bg.tuvarna.wine.model.WineType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WineTypeService {

    private static final Logger LOG = LogManager.getLogger(WineTypeService.class);
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_DESCRIPTION_LENGTH = 500;

    private final WineTypeDao dao;
    private final CurrentUser currentUser;

    public WineTypeService(WineTypeDao dao, CurrentUser currentUser) {
        this.dao = dao;
        this.currentUser = currentUser;
    }

    public WineType create(String name, String description, List<RecipeItem> recipe) {
        if (!currentUser.hasRole(Role.OPERATOR)) {
            throw new ValidationException("Само оператор може да създава вина");
        }
        String wineName = name == null ? "" : name.trim();
        String text = description == null || description.isBlank() ? null : description.trim();

        if (wineName.isEmpty() || wineName.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Въведете име на виното (до " + MAX_NAME_LENGTH + " символа)");
        }
        if (text != null && text.length() > MAX_DESCRIPTION_LENGTH) {
            throw new ValidationException("Описанието е твърде дълго (до " + MAX_DESCRIPTION_LENGTH + " символа)");
        }
        validateRecipe(recipe);
        if (dao.existsByName(wineName)) {
            throw new ValidationException("Вино с име „" + wineName + "“ вече съществува");
        }

        WineType wine = dao.save(new WineType(wineName, text, recipe));
        LOG.info("Създадено вино {} с {} сорта в рецептата", wineName, recipe.size());
        return wine;
    }

    public List<WineType> findAll() {
        return dao.findAllOrdered();
    }

    private static void validateRecipe(List<RecipeItem> recipe) {
        if (recipe == null || recipe.isEmpty()) {
            throw new ValidationException("Добавете поне един сорт в рецептата");
        }
        Set<Long> varietyIds = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        for (RecipeItem item : recipe) {
            if (item.getVariety() == null) {
                throw new ValidationException("Изберете сорт грозде");
            }
            BigDecimal share = item.getSharePercent();
            if (share == null || share.signum() <= 0) {
                throw new ValidationException("Делът на всеки сорт трябва да е над 0%");
            }
            if (share.stripTrailingZeros().scale() > 2) {
                throw new ValidationException("Делът може да има най-много 2 цифри след запетаята");
            }
            if (!varietyIds.add(item.getVariety().getId())) {
                throw new ValidationException("Сортът „" + item.getVariety().getName() + "“ е добавен два пъти");
            }
            total = total.add(share);
        }
        if (total.compareTo(HUNDRED) != 0) {
            throw new ValidationException("Сумата на дяловете трябва да е 100%, а е "
                    + total.stripTrailingZeros().toPlainString() + "%");
        }
    }
}