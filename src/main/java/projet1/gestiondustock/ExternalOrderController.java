package projet1.gestiondustock;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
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

public class ExternalOrderController {

    // FXML-injected components
    @FXML private TextField orderIdField;
    @FXML private ComboBox<String> supplierComboBox;
    @FXML private DatePicker orderDatePicker;
    @FXML private DatePicker expectedDeliveryDatePicker;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private TextField totalAmountField;
    @FXML private TextArea notesField;
    @FXML private ComboBox<String> productComboBox;
    @FXML private TextField quantityField;
    @FXML private TextField unitPriceField;
    @FXML private Button addItemBtn;
    @FXML private Button saveOrderBtn;
    @FXML private Button clearOrderBtn;
    @FXML private TextField searchOrderField;
    @FXML private Button searchOrderBtn;
    @FXML private Button refreshOrderBtn;
    @FXML private Button exportOrderBtn;
    @FXML private TableView<OrderItem> orderItemsTableView;
    @FXML private TableColumn<OrderItem, String> colItemProduct;
    @FXML private TableColumn<OrderItem, Integer> colItemQuantity;
    @FXML private TableColumn<OrderItem, Double> colItemUnitPrice;
    @FXML private TableColumn<OrderItem, Double> colItemTotal;
    @FXML private TableColumn<OrderItem, Void> colItemActions;
    @FXML private TableView<ExternalOrder> ordersTableView;
    @FXML private TableColumn<ExternalOrder, Integer> colOrderId;
    @FXML private TableColumn<ExternalOrder, String> colOrderSupplier;
    @FXML private TableColumn<ExternalOrder, String> colOrderDate;
    @FXML private TableColumn<ExternalOrder, String> colExpectedDelivery;
    @FXML private TableColumn<ExternalOrder, String> colOrderStatus;
    @FXML private TableColumn<ExternalOrder, Double> colOrderTotal;
    @FXML private TableColumn<ExternalOrder, Void> colOrderActions;
    @FXML private Label orderStatusLabel;
    @FXML private Label orderCountLabel;

    private ExternalOrderDAO orderDAO;
    private SupplierDAO supplierDAO;
    private ProductDAO productDAO;
    private ObservableList<ExternalOrder> orderList = FXCollections.observableArrayList();
    private ObservableList<OrderItem> orderItemsList = FXCollections.observableArrayList();
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private Map<Integer, OrderMetadata> orderMetadata = new HashMap<>();

    // Nested class for order items in the UI
    public static class OrderItem {
        private final SimpleStringProperty product;
        private final SimpleIntegerProperty quantity;
        private final SimpleDoubleProperty unitPrice;
        private final SimpleDoubleProperty total;

        public OrderItem(String product, int quantity, double unitPrice) {
            this.product = new SimpleStringProperty(product);
            this.quantity = new SimpleIntegerProperty(quantity);
            this.unitPrice = new SimpleDoubleProperty(unitPrice);
            this.total = new SimpleDoubleProperty(quantity * unitPrice);
        }

        public String getProduct() { return product.get(); }
        public int getQuantity() { return quantity.get(); }
        public double getUnitPrice() { return unitPrice.get(); }
        public double getTotal() { return total.get(); }
        public SimpleStringProperty productProperty() { return product; }
        public SimpleIntegerProperty quantityProperty() { return quantity; }
        public SimpleDoubleProperty unitPriceProperty() { return unitPrice; }
        public SimpleDoubleProperty totalProperty() { return total; }
    }

    // Nested class to store UI-only fields
    private static class OrderMetadata {
        String expectedDeliveryDate;
        String notes;
        double totalAmount;

        OrderMetadata(String expectedDeliveryDate, String notes, double totalAmount) {
            this.expectedDeliveryDate = expectedDeliveryDate;
            this.notes = notes;
            this.totalAmount = totalAmount;
        }
    }

