package bg.tuvarna.wine.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;

@Embeddable
public class RecipeItem {

    @ManyToOne(optional = false)
    @JoinColumn(name = "variety_id", nullable = false)
    private GrapeVariety variety;

    @Column(name = "share_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal sharePercent;

    protected RecipeItem() {
    }

    public RecipeItem(GrapeVariety variety, BigDecimal sharePercent) {
        this.variety = variety;
        this.sharePercent = sharePercent;
    }

    public GrapeVariety getVariety() {
        return variety;
    }

    public BigDecimal getSharePercent() {
        return sharePercent;
    }
}