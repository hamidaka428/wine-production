package bg.tuvarna.wine.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "bottle_type")
public class BottleType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "volume_ml", nullable = false, unique = true)
    private int volumeMl;

    @Column(name = "min_count", nullable = false)
    private int minCount;

    protected BottleType() {
    }

    public BottleType(int volumeMl, int minCount) {
        this.volumeMl = volumeMl;
        this.minCount = minCount;
    }

    public Long getId() {
        return id;
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    public int getMinCount() {
        return minCount;
    }

    public void setMinCount(int minCount) {
        this.minCount = minCount;
    }

    @Override
    public String toString() {
        return volumeMl + " ml";
    }
}