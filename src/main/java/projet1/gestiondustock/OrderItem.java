package projet1.gestiondustock;

public class OrderItem {
    private int id;
    private int orderId;
    private int productId;
    private String productName;
    private String productReference;
    private int quantity;
    private double unitPrice;
    private int locationId; // Where the product will be stored or taken from
    private String locationName;

    public OrderItem() {}

    public OrderItem(int id, int orderId, int productId, String productName,
                     String productReference, int quantity, double unitPrice,
                     int locationId, String locationName) {
        this.id = id;
        this.orderId = orderId;
        this.productId = productId;
        this.productName = productName;
        this.productReference = productReference;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.locationId = locationId;
        this.locationName = locationName;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductReference() {
        return productReference;
    }

    public void setProductReference(String productReference) {
        this.productReference = productReference;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getLocationId() {
        return locationId;
    }

    public void setLocationId(int locationId) {
        this.locationId = locationId;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public double getTotal() {
        return quantity * unitPrice;
    }
}