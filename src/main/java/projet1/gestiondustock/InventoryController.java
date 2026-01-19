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

import java.sql.SQLException;

public class InventoryController {

    // FXML-injected components for Suppliers
    @FXML private TableView<Supplier> suppliersTable;
    @FXML private TableColumn<Supplier, String> supplierNameColumn;
    @FXML private TableColumn<Supplier, String> supplierContactColumn;
    @FXML private Button refreshSuppliersBtn;

    // FXML-injected components for Locations
    @FXML private TableView<Locale> locationsTable;
    @FXML private TableColumn<Locale, String> locationNameColumn;
    @FXML private TableColumn<Locale, String> locationAddressColumn;
    @FXML private Button refreshLocationsBtn;

    // FXML-injected components for Products
    @FXML private TableView<Product> productsTable;
    @FXML private TableColumn<Product, Integer> productIdColumn;
    @FXML private TableColumn<Product, String> productNameColumn;
    @FXML private TableColumn<Product, String> productDescriptionColumn;
    @FXML private TableColumn<Product, String> productCategoryColumn;
    @FXML private TableColumn<Product, Double> productPriceColumn;
    @FXML private TableColumn<Product, Integer> productQuantityColumn;
    @FXML private TableColumn<Product, String> productUnitColumn;
    @FXML private TableColumn<Product, String> productLocationColumn;
    @FXML private Button refreshProductsBtn;

    // FXML-injected components for External Orders
    @FXML private TableView<ExternalOrder> externalOrdersTable;
    @FXML private TableColumn<ExternalOrder, Integer> extOrderIdColumn;
    @FXML private TableColumn<ExternalOrder, String> extOrderSupplierColumn;
    @FXML private TableColumn<ExternalOrder, String> extOrderDateColumn;
    @FXML private TableColumn<ExternalOrder, String> extOrderExpectedDeliveryColumn;
    @FXML private TableColumn<ExternalOrder, String> extOrderStatusColumn;
    @FXML private TableColumn<ExternalOrder, String> extOrderProductColumn;
    @FXML private TableColumn<ExternalOrder, Double> extOrderTotalColumn;
    @FXML private Button refreshExternalOrdersBtn;

    // FXML-injected components for Internal Orders
    @FXML private TableView<InternalOrder> internalOrdersTable;
    @FXML private TableColumn<InternalOrder, Integer> intOrderIdColumn;
    @FXML private TableColumn<InternalOrder, String> intOrderLocationColumn;
    @FXML private TableColumn<InternalOrder, String> intOrderRequestedByColumn;
    @FXML private TableColumn<InternalOrder, String> intOrderDateRequestedColumn;
    @FXML private TableColumn<InternalOrder, String> intOrderDateRequiredColumn;
    @FXML private TableColumn<InternalOrder, String> intOrderStatusColumn;
    @FXML private TableColumn<InternalOrder, String> intOrderPriorityColumn;
    @FXML private TableColumn<InternalOrder, String> intOrderProductColumn;
    @FXML private Button refreshInternalOrdersBtn;

    @FXML private Label statusLabel;

    private SupplierDAO supplierDAO;
    private localeDAO localeDAO;
    private ProductDAO productDAO;
    private ExternalOrderDAO externalOrderDAO;
    private InternalOrderDAO internalOrderDAO;
    private ObservableList<Supplier> supplierList = FXCollections.observableArrayList();
    private ObservableList<Locale> locationList = FXCollections.observableArrayList();
    private ObservableList<Product> productList = FXCollections.observableArrayList();
    private ObservableList<ExternalOrder> externalOrderList = FXCollections.observableArrayList();
    private ObservableList<InternalOrder> internalOrderList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        // Initialize DAOs
        supplierDAO = new SupplierDAO();
        localeDAO = new localeDAO();
        productDAO = new ProductDAO();
        externalOrderDAO = new ExternalOrderDAO();
        internalOrderDAO = new InternalOrderDAO();

