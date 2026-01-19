package projet1.gestiondustock;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LocaleController {

    // FXML-injected components
    @FXML private TextField localeNameField;
    @FXML private TextField localeAddressField;
    @FXML private Button saveLocaleBtn;
    @FXML private Button clearLocaleBtn;
    @FXML private ComboBox<String> searchCriteriaCombo;
    @FXML private TextField searchLocaleField;
    @FXML private Button searchLocaleBtn;
    @FXML private Button clearSearchBtn;
    @FXML private Button refreshLocaleBtn;
    @FXML private Button exportLocaleBtn;
    @FXML private TableView<Locale> localeTableView;
    @FXML private TableColumn<Locale, String> colLocaleName;
    @FXML private TableColumn<Locale, String> colLocaleAddress;
    @FXML private TableColumn<Locale, Void> colLocaleActions;
    @FXML private Label localeStatusLabel;
    @FXML private Label localeCountLabel;

    private localeDAO localeDAO;
    private ObservableList<Locale> localeList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        // Initialize DAO
        localeDAO = new localeDAO(); // Updated: No dbUrl parameter

        // Initialize table columns
        colLocaleName.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colLocaleAddress.setCellValueFactory(new PropertyValueFactory<>("adresse"));

        // Set up Actions column with Edit/Delete buttons
        colLocaleActions.setCellFactory(param -> new TableCell<>() {
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Delete");
            private final HBox actions = new HBox(5, editButton, deleteButton);

            {
                editButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
                deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                editButton.setOnAction(e -> {
                    Locale locale = getTableView().getItems().get(getIndex());
                    loadLocaleForEdit(locale);
                });
                deleteButton.setOnAction(e -> {
                    Locale locale = getTableView().getItems().get(getIndex());
                    deleteLocale(locale);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actions);
            }
        });

        // Initialize ComboBox with search criteria
        searchCriteriaCombo.getItems().addAll("Name", "Address");
        searchCriteriaCombo.setValue("Name");

        // Load initial data
        try {
            localeList.setAll(localeDAO.getAllLocales());
            localeTableView.setItems(localeList);
            updateStatusBar();
        } catch (SQLException e) {
            localeStatusLabel.setText("Error loading locales: " + e.getMessage());
        }
    }

    @FXML
    private void saveLocale(ActionEvent event) {
        try {
            String name = localeNameField.getText().trim();
            String address = localeAddressField.getText().trim();

            if (name.isEmpty()) {
                localeStatusLabel.setText("Error: Name is required.");
                return;
            }

            Locale locale = new Locale(name, address);
            Locale existing = localeDAO.getLocaleByName(name);

            if (existing != null) {
                localeDAO.updateLocale(locale);
                localeStatusLabel.setText("Local updated successfully.");
            } else {
                localeDAO.addLocale(locale);
                localeStatusLabel.setText("Local added successfully.");
            }

            localeList.setAll(localeDAO.getAllLocales());
            clearLocaleFields(null);
            updateStatusBar();

        } catch (SQLException e) {
            localeStatusLabel.setText("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void clearLocaleFields(ActionEvent event) {
        localeNameField.clear();
        localeAddressField.clear();
        localeStatusLabel.setText("Ready");
    }

    @FXML
    private void searchLocales(ActionEvent event) {
        String searchText = searchLocaleField.getText().trim().toLowerCase();
        String criterion = searchCriteriaCombo.getValue();

        try {
            if (searchText.isEmpty()) {
                localeList.setAll(localeDAO.getAllLocales());
                localeStatusLabel.setText("Showing all locales.");
            } else {
                localeList.setAll(localeDAO.searchLocales(criterion, searchText));
                localeStatusLabel.setText("Showing " + localeList.size() + " matching locales.");
            }
        } catch (SQLException e) {
            localeStatusLabel.setText("Error searching locales: " + e.getMessage());
        }
    }

    @FXML
    private void clearSearch(ActionEvent event) {
        searchLocaleField.clear();
        try {
            localeList.setAll(localeDAO.getAllLocales());
            localeStatusLabel.setText("Showing all locales.");
        } catch (SQLException e) {
            localeStatusLabel.setText("Error loading locales: " + e.getMessage());
        }
    }

    @FXML
    private void refreshLocaleTable(ActionEvent event) {
        try {
            localeList.setAll(localeDAO.getAllLocales());
            localeTableView.refresh();
            localeStatusLabel.setText("Table refreshed.");
            updateStatusBar();
        } catch (SQLException e) {
            localeStatusLabel.setText("Error refreshing table: " + e.getMessage());
        }
    }

    @FXML
    private void exportLocaleData(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Locale Data");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fileChooser.showSaveDialog(localeTableView.getScene().getWindow());

        if (file != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write("Name,Address");
                writer.newLine();
                for (Locale locale : localeList) {
                    writer.write(String.format("%s,%s",
                            locale.getNom(),
                            locale.getAdresse()));
                    writer.newLine();
                }
                localeStatusLabel.setText("Data exported to " + file.getName());
            } catch (IOException e) {
                localeStatusLabel.setText("Error exporting data: " + e.getMessage());
            }
        }
    }

    private void loadLocaleForEdit(Locale locale) {
        localeNameField.setText(locale.getNom());
        localeAddressField.setText(locale.getAdresse());
        localeStatusLabel.setText("Editing locale: " + locale.getNom());
    }

    private void deleteLocale(Locale locale) {
        try {
            // Check if locale is referenced by products
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM produit WHERE localeN = ?")) {
                pstmt.setString(1, locale.getNom());
                ResultSet rs = pstmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    localeStatusLabel.setText("Cannot delete: Locale is used by products.");
                    return;
                }
            }
            localeDAO.deleteLocale(locale.getNom());
            localeList.setAll(localeDAO.getAllLocales());
            localeStatusLabel.setText("Locale deleted: " + locale.getNom());
            updateStatusBar();
        } catch (SQLException e) {
            localeStatusLabel.setText("Error deleting locale: " + e.getMessage());
        }
    }

    private void updateStatusBar() {
        localeCountLabel.setText("Total Locations: " + localeList.size());
    }
}