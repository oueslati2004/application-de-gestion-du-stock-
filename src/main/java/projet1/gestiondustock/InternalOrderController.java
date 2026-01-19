package projet1.gestiondustock;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class InternalOrderController {

    // FXML-injected components
    @FXML private TextField orderIdField;
    @FXML private ComboBox<String> locationComboBox;
    @FXML private TextField requestedByField;
    @FXML private DatePicker dateRequiredPicker;
    @FXML private ComboBox<String> priorityComboBox;
    @FXML private ComboBox<String> itemComboBox;
    @FXML private TextField quantityField;
    @FXML private Button submitItemButton;
    @FXML private TableView<OrderItem> orderItemsTable;
    @FXML private TableColumn<OrderItem, String> itemIdColumn;
    @FXML private TableColumn<OrderItem, String> itemNameColumn;
    @FXML private TableColumn<OrderItem, Integer> quantityColumn;
    @FXML private TableColumn<OrderItem, Void> actionColumn;
    @FXML private Button clearButton;
    @FXML private Button submitButton;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilterComboBox;
    @FXML private Button refreshButton;
    @FXML private TableView<InternalOrder> ordersTable;
    @FXML private TableColumn<InternalOrder, Integer> orderIdColumn;
    @FXML private TableColumn<InternalOrder, String> locationColumn;
    @FXML private TableColumn<InternalOrder, String> requestedByColumn;
    @FXML private TableColumn<InternalOrder, String> dateRequestedColumn;
    @FXML private TableColumn<InternalOrder, String> dateRequiredColumn;
    @FXML private TableColumn<InternalOrder, String> statusColumn;
    @FXML private TableColumn<InternalOrder, String> priorityColumn;
    @FXML private TableColumn<InternalOrder, Void> orderActionColumn;
    @FXML private Label statusLabel;

    private InternalOrderDAO orderDAO;
    private localeDAO localeDAO;
    private ProductDAO productDAO;
    private ObservableList<InternalOrder> orderList = FXCollections.observableArrayList();
    private ObservableList<OrderItem> orderItemsList = FXCollections.observableArrayList();
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private Map<Integer, OrderMetadata> orderMetadata = new HashMap<>();

    // Nested class for order items in the UI
    public static class OrderItem {
        private final SimpleStringProperty itemId;
        private final SimpleStringProperty itemName;
        private final IntegerProperty quantity;

        public OrderItem(String itemId, String itemName, int quantity) {
            this.itemId = new SimpleStringProperty(itemId);
            this.itemName = new SimpleStringProperty(itemName);
            this.quantity = new SimpleIntegerProperty(quantity);
        }

        public String getItemId() { return itemId.get(); }
        public String getItemName() { return itemName.get(); }
        public int getQuantity() { return quantity.get(); }
        public SimpleStringProperty itemIdProperty() { return itemId; }
        public SimpleStringProperty itemNameProperty() { return itemName; }
        public IntegerProperty quantityProperty() { return quantity; }
    }

    // Nested class to store UI-only fields
    private static class OrderMetadata {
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

    @FXML
    private void initialize() {
        // Initialize DAOs
        orderDAO = new InternalOrderDAO();
        localeDAO = new localeDAO();
        productDAO = new ProductDAO();

        // Initialize ComboBoxes
        priorityComboBox.getItems().addAll("Low", "Medium", "High");
        statusFilterComboBox.getItems().addAll("All", "Pending", "Approved", "Completed");
        statusFilterComboBox.setValue("All");
        try {
            locationComboBox.getItems().setAll(localeDAO.getAllLocales().stream()
                    .map(Locale::getNom)
                    .toList());
            itemComboBox.getItems().setAll(productDAO.getAllProducts().stream()
                    .map(Product::getName)
                    .toList());
        } catch (SQLException e) {
            showAlert("Error", "Failed to load locations or products: " + e.getMessage());
        }

        // Initialize order items table
        itemIdColumn.setCellValueFactory(new PropertyValueFactory<>("itemId"));
        itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button deleteButton = new Button("Delete");

            {
                deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                deleteButton.setOnAction(e -> {
                    OrderItem item = getTableView().getItems().get(getIndex());
                    orderItemsList.remove(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteButton);
            }
        });
        orderItemsTable.setItems(orderItemsList);

        // Initialize orders table
        orderIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("localnom"));
        requestedByColumn.setCellValueFactory(cellData -> {
            InternalOrder order = cellData.getValue();
            OrderMetadata metadata = orderMetadata.get(order.getId());
            return new SimpleStringProperty(metadata != null ? metadata.requestedBy : "");
        });
        dateRequestedColumn.setCellValueFactory(cellData -> {
            InternalOrder order = cellData.getValue();
            OrderMetadata metadata = orderMetadata.get(order.getId());
            return new SimpleStringProperty(metadata != null ? metadata.dateRequested : LocalDate.now().format(dateFormatter));
        });
        dateRequiredColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        statusColumn.setCellValueFactory(cellData -> {
            InternalOrder order = cellData.getValue();
            OrderMetadata metadata = orderMetadata.get(order.getId());
            return new SimpleStringProperty(metadata != null ? metadata.status : "Pending");
        });
        priorityColumn.setCellValueFactory(cellData -> {
            InternalOrder order = cellData.getValue();
            OrderMetadata metadata = orderMetadata.get(order.getId());
            return new SimpleStringProperty(metadata != null ? metadata.priority : "");
        });
        orderActionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Delete");
            private final HBox actions = new HBox(5, editButton, deleteButton);

            {
                editButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
                deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                editButton.setOnAction(e -> {
                    InternalOrder order = getTableView().getItems().get(getIndex());
                    loadOrderForEdit(order);
                });
                deleteButton.setOnAction(e -> {
                    InternalOrder order = getTableView().getItems().get(getIndex());
                    deleteOrder(order);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actions);
            }
        });

        // Set column widths as percentages
        orderIdColumn.prefWidthProperty().bind(ordersTable.widthProperty().multiply(0.1));
        locationColumn.prefWidthProperty().bind(ordersTable.widthProperty().multiply(0.15));
        requestedByColumn.prefWidthProperty().bind(ordersTable.widthProperty().multiply(0.15));
        dateRequestedColumn.prefWidthProperty().bind(ordersTable.widthProperty().multiply(0.15));
        dateRequiredColumn.prefWidthProperty().bind(ordersTable.widthProperty().multiply(0.15));
        statusColumn.prefWidthProperty().bind(ordersTable.widthProperty().multiply(0.1));
        priorityColumn.prefWidthProperty().bind(ordersTable.widthProperty().multiply(0.1));
        orderActionColumn.prefWidthProperty().bind(ordersTable.widthProperty().multiply(0.15));

        ordersTable.setItems(orderList);

        // Load initial data and set status
        try {
            orderList.setAll(orderDAO.getAllInternalOrders());
            updateStatusLabel();
        } catch (SQLException e) {
            showAlert("Error", "Failed to load orders: " + e.getMessage());
        }

        // Listen for changes in the order list to update status
        orderList.addListener((javafx.beans.Observable observable) -> updateStatusLabel());
    }

    private void updateStatusLabel() {
        statusLabel.setText("Showing " + orderList.size() + " orders.");
    }

    @FXML
    private void handleSubmitItem(ActionEvent event) {
        String itemName = itemComboBox.getValue();
        String quantityText = quantityField.getText().trim();

        if (itemName == null || quantityText.isEmpty()) {
            showAlert("Error", "Please select an item and enter a quantity.");
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityText);
            if (quantity <= 0) {
                showAlert("Error", "Quantity must be positive.");
                return;
            }
            Product product = productDAO.getAllProducts().stream()
                    .filter(p -> p.getName().equals(itemName))
                    .findFirst()
                    .orElse(null);
            if (product == null) {
                showAlert("Error", "Selected product not found.");
                return;
            }
            orderItemsList.add(new OrderItem(String.valueOf(product.getId()), itemName, quantity));
            itemComboBox.getSelectionModel().clearSelection();
            quantityField.clear();
        } catch (NumberFormatException e) {
            showAlert("Error", "Quantity must be a number.");
        } catch (SQLException e) {
            showAlert("Error", "Database error: " + e.getMessage());
        }
    }

    @FXML
    private void handleSubmit(ActionEvent event) {
        String location = locationComboBox.getValue();
        String requestedBy = requestedByField.getText().trim();
        LocalDate dateRequired = dateRequiredPicker.getValue();
        String priority = priorityComboBox.getValue();

        // Validate required fields
        if (location == null || dateRequired == null || orderItemsList.isEmpty()) {
            showAlert("Error", "Location, date required, and at least one item are required.");
            return;
        }

        try {
            for (OrderItem item : orderItemsList) {
                // Step 1: Retrieve the product from the database
                Product product = productDAO.getProductByName(item.getItemName());
                if (product == null) {
                    showAlert("Error", "Product not found: " + item.getItemName());
                    return;
                }

                // Step 2: Check if there is sufficient stock
                int availableQuantity = product.getQuantite();
                int orderedQuantity = item.getQuantity();
                if (availableQuantity < orderedQuantity) {
                    showAlert("Error", "Insufficient stock for " + item.getItemName() + ". Available: " + availableQuantity);
                    return;
                }

                // Step 3: Create the internal order
                InternalOrder order = new InternalOrder(
                        0, // ID is auto-generated
                        location,
                        dateRequired.format(dateFormatter),
                        item.getItemName()
                );
                orderDAO.addInternalOrder(order);

                // Step 4: Reduce the product quantity
                int newQuantity = availableQuantity - orderedQuantity;
                product.setQuantite(newQuantity);
                productDAO.updateProduct(product);

                // Store additional metadata (UI-only fields)
                orderMetadata.put(order.getId(), new OrderMetadata(
                        requestedBy,
                        priority,
                        "Pending",
                        LocalDate.now().format(dateFormatter)
                ));
            }

            // Refresh the order list and clear the form
            orderList.setAll(orderDAO.getAllInternalOrders());
            handleClear(null);
            showAlert("Success", "Order submitted successfully.");

        } catch (SQLException e) {
            showAlert("Error", "Database error: " + e.getMessage());
        }
    }

    @FXML
    private void handleClear(ActionEvent event) {
        orderIdField.clear();
        locationComboBox.getSelectionModel().clearSelection();
        requestedByField.clear();
        dateRequiredPicker.setValue(null);
        priorityComboBox.getSelectionModel().clearSelection();
        itemComboBox.getSelectionModel().clearSelection();
        quantityField.clear();
        orderItemsList.clear();
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        try {
            orderList.setAll(orderDAO.getAllInternalOrders());
            locationComboBox.getItems().setAll(localeDAO.getAllLocales().stream()
                    .map(Locale::getNom)
                    .toList());
            itemComboBox.getItems().setAll(productDAO.getAllProducts().stream()
                    .map(Product::getName)
                    .toList());
            ordersTable.refresh();
            showAlert("Success", "Table refreshed.");
        } catch (SQLException e) {
            showAlert("Error", "Error refreshing table: " + e.getMessage());
        }
    }

    private void loadOrderForEdit(InternalOrder order) {
        orderIdField.setText(String.valueOf(order.getId()));
        locationComboBox.setValue(order.getLocalnom());
        dateRequiredPicker.setValue(LocalDate.parse(order.getDate(), dateFormatter));
        OrderMetadata metadata = orderMetadata.get(order.getId());
        if (metadata != null) {
            requestedByField.setText(metadata.requestedBy);
            priorityComboBox.setValue(metadata.priority);
        }
        orderItemsList.clear();
        try {
            Product product = productDAO.getAllProducts().stream()
                    .filter(p -> p.getName().equals(order.getOrderItem()))
                    .findFirst()
                    .orElse(null);
            if (product != null) {
                orderItemsList.add(new OrderItem(String.valueOf(product.getId()), order.getOrderItem(), 1));
            }
        } catch (SQLException e) {
            showAlert("Error", "Error loading product: " + e.getMessage());
        }
    }

    private void deleteOrder(InternalOrder order) {
        try {
            orderDAO.deleteInternalOrder(order.getId());
            orderMetadata.remove(order.getId());
            orderList.setAll(orderDAO.getAllInternalOrders());
            showAlert("Success", "Order deleted: ID " + order.getId());
        } catch (SQLException e) {
            showAlert("Error", "Error deleting order: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(title.equals("Error") ? Alert.AlertType.ERROR : Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}