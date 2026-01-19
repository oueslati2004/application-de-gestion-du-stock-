package projet1.gestiondustock;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;


import java.net.URL;
import java.util.ResourceBundle;

public class SupplierController implements Initializable {
    @FXML private TextField nameField;
    @FXML private TextField addressField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField contactPersonField;
    @FXML private TextField searchField;

    @FXML private TableView<Supplier> suppliersTable;
    @FXML private TableColumn<Supplier, Integer> idColumn;
    @FXML private TableColumn<Supplier, String> nameColumn;
    @FXML private TableColumn<Supplier, String> addressColumn;
    @FXML private TableColumn<Supplier, String> phoneColumn;
    @FXML private TableColumn<Supplier, String> emailColumn;
    @FXML private TableColumn<Supplier, String> contactPersonColumn;

    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;

    private SupplierDAO supplierDAO;
    private ObservableList<Supplier> suppliersList;
    private Supplier selectedSupplier;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        supplierDAO = new SupplierDAO();
        suppliersList = FXCollections.observableArrayList();

        // Initialize table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        contactPersonColumn.setCellValueFactory(new PropertyValueFactory<>("contactPerson"));

        // Load suppliers
        loadSuppliers();

        // Setup table selection listener
        suppliersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedSupplier = newSelection;
                populateFields(selectedSupplier);
                updateButton.setDisable(false);
                deleteButton.setDisable(false);
            } else {
                clearFields();
                updateButton.setDisable(true);
                deleteButton.setDisable(true);
            }
        });

        // Setup search field listener
        searchField.textProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                loadSuppliers();
            } else {
                searchSuppliers(newValue);
            }
        });

        // Disable update and delete buttons initially
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    @FXML
    private void handleAddSupplier(ActionEvent event) {
        if (validateFields()) {
            Supplier supplier = new Supplier();
            supplier.setName(nameField.getText());
            supplier.setAddress(addressField.getText());
            supplier.setPhone(phoneField.getText());
            supplier.setEmail(emailField.getText());
            supplier.setContactPerson(contactPersonField.getText());

            if (supplierDAO.addSupplier(supplier)) {
                AlertHelper.showInformation("Success", "Supplier added successfully!");
                clearFields();
                loadSuppliers();
            } else {
                AlertHelper.showError("Error", "Failed to add supplier!");
            }
        }
    }

    @FXML
    private void handleUpdateSupplier(ActionEvent event) {
        if (selectedSupplier != null && validateFields()) {
            selectedSupplier.setName(nameField.getText());
            selectedSupplier.setAddress(addressField.getText());
            selectedSupplier.setPhone(phoneField.getText());
            selectedSupplier.setEmail(emailField.getText());
            selectedSupplier.setContactPerson(contactPersonField.getText());

            if (supplierDAO.updateSupplier(selectedSupplier)) {
                AlertHelper.showInformation("Success", "Supplier updated successfully!");
                clearFields();
                loadSuppliers();
                updateButton.setDisable(true);
                deleteButton.setDisable(true);
            } else {
                AlertHelper.showError("Error", "Failed to update supplier!");
            }
        }
    }

    @FXML
    private void handleDeleteSupplier(ActionEvent event) {
        if (selectedSupplier != null) {
            Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
            confirmDialog.setTitle("Confirm Delete");
            confirmDialog.setHeaderText("Delete Supplier");
            confirmDialog.setContentText("Are you sure you want to delete this supplier?");

            confirmDialog.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    if (supplierDAO.deleteSupplier(selectedSupplier.getId())) {
                        AlertHelper.showInformation("Success", "Supplier deleted successfully!");
                        clearFields();
                        loadSuppliers();
                        updateButton.setDisable(true);
                        deleteButton.setDisable(true);
                    } else {
                        AlertHelper.showError("Error", "Failed to delete supplier!");
                    }
                }
            });
        }
    }

    @FXML
    private void handleClearFields(ActionEvent event) {
        clearFields();
        suppliersTable.getSelectionModel().clearSelection();
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private void loadSuppliers() {
        suppliersList.clear();
        suppliersList.addAll(supplierDAO.getAllSuppliers());
        suppliersTable.setItems(suppliersList);
    }

    private void searchSuppliers(String searchTerm) {
        suppliersList.clear();
        suppliersList.addAll(supplierDAO.searchSuppliers(searchTerm));
        suppliersTable.setItems(suppliersList);
    }

    private void populateFields(Supplier supplier) {
        nameField.setText(supplier.getName());
        addressField.setText(supplier.getAddress());
        phoneField.setText(supplier.getPhone());
        emailField.setText(supplier.getEmail());
        contactPersonField.setText(supplier.getContactPerson());
    }

    private void clearFields() {
        nameField.clear();
        addressField.clear();
        phoneField.clear();
        emailField.clear();
        contactPersonField.clear();
        selectedSupplier = null;
    }

    private boolean validateFields() {
        StringBuilder errorMessage = new StringBuilder();

        if (nameField.getText().isEmpty()) {
            errorMessage.append("Name is required.\n");
        }

        if (phoneField.getText().isEmpty()) {
            errorMessage.append("Phone is required.\n");
        } else if (!ValidationHelper.isValidPhone(phoneField.getText())) {
            errorMessage.append("Please enter a valid phone number.\n");
        }

        if (!emailField.getText().isEmpty() && !ValidationHelper.isValidEmail(emailField.getText())) {
            errorMessage.append("Please enter a valid email address.\n");
        }

        if (errorMessage.length() > 0) {
            AlertHelper.showError("Validation Error", errorMessage.toString());
            return false;
        }

        return true;
    }
}