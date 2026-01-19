package projet1.gestiondustock;

public class OrderMetadata {
    String requestedBy;
    String priority;
    String status;
    String dateRequested;

    OrderMetadata(String requestedBy, String priority, String status, String dateRequested) {
        this.requestedBy = requestedBy;
        this.priority = priority;
        this.status = status;
        this.dateRequested = dateRequested;
    }
}