        // Initialize Suppliers Table
        supplierNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        supplierContactColumn.setCellValueFactory(new PropertyValueFactory<>("contact"));
        suppliersTable.setItems(supplierList);
        supplierNameColumn.prefWidthProperty().bind(suppliersTable.widthProperty().multiply(0.5));
        supplierContactColumn.prefWidthProperty().bind(suppliersTable.widthProperty().multiply(0.5));

        // Initialize Locations Table
        locationNameColumn.setCellValueFactory(new PropertyValueFactory<>("nom"));
        locationAddressColumn.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        locationsTable.setItems(locationList);
        locationNameColumn.prefWidthProperty().bind(locationsTable.widthProperty().multiply(0.5));
        locationAddressColumn.prefWidthProperty().bind(locationsTable.widthProperty().multiply(0.5));

        // Initialize Products Table
        productIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        productNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        productDescriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        productCategoryColumn.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        productPriceColumn.setCellValueFactory(new PropertyValueFactory<>("prix"));
        productQuantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        productUnitColumn.setCellValueFactory(new PropertyValueFactory<>("unite"));
        productLocationColumn.setCellValueFactory(new PropertyValueFactory<>("localeN"));
        productsTable.setItems(productList);
        productIdColumn.prefWidthProperty().bind(productsTable.widthProperty().multiply(0.1));
        productNameColumn.prefWidthProperty().bind(productsTable.widthProperty().multiply(0.15));
        productDescriptionColumn.prefWidthProperty().bind(productsTable.widthProperty().multiply(0.15));
        productCategoryColumn.prefWidthProperty().bind(productsTable.widthProperty().multiply(0.1));
        productPriceColumn.prefWidthProperty().bind(productsTable.widthProperty().multiply(0.1));
        productQuantityColumn.prefWidthProperty().bind(productsTable.widthProperty().multiply(0.1));
        productUnitColumn.prefWidthProperty().bind(productsTable.widthProperty().multiply(0.1));
        productLocationColumn.prefWidthProperty().bind(productsTable.widthProperty().multiply(0.15));

        // Initialize External Orders Table
        extOrderIdColumn.setCellValueFactory(new PropertyValueFactory<>("commandeID"));
        extOrderSupplierColumn.setCellValueFactory(new PropertyValueFactory<>("fournisseur"));
        extOrderDateColumn.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
        extOrderExpectedDeliveryColumn.setCellValueFactory(cellData -> new SimpleStringProperty("N/A")); // Metadata not available
        extOrderStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        extOrderProductColumn.setCellValueFactory(new PropertyValueFactory<>("productN"));
        extOrderTotalColumn.setCellValueFactory(cellData -> new SimpleDoubleProperty(0.0).asObject()); // Metadata not available
        externalOrdersTable.setItems(externalOrderList);
        extOrderIdColumn.prefWidthProperty().bind(externalOrdersTable.widthProperty().multiply(0.1));
        extOrderSupplierColumn.prefWidthProperty().bind(externalOrdersTable.widthProperty().multiply(0.15));
        extOrderDateColumn.prefWidthProperty().bind(externalOrdersTable.widthProperty().multiply(0.15));
        extOrderExpectedDeliveryColumn.prefWidthProperty().bind(externalOrdersTable.widthProperty().multiply(0.15));
        extOrderStatusColumn.prefWidthProperty().bind(externalOrdersTable.widthProperty().multiply(0.15));
        extOrderProductColumn.prefWidthProperty().bind(externalOrdersTable.widthProperty().multiply(0.15));
        extOrderTotalColumn.prefWidthProperty().bind(externalOrdersTable.widthProperty().multiply(0.15));

