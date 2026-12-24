package bg.tuvarna.wine.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "production_batch")
public class ProductionBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "wine_type_id", nullable = false)
    private WineType wineType;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal liters;

    @Column(name = "produced_at", nullable = false)
    private LocalDateTime producedAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    protected ProductionBatch() {
    }

    public ProductionBatch(WineType wineType, BigDecimal liters, AppUser user) {
        this.wineType = wineType;
        this.liters = liters;
        this.user = user;
        this.producedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public WineType getWineType() {
        return wineType;
    }

    public BigDecimal getLiters() {
        return liters;
    }

    public LocalDateTime getProducedAt() {
        return producedAt;
    }

    public AppUser getUser() {
        return user;
    }
}