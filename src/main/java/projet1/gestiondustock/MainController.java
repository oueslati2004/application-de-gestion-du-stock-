package projet1.gestiondustock;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;

public class MainController implements Initializable {

    @FXML private TabPane mainTabPane;
    @FXML private BorderPane mainBorderPane;
    @FXML private Label statusLabel;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Set initial status
        setStatus("Application ready. Please select a module to start.", false);
    }

    @FXML
    private void handleProducts(ActionEvent event) {
        openTab("Products", "/xProduct.fxml");
    }

    @FXML
    private void handleLocations(ActionEvent event) {
        openTab("Locations", "/location.fxml");
    }

    @FXML
    private void handleSuppliers(ActionEvent event) {
        openTab("Suppliers", "/supplier.fxml");
    }

    @FXML
    private void handleServices(ActionEvent event) {
        openTab("Services", "/service.fxml");
    }

    @FXML
    private void handleExternalOrders(ActionEvent event) {
        openTab("External Orders", "/externalorder.fxml");
    }

    @FXML
    private void handleInternalOrders(ActionEvent event) {
        openTab("Internal Orders", "/internalorder.fxml");
    }

    @FXML
    private void handleInventory(ActionEvent event) {
        openTab("Inventory", "/inventaire.fxml");
    }

    @FXML
    private void handleReports(ActionEvent event) {
        openTab("Reports", "/com/isimm/stockmanagement/views/reports.fxml");
    }

    @FXML
    private void handleSettings(ActionEvent event) {
        openTab("Settings", "/com/isimm/stockmanagement/views/settings.fxml");
    }

    @FXML
    private void handleExit(ActionEvent event) {
        System.exit(0);
    }

    private void openTab(String title, String fxmlPath) {
        try {
            // Check if tab already exists
            for (Tab tab : mainTabPane.getTabs()) {
                if (tab.getText().equals(title)) {
                    mainTabPane.getSelectionModel().select(tab);
                    return;
                }
            }

            // Load the FXML and create a new tab
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Tab tab = new Tab(title);
            tab.setContent(root);
            tab.setClosable(true);

            mainTabPane.getTabs().add(tab);
            mainTabPane.getSelectionModel().select(tab);

            setStatus("Opened module: " + title, false);

        } catch (IOException e) {
            setStatus("Error loading module: " + title, true);
            e.printStackTrace();
        }
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setText(message);

        if (isError) {
            statusLabel.getStyleClass().remove("status-ok");
            statusLabel.getStyleClass().add("status-error");
        } else {
            statusLabel.getStyleClass().remove("status-error");
            statusLabel.getStyleClass().add("status-ok");
        }
    }
}