package bg.tuvarna.wine.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "grape_variety")
public class GrapeVariety {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private GrapeCategory category;

    @Column(name = "yield_l_per_kg", nullable = false, precision = 6, scale = 3)
    private BigDecimal yieldLitersPerKg;

    @Column(name = "min_kg", nullable = false, precision = 12, scale = 3)
    private BigDecimal minKg = BigDecimal.ZERO;

    protected GrapeVariety() {
    }

    public GrapeVariety(String name, GrapeCategory category, BigDecimal yieldLitersPerKg, BigDecimal minKg) {
        this.name = name;
        this.category = category;
        this.yieldLitersPerKg = yieldLitersPerKg;
        this.minKg = minKg;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public GrapeCategory getCategory() {
        return category;
    }

    public void setCategory(GrapeCategory category) {
        this.category = category;
    }

    public BigDecimal getYieldLitersPerKg() {
        return yieldLitersPerKg;
    }

    public void setYieldLitersPerKg(BigDecimal yieldLitersPerKg) {
        this.yieldLitersPerKg = yieldLitersPerKg;
    }

    public BigDecimal getMinKg() {
        return minKg;
    }

    public void setMinKg(BigDecimal minKg) {
        this.minKg = minKg;
    }

    @Override
    public String toString() {
        return name;
    }
}