package projet1.gestiondustock;
public class Inventory {
    private int id;
    private int productId;
    private String productName;
    private String productReference;
    private String productType; // Consumable or Durable
    private int locationId;
    private String locationName;
    private int quantity;
    private int minStock;
    private String status; // OK, Low, Critical

    public Inventory() {}

    public Inventory(int id, int productId, String productName, String productReference,
                     String productType, int locationId, String locationName,
                     int quantity, int minStock, String status) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.productReference = productReference;
        this.productType = productType;
        this.locationId = locationId;
        this.locationName = locationName;
        this.quantity = quantity;
        this.minStock = minStock;
        this.status = status;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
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

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        updateStatus();
    }

    public int getMinStock() {
        return minStock;
    }

    public void setMinStock(int minStock) {
        this.minStock = minStock;
        updateStatus();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    private void updateStatus() {
        if (quantity <= 0) {
            status = "Out of Stock";
        } else if (quantity < minStock) {
            status = "Low";
        } else {
            status = "OK";
        }
    }
}