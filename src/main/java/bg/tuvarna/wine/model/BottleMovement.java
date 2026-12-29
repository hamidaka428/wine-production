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

import java.time.LocalDateTime;

@Entity
@Table(name = "bottle_movement")
public class BottleMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "bottle_type_id", nullable = false)
    private BottleType bottleType;

    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BottleMovementReason reason;

    @Column(name = "moved_at", nullable = false)
    private LocalDateTime movedAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(name = "bottling_id")
    private Long bottlingId;

    protected BottleMovement() {
    }

    public BottleMovement(BottleType bottleType, int quantity, BottleMovementReason reason,
                          AppUser user, Long bottlingId) {
        this.bottleType = bottleType;
        this.quantity = quantity;
        this.reason = reason;
        this.user = user;
        this.bottlingId = bottlingId;
        this.movedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public BottleType getBottleType() {
        return bottleType;
    }

    public int getQuantity() {
        return quantity;
    }

    public BottleMovementReason getReason() {
        return reason;
    }

    public LocalDateTime getMovedAt() {
        return movedAt;
    }

    public AppUser getUser() {
        return user;
    }

    public Long getBottlingId() {
        return bottlingId;
    }
}