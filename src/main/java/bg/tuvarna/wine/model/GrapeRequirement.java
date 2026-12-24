package bg.tuvarna.wine.model;

import java.math.BigDecimal;

public record GrapeRequirement(GrapeVariety variety, BigDecimal requiredKg, BigDecimal availableKg) {

    public boolean isEnough() {
        return availableKg.compareTo(requiredKg) >= 0;
    }
}