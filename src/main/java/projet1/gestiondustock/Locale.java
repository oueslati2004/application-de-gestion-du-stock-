package projet1.gestiondustock;

import javafx.beans.property.*;

public class Locale {
    private final StringProperty nom = new SimpleStringProperty();
    private final StringProperty adresse = new SimpleStringProperty();

    public Locale(String nom, String adresse) {
        this.nom.set(nom);
        this.adresse.set(adresse);
    }

    // Getters and Property methods
    public String getNom() { return nom.get(); }
    public StringProperty nomProperty() { return nom; }
    public String getAdresse() { return adresse.get(); }
    public StringProperty adresseProperty() { return adresse; }
}