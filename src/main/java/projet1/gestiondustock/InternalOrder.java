package projet1.gestiondustock;

import javafx.beans.property.*;

public class InternalOrder {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty localnom = new SimpleStringProperty();
    private final StringProperty date = new SimpleStringProperty();
    private final StringProperty orderItem = new SimpleStringProperty();

    public InternalOrder(int id, String localnom, String date, String orderItem) {
        this.id.set(id);
        this.localnom.set(localnom);
        this.date.set(date);
        this.orderItem.set(orderItem);
    }

    // Getters and Property methods
    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }
    public String getLocalnom() { return localnom.get(); }
    public StringProperty localnomProperty() { return localnom; }
    public String getDate() { return date.get(); }
    public StringProperty dateProperty() { return date; }
    public String getOrderItem() { return orderItem.get(); }
    public StringProperty orderItemProperty() { return orderItem; }
}