    @FXML
    private void initialize() {
        // Initialize DAOs
        orderDAO = new ExternalOrderDAO();
        supplierDAO = new SupplierDAO();
        productDAO = new ProductDAO();

        // Initialize ComboBoxes
        statusComboBox.getItems().addAll("Pending", "Shipped", "Delivered", "Cancelled");
        statusComboBox.setValue("Pending");
        try {
            supplierComboBox.getItems().setAll(supplierDAO.getAllSuppliers1());
            productComboBox.getItems().setAll(productDAO.getAllProducts().stream()
                    .map(Product::getName)
                    .toList());
        } catch (SQLException e) {
            showAlert("Error", "Failed to load suppliers or products: " + e.getMessage());
        }

        // Initialize order items table
        colItemProduct.setCellValueFactory(new PropertyValueFactory<>("product"));
        colItemQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colItemUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colItemTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colItemActions.setCellFactory(param -> new TableCell<>() {
            private final Button deleteButton = new Button("Delete");

            {
                deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                deleteButton.setOnAction(e -> {
                    OrderItem item = getTableView().getItems().get(getIndex());
                    orderItemsList.remove(item);
                    updateTotalAmount();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteButton);
            }
        });
        orderItemsTableView.setItems(orderItemsList);

        // Initialize orders table
        colOrderId.setCellValueFactory(new PropertyValueFactory<>("commandeID"));
        colOrderSupplier.setCellValueFactory(new PropertyValueFactory<>("fournisseur"));
        colOrderDate.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
        colExpectedDelivery.setCellValueFactory(cellData -> {
            ExternalOrder order = cellData.getValue();
            OrderMetadata metadata = orderMetadata.get(order.getCommandeID());
            return new SimpleStringProperty(metadata != null ? metadata.expectedDeliveryDate : "");
        });
        colOrderStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colOrderTotal.setCellValueFactory(cellData -> {
            ExternalOrder order = cellData.getValue();
            OrderMetadata metadata = orderMetadata.get(order.getCommandeID());
            return new SimpleDoubleProperty(metadata != null ? metadata.totalAmount : 0.0).asObject();
        });
        colOrderActions.setCellFactory(param -> new TableCell<>() {
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Delete");
            private final HBox actions = new HBox(5, editButton, deleteButton);

            {
                editButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
                deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                editButton.setOnAction(e -> {
                    ExternalOrder order = getTableView().getItems().get(getIndex());
                    loadOrderForEdit(order);
                });
                deleteButton.setOnAction(e -> {
                    ExternalOrder order = getTableView().getItems().get(getIndex());
                    deleteOrder(order);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actions);
            }
        });
        ordersTableView.setItems(orderList);

        // Load initial data and set status
        try {
            orderList.setAll(orderDAO.getAllExternalOrders());
            updateOrderCountLabel();
        } catch (SQLException e) {
            showAlert("Error", "Failed to load orders: " + e.getMessage());
        }

        // Listen for changes in the order list to update count
        orderList.addListener((javafx.beans.Observable observable) -> updateOrderCountLabel());
    }

    private void updateOrderCountLabel() {
        if (orderCountLabel != null) {
            orderCountLabel.setText("Total Orders: " + orderList.size());
        }
    }

    private void updateOrderStatusLabel(String status) {
        if (orderStatusLabel != null) {
            orderStatusLabel.setText(status);
        }
    }

    private void updateTotalAmount() {
        double total = orderItemsList.stream()
                .mapToDouble(OrderItem::getTotal)
                .sum();
        totalAmountField.setText(String.format("%.2f", total));
    }

    @FXML
    private void addOrderItem(ActionEvent event) {
        String product = productComboBox.getValue();
        String quantityText = quantityField.getText().trim();
        String unitPriceText = unitPriceField.getText().trim();

        if (product == null || quantityText.isEmpty() || unitPriceText.isEmpty()) {
            showAlert("Error", "Please select a product and enter quantity and unit price.");
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityText);
            double unitPrice = Double.parseDouble(unitPriceText);
            if (quantity <= 0 || unitPrice <= 0) {
                showAlert("Error", "Quantity and unit price must be positive.");
                return;
            }
            orderItemsList.add(new OrderItem(product, quantity, unitPrice));
            productComboBox.getSelectionModel().clearSelection();
            quantityField.clear();
            unitPriceField.clear();
            updateTotalAmount();
            updateOrderStatusLabel("Item Added");
        } catch (NumberFormatException e) {
            showAlert("Error", "Quantity must be an integer and unit price must be a number.");
        }
    }

    @FXML
    private void saveOrder(ActionEvent event) {
        String supplier = supplierComboBox.getValue();
        LocalDate orderDate = orderDatePicker.getValue();
        LocalDate expectedDeliveryDate = expectedDeliveryDatePicker.getValue();
        String status = statusComboBox.getValue();
        String totalAmountText = totalAmountField.getText().trim();
        String notes = notesField.getText().trim();

        // Validate required fields
        if (supplier == null || orderDate == null || expectedDeliveryDate == null || status == null || orderItemsList.isEmpty()) {
            showAlert("Error", "Supplier, order date, expected delivery date, status, and at least one item are required.");
            return;
        }

        try {
            double totalAmount = Double.parseDouble(totalAmountText);
            for (OrderItem item : orderItemsList) {
                // Step 1: Retrieve the product from the database
                Product product = productDAO.getProductByName(item.getProduct());
                if (product == null) {
                    showAlert("Error", "Product not found: " + item.getProduct());
                    return;
                }

                // Step 2: Create the external order
                ExternalOrder order = new ExternalOrder(
                        0, // ID is auto-generated
                        supplier,
                        orderDate.format(dateFormatter),
                        status,
                        item.getProduct()
                );
                orderDAO.addExternalOrder(order);

                // Step 3: Increase the product quantity
                int currentQuantity = product.getQuantite();
                int orderedQuantity = item.getQuantity();
                int newQuantity = currentQuantity + orderedQuantity; // Increase quantity
                product.setQuantite(newQuantity);
                productDAO.updateProduct(product);

                // Store additional metadata (UI-only fields)
                orderMetadata.put(order.getCommandeID(), new OrderMetadata(
                        expectedDeliveryDate.format(dateFormatter),
                        notes,
                        totalAmount
                ));
            }

            // Refresh the order list and clear the form
            orderList.setAll(orderDAO.getAllExternalOrders());
            clearOrderFields(null);
            updateOrderStatusLabel("Order Saved");
            showAlert("Success", "Order saved successfully.");

        } catch (NumberFormatException e) {
            showAlert("Error", "Total amount must be a number.");
        } catch (SQLException e) {
            showAlert("Error", "Database error: " + e.getMessage());
        }
    }

    @FXML
    private void clearOrderFields(ActionEvent event) {
        orderIdField.clear();
        supplierComboBox.getSelectionModel().clearSelection();
        orderDatePicker.setValue(null);
        expectedDeliveryDatePicker.setValue(null);
        statusComboBox.getSelectionModel().clearSelection();
        totalAmountField.clear();
        notesField.clear();
        productComboBox.getSelectionModel().clearSelection();
        quantityField.clear();
        unitPriceField.clear();
        orderItemsList.clear();
        updateTotalAmount();
        updateOrderStatusLabel("Ready");
    }

    @FXML
    private void searchOrders(ActionEvent event) {
        String searchText = searchOrderField.getText().trim().toLowerCase();
        if (searchText.isEmpty()) {
            try {
                orderList.setAll(orderDAO.getAllExternalOrders());
            } catch (SQLException e) {
                showAlert("Error", "Error refreshing orders: " + e.getMessage());
            }
            return;
        }

        try {
            ObservableList<ExternalOrder> filteredList = FXCollections.observableArrayList();
            for (ExternalOrder order : orderDAO.getAllExternalOrders()) {
                if (String.valueOf(order.getCommandeID()).contains(searchText) ||
                        order.getFournisseur().toLowerCase().contains(searchText) ||
                        order.getOrderDate().toLowerCase().contains(searchText) ||
                        order.getStatus().toLowerCase().contains(searchText) ||
                        order.getProductN().toLowerCase().contains(searchText)) {
                    filteredList.add(order);
                }
            }
            orderList.setAll(filteredList);
            updateOrderStatusLabel("Search Completed");
        } catch (SQLException e) {
            showAlert("Error", "Error searching orders: " + e.getMessage());
        }
    }

    @FXML
    private void refreshOrderTable(ActionEvent event) {
        try {
            orderList.setAll(orderDAO.getAllExternalOrders());
            supplierComboBox.getItems().setAll(supplierDAO.getAllSuppliers1());
            productComboBox.getItems().setAll(productDAO.getAllProducts().stream()
                    .map(Product::getName)
                    .toList());
            ordersTableView.refresh();
            updateOrderStatusLabel("Table Refreshed");
            showAlert("Success", "Table refreshed.");
        } catch (SQLException e) {
            showAlert("Error", "Error refreshing table: " + e.getMessage());
        }
    }

    @FXML
    private void exportOrderData(ActionEvent event) {
        // Placeholder for export functionality
        showAlert("Info", "Export functionality not implemented yet.");
        updateOrderStatusLabel("Export Attempted");
    }

    private void loadOrderForEdit(ExternalOrder order) {
        orderIdField.setText(String.valueOf(order.getCommandeID()));
        supplierComboBox.setValue(order.getFournisseur());
        orderDatePicker.setValue(LocalDate.parse(order.getOrderDate(), dateFormatter));
        statusComboBox.setValue(order.getStatus());
        OrderMetadata metadata = orderMetadata.get(order.getCommandeID());
        if (metadata != null) {
            expectedDeliveryDatePicker.setValue(LocalDate.parse(metadata.expectedDeliveryDate, dateFormatter));
            notesField.setText(metadata.notes);
            totalAmountField.setText(String.format("%.2f", metadata.totalAmount));
        }
        orderItemsList.clear();
        try {
            Product product = productDAO.getProductByName(order.getProductN());
            if (product != null) {
                // For simplicity, assume unit price is retrieved or set to a default value
                orderItemsList.add(new OrderItem(order.getProductN(), 1, product.getPrix()));
            }
            updateTotalAmount();
        } catch (SQLException e) {
            showAlert("Error", "Error loading product: " + e.getMessage());
        }
    }

    private void deleteOrder(ExternalOrder order) {
        try {
            orderDAO.deleteExternalOrder(order.getCommandeID());
            orderMetadata.remove(order.getCommandeID());
            orderList.setAll(orderDAO.getAllExternalOrders());
            updateOrderStatusLabel("Order Deleted");
            showAlert("Success", "Order deleted: ID " + order.getCommandeID());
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