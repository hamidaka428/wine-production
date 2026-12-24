package bg.tuvarna.wine.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "wine_type")
public class WineType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recipe_item", joinColumns = @JoinColumn(name = "wine_type_id"))
    private List<RecipeItem> recipe = new ArrayList<>();

    protected WineType() {
    }

    public WineType(String name, String description, List<RecipeItem> recipe) {
        this.name = name;
        this.description = description;
        this.recipe = new ArrayList<>(recipe);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<RecipeItem> getRecipe() {
        return List.copyOf(recipe);
    }

    @Override
    public String toString() {
        return name;
    }
}