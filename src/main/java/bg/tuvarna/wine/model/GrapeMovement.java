package bg.tuvarna.wine.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "grape_movement")
public class GrapeMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "variety_id", nullable = false)
    private GrapeVariety variety;

    @Column(name = "quantity_kg", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantityKg;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GrapeMovementReason reason;

    @Column(name = "moved_at", nullable = false)
    private LocalDateTime movedAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(name = "batch_id")
    private Long batchId;

    protected GrapeMovement() {
    }

    public GrapeMovement(GrapeVariety variety, BigDecimal quantityKg, GrapeMovementReason reason,
                         AppUser user, Long batchId) {
        this.variety = variety;
        this.quantityKg = quantityKg;
        this.reason = reason;
        this.user = user;
        this.batchId = batchId;
        this.movedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public GrapeVariety getVariety() {
        return variety;
    }

    public BigDecimal getQuantityKg() {
        return quantityKg;
    }

    public GrapeMovementReason getReason() {
        return reason;
    }

    public LocalDateTime getMovedAt() {
        return movedAt;
    }

    public AppUser getUser() {
        return user;
    }

    public Long getBatchId() {
        return batchId;
    }
}