package projet1.gestiondustock;

public class ExternalOrder {
    private int commandeID;
    private String fournisseur;
    private String orderDate;
    private String status;
    private String productN;

    // Constructor
    public ExternalOrder(int commandeID, String fournisseur, String orderDate, String status, String productN) {
        this.commandeID = commandeID;
        this.fournisseur = fournisseur;
        this.orderDate = orderDate;
        this.status = status;
        this.productN = productN;
    }

    // Getters and setters
    public int getCommandeID() { return commandeID; }
    public void setCommandeID(int commandeID) { this.commandeID = commandeID; }

    public String getFournisseur() { return fournisseur; }
    public void setFournisseur(String fournisseur) { this.fournisseur = fournisseur; }

    public String getOrderDate() { return orderDate; }
    public void setOrderDate(String orderDate) { this.orderDate = orderDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getProductN() { return productN; }
    public void setProductN(String productN) { this.productN = productN; }
}