        // Initialize Internal Orders Table
        intOrderIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        intOrderLocationColumn.setCellValueFactory(new PropertyValueFactory<>("localnom"));
        intOrderRequestedByColumn.setCellValueFactory(cellData -> new SimpleStringProperty("N/A")); // Metadata not available
        intOrderDateRequestedColumn.setCellValueFactory(cellData -> new SimpleStringProperty("N/A")); // Metadata not available
        intOrderDateRequiredColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        intOrderStatusColumn.setCellValueFactory(cellData -> new SimpleStringProperty("N/A")); // Metadata not available
        intOrderPriorityColumn.setCellValueFactory(cellData -> new SimpleStringProperty("N/A")); // Metadata not available
        intOrderProductColumn.setCellValueFactory(new PropertyValueFactory<>("orderItem"));
        internalOrdersTable.setItems(internalOrderList);
        intOrderIdColumn.prefWidthProperty().bind(internalOrdersTable.widthProperty().multiply(0.1));
        intOrderLocationColumn.prefWidthProperty().bind(internalOrdersTable.widthProperty().multiply(0.15));
        intOrderRequestedByColumn.prefWidthProperty().bind(internalOrdersTable.widthProperty().multiply(0.15));
        intOrderDateRequestedColumn.prefWidthProperty().bind(internalOrdersTable.widthProperty().multiply(0.15));
        intOrderDateRequiredColumn.prefWidthProperty().bind(internalOrdersTable.widthProperty().multiply(0.15));
        intOrderStatusColumn.prefWidthProperty().bind(internalOrdersTable.widthProperty().multiply(0.1));
        intOrderPriorityColumn.prefWidthProperty().bind(internalOrdersTable.widthProperty().multiply(0.1));
        intOrderProductColumn.prefWidthProperty().bind(internalOrdersTable.widthProperty().multiply(0.15));

        // Load initial data
        refreshAllData();
    }

    private void refreshAllData() {
        try {
            supplierList.setAll(supplierDAO.getAllSuppliers());
            locationList.setAll(localeDAO.getAllLocales());
            productList.setAll(productDAO.getAllProducts());
            externalOrderList.setAll(externalOrderDAO.getAllExternalOrders());
            internalOrderList.setAll(internalOrderDAO.getAllInternalOrders());
            updateStatusLabel("Data Loaded");
        } catch (SQLException e) {
            showAlert("Error", "Failed to load data: " + e.getMessage());
        }
    }

    @FXML
    private void refreshSuppliers(ActionEvent event) {
        try {
            supplierList.setAll(supplierDAO.getAllSuppliers2());
            updateStatusLabel("Suppliers Refreshed");
        } catch (SQLException e) {
            showAlert("Error", "Failed to refresh suppliers: " + e.getMessage());
        }
    }

    @FXML
    private void refreshLocations(ActionEvent event) {
        try {
            locationList.setAll(localeDAO.getAllLocales());
            updateStatusLabel("Locations Refreshed");
        } catch (SQLException e) {
            showAlert("Error", "Failed to refresh locations: " + e.getMessage());
        }
    }

    @FXML
    private void refreshProducts(ActionEvent event) {
        try {
            productList.setAll(productDAO.getAllProducts());
            updateStatusLabel("Products Refreshed");
        } catch (SQLException e) {
            showAlert("Error", "Failed to refresh products: " + e.getMessage());
        }
    }

    @FXML
    private void refreshExternalOrders(ActionEvent event) {
        try {
            externalOrderList.setAll(externalOrderDAO.getAllExternalOrders());
            updateStatusLabel("External Orders Refreshed");
        } catch (SQLException e) {
            showAlert("Error", "Failed to refresh external orders: " + e.getMessage());
        }
    }

    @FXML
    private void refreshInternalOrders(ActionEvent event) {
        try {
            internalOrderList.setAll(internalOrderDAO.getAllInternalOrders());
            updateStatusLabel("Internal Orders Refreshed");
        } catch (SQLException e) {
            showAlert("Error", "Failed to refresh internal orders: " + e.getMessage());
        }
    }

    private void updateStatusLabel(String status) {
        if (statusLabel != null) {
            statusLabel.setText(status);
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