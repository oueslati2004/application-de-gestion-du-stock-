package projet1.gestiondustock;

import javafx.beans.property.*;

public class Product {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty description = new SimpleStringProperty();
    private final StringProperty categorie = new SimpleStringProperty();
    private final DoubleProperty prix = new SimpleDoubleProperty();
    private final IntegerProperty quantite = new SimpleIntegerProperty();
    private final StringProperty unite = new SimpleStringProperty();
    private final StringProperty localeN = new SimpleStringProperty();

    public Product(int id, String name, String description, String categorie, double prix, int quantite, String unite, String localeN) {
        this.id.set(id);
        this.name.set(name);
        this.description.set(description);
        this.categorie.set(categorie);
        this.prix.set(prix);
        this.quantite.set(quantite);
        this.unite.set(unite);
        this.localeN.set(localeN);
    }

    // Getters and Property methods
    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }
    public String getName() { return name.get(); }
    public StringProperty nameProperty() { return name; }
    public String getDescription() { return description.get(); }
    public StringProperty descriptionProperty() { return description; }
    public String getCategorie() { return categorie.get(); }
    public StringProperty categorieProperty() { return categorie; }
    public double getPrix() { return prix.get(); }
    public DoubleProperty prixProperty() { return prix; }
    public int getQuantite() { return quantite.get(); }
    public IntegerProperty quantiteProperty() { return quantite; }
    public String getUnite() { return unite.get(); }
    public StringProperty uniteProperty() { return unite; }
    public String getLocaleN() { return localeN.get(); }
    public StringProperty localeNProperty() { return localeN; }

    public void setQuantite(int newQuantity) {
        quantite.set(newQuantity);
    }


}