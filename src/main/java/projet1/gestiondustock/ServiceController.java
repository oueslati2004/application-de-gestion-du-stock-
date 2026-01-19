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

public class ServiceController implements Initializable {
    @FXML private TextField nameField;
    @FXML private TextField managerField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextArea descriptionArea;
    @FXML private TextField searchField;

    @FXML private TableView<Service> servicesTable;
    @FXML private TableColumn<Service, Integer> idColumn;
    @FXML private TableColumn<Service, String> nameColumn;
    @FXML private TableColumn<Service, String> managerColumn;
    @FXML private TableColumn<Service, String> phoneColumn;
    @FXML private TableColumn<Service, String> emailColumn;

    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;

    private ServiceDAO serviceDAO;
    private ObservableList<Service> servicesList;
    private Service selectedService;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        serviceDAO = new ServiceDAO();
        servicesList = FXCollections.observableArrayList();

        // Initialize table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        managerColumn.setCellValueFactory(new PropertyValueFactory<>("manager"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        // Load services
        loadServices();

        // Setup table selection listener
        servicesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedService = newSelection;
                populateFields(selectedService);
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
                loadServices();
            } else {
                searchServices(newValue);
            }
        });

        // Disable update and delete buttons initially
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    @FXML
    private void handleAddService(ActionEvent event) {
        if (validateFields()) {
            Service service = new Service();
            service.setName(nameField.getText());
            service.setManager(managerField.getText());
            service.setPhone(phoneField.getText());
            service.setEmail(emailField.getText());
            service.setDescription(descriptionArea.getText());

            if (serviceDAO.addService(service)) {
                AlertHelper.showInformation("Success", "Service added successfully!");
                clearFields();
                loadServices();
            } else {
                AlertHelper.showError("Error", "Failed to add service!");
            }
        }
    }

    @FXML
    private void handleUpdateService(ActionEvent event) {
        if (selectedService != null && validateFields()) {
            selectedService.setName(nameField.getText());
            selectedService.setManager(managerField.getText());
            selectedService.setPhone(phoneField.getText());
            selectedService.setEmail(emailField.getText());
            selectedService.setDescription(descriptionArea.getText());

            if (serviceDAO.updateService(selectedService)) {
                AlertHelper.showInformation("Success", "Service updated successfully!");
                clearFields();
                loadServices();
                updateButton.setDisable(true);
                deleteButton.setDisable(true);
            } else {
                AlertHelper.showError("Error", "Failed to update service!");
            }
        }
    }

    @FXML
    private void handleDeleteService(ActionEvent event) {
        if (selectedService != null) {
            Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
            confirmDialog.setTitle("Confirm Delete");
            confirmDialog.setHeaderText("Delete Service");
            confirmDialog.setContentText("Are you sure you want to delete this service?");

            confirmDialog.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    if (serviceDAO.deleteService(selectedService.getId())) {
                        AlertHelper.showInformation("Success", "Service deleted successfully!");
                        clearFields();
                        loadServices();
                        updateButton.setDisable(true);
                        deleteButton.setDisable(true);
                    } else {
                        AlertHelper.showError("Error", "Failed to delete service!");
                    }
                }
            });
        }
    }

    @FXML
    private void handleClearFields(ActionEvent event) {
        clearFields();
        servicesTable.getSelectionModel().clearSelection();
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private void loadServices() {
        servicesList.clear();
        servicesList.addAll(serviceDAO.getAllServices());
        servicesTable.setItems(servicesList);
    }

    private void searchServices(String searchTerm) {
        servicesList.clear();
        servicesList.addAll(serviceDAO.searchServices(searchTerm));
        servicesTable.setItems(servicesList);
    }

    private void populateFields(Service service) {
        nameField.setText(service.getName());
        managerField.setText(service.getManager());
        phoneField.setText(service.getPhone());
        emailField.setText(service.getEmail());
        descriptionArea.setText(service.getDescription());
    }

    private void clearFields() {
        nameField.clear();
        managerField.clear();
        phoneField.clear();
        emailField.clear();
        descriptionArea.clear();
        selectedService = null;
    }

    private boolean validateFields() {
        StringBuilder errorMessage = new StringBuilder();

        if (nameField.getText().isEmpty()) {
            errorMessage.append("Name is required.\n");
        }

        if (!phoneField.getText().isEmpty() && !ValidationHelper.isValidPhone(phoneField.getText())) {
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