package projet1.gestiondustock;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;

public class ProductController {

    // FXML-injected components
    @FXML private TextField productIdField;
    @FXML private TextField productNameField;
    @FXML private TextField productDescriptionField;
    @FXML private TextField productCategoryField;
    @FXML private TextField productPriceField;
    @FXML private TextField productQuantityField;
    @FXML private TextField productUnitField;
    @FXML private ComboBox<String> localeCombo;
    @FXML private Button saveProductBtn;
    @FXML private Button clearProductBtn;
    @FXML private ComboBox<String> searchCriteriaCombo;
    @FXML private TextField searchProductField;
    @FXML private Button searchProductBtn;
    @FXML private Button clearSearchBtn;
    @FXML private Button refreshProductBtn;
    @FXML private Button exportProductBtn;
    @FXML private TableView<Product> productTableView;
    @FXML private TableColumn<Product, Integer> colProductId;
    @FXML private TableColumn<Product, String> colProductName;
    @FXML private TableColumn<Product, String> colProductDescription;
    @FXML private TableColumn<Product, String> colProductCategory;
    @FXML private TableColumn<Product, Double> colProductPrice;
    @FXML private TableColumn<Product, Integer> colProductQuantity;
    @FXML private TableColumn<Product, String> colProductUnit;
    @FXML private TableColumn<Product, String> colProductLocaleN;
    @FXML private TableColumn<Product, Void> colProductActions;
    @FXML private Label productStatusLabel;
    @FXML private Label productCountLabel;
    @FXML private Label inStockLabel;
    @FXML private Label totalValueLabel;

    private ProductDAO productDAO;
    private localeDAO localeDAO;
    private ObservableList<Product> productList = FXCollections.observableArrayList();
    private DecimalFormat currencyFormat = new DecimalFormat("$#,##0.00");

    @FXML
    private void initialize() {
        // Initialize DAOs
        productDAO = new ProductDAO();
        localeDAO = new localeDAO();

        // Initialize table columns
        colProductId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProductName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colProductDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colProductCategory.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colProductPrice.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colProductQuantity.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colProductUnit.setCellValueFactory(new PropertyValueFactory<>("unite"));
        colProductLocaleN.setCellValueFactory(new PropertyValueFactory<>("localeN"));

        // Set up Actions column with Edit/Delete buttons
        colProductActions.setCellFactory(param -> new TableCell<>() {
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Delete");
            private final HBox actions = new HBox(5, editButton, deleteButton);

            {
                editButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
                deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                editButton.setOnAction(e -> {
                    Product product = getTableView().getItems().get(getIndex());
                    loadProductForEdit(product);
                });
                deleteButton.setOnAction(e -> {
                    Product product = getTableView().getItems().get(getIndex());
                    deleteProduct(product);
                });
            }



            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actions);
            }
        });

        // Initialize ComboBoxes
        searchCriteriaCombo.getItems().addAll("ID", "Name", "Category");
        searchCriteriaCombo.setValue("Name");
        try {
            localeCombo.getItems().setAll(localeDAO.getAllLocales().stream()
                    .map(Locale::getNom)
                    .toList());
        } catch (SQLException e) {
            productStatusLabel.setText("Error loading locales: " + e.getMessage());
        }

        // Load initial data
        try {
            productList.setAll(productDAO.getAllProducts());
            productTableView.setItems(productList);
            updateStatusBar();
        } catch (SQLException e) {
            productStatusLabel.setText("Error loading products: " + e.getMessage());
        }
    }

    @FXML
    private void saveProduct(ActionEvent event) {
        try {
            String idText = productIdField.getText().trim();
            String name = productNameField.getText().trim();
            String description = productDescriptionField.getText().trim();
            String category = productCategoryField.getText().trim();
            String priceText = productPriceField.getText().trim();
            String quantityText = productQuantityField.getText().trim();
            String unit = productUnitField.getText().trim();
            String localeN = localeCombo.getValue();

            if (idText.isEmpty() || name.isEmpty() || category.isEmpty() || priceText.isEmpty() || quantityText.isEmpty() || localeN == null) {
                productStatusLabel.setText("Error: All fields except description and unit are required.");
                return;
            }

            int id = Integer.parseInt(idText);
            double price = Double.parseDouble(priceText);
            int quantity = Integer.parseInt(quantityText);

            if (price < 0 || quantity < 0) {
                productStatusLabel.setText("Error: Price and quantity must be non-negative.");
                return;
            }

            Product product = new Product(id, name, description, category, price, quantity, unit, localeN);
            Product existing = productDAO.getProductById(id);

            if (existing != null) {
                productDAO.updateProduct(product);
                productStatusLabel.setText("Product updated successfully.");
            } else {
                productDAO.addProduct(product);
                productStatusLabel.setText("Product added successfully.");
            }

            productList.setAll(productDAO.getAllProducts());
            clearProductFields(null);
            updateStatusBar();

        } catch (NumberFormatException e) {
            productStatusLabel.setText("Error: ID, price, and quantity must be numeric.");
        } catch (SQLException e) {
            productStatusLabel.setText("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void clearProductFields(ActionEvent event) {
        productIdField.clear();
        productNameField.clear();
        productDescriptionField.clear();
        productCategoryField.clear();
        productPriceField.clear();
        productQuantityField.clear();
        productUnitField.clear();
        localeCombo.getSelectionModel().clearSelection();
        productStatusLabel.setText("Ready");
    }

    @FXML
    private void searchProducts(ActionEvent event) {
        String searchText = searchProductField.getText().trim();
        String criterion = searchCriteriaCombo.getValue();

        try {
            if (searchText.isEmpty()) {
                productList.setAll(productDAO.getAllProducts());
                productStatusLabel.setText("Showing all products.");
            } else {
                productList.setAll(productDAO.searchProducts(criterion, searchText));
                productStatusLabel.setText("Showing " + productList.size() + " matching products.");
            }
        } catch (SQLException e) {
            productStatusLabel.setText("Error searching products: " + e.getMessage());
        }
    }

    @FXML
    private void clearSearch(ActionEvent event) {
        searchProductField.clear();
        try {
            productList.setAll(productDAO.getAllProducts());
            productStatusLabel.setText("Showing all products.");
        } catch (SQLException e) {
            productStatusLabel.setText("Error loading products: " + e.getMessage());
        }
    }

    @FXML
    private void refreshProductTable(ActionEvent event) {
        try {
            productList.setAll(productDAO.getAllProducts());
            localeCombo.getItems().setAll(localeDAO.getAllLocales().stream()
                    .map(Locale::getNom)
                    .toList());
            productTableView.refresh();
            productStatusLabel.setText("Table refreshed.");
            updateStatusBar();
        } catch (SQLException e) {
            productStatusLabel.setText("Error refreshing table: " + e.getMessage());
        }
    }

    @FXML
    private void exportProductData1(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Product Data");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fileChooser.showSaveDialog(productTableView.getScene().getWindow());

        if (file != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write("ID,Name,Description,Category,Price,Quantity,Unit,Location");
                writer.newLine();
                for (Product product : productList) {
                    writer.write(String.format("%d,%s,%s,%s,%.2f,%d,%s,%s",
                            product.getId(),
                            product.getName(),
                            product.getDescription(),
                            product.getCategorie(),
                            product.getPrix(),
                            product.getQuantite(),
                            product.getUnite(),
                            product.getLocaleN()));
                    writer.newLine();
                }
                productStatusLabel.setText("Data exported to " + file.getName());
            } catch (IOException e) {
                productStatusLabel.setText("Error exporting data: " + e.getMessage());
            }
        }
    }

    private void loadProductForEdit(Product product) {
        productIdField.setText(String.valueOf(product.getId()));
        productNameField.setText(product.getName());
        productDescriptionField.setText(product.getDescription());
        productCategoryField.setText(product.getCategorie());
        productPriceField.setText(String.valueOf(product.getPrix()));
        productQuantityField.setText(String.valueOf(product.getQuantite()));
        productUnitField.setText(product.getUnite());
        localeCombo.setValue(product.getLocaleN());
        productStatusLabel.setText("Editing product: " + product.getName());
    }

    private void deleteProduct(Product product) {
        try {
            productDAO.deleteProduct(product.getId());
            productList.setAll(productDAO.getAllProducts());
            productStatusLabel.setText("Product deleted: " + product.getName());
            updateStatusBar();
        } catch (SQLException e) {
            productStatusLabel.setText("Error deleting product: " + e.getMessage());
        }
    }

    private void updateStatusBar() {
        try {
            int totalProducts = productList.size();
            double[] summary = productDAO.getStockSummary();
            int totalInStock = (int) summary[0];
            double totalValue = summary[1];

            productCountLabel.setText("Total Products: " + totalProducts);
            inStockLabel.setText("In Stock: " + totalInStock);
            totalValueLabel.setText("Total Value: " + currencyFormat.format(totalValue));
        } catch (SQLException e) {
            productStatusLabel.setText("Error updating status: " + e.getMessage());
        }
    }
    public void exportProductData(ActionEvent event) {
        try {
            // Création du sélecteur de fichier
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Exporter les données");

            // Configuration des extensions
            FileChooser.ExtensionFilter csvFilter =
                    new FileChooser.ExtensionFilter("Fichiers CSV (*.csv)", "*.csv");
            FileChooser.ExtensionFilter excelFilter =
                    new FileChooser.ExtensionFilter("Fichiers Excel (*.xlsx)", "*.xlsx");
            fileChooser.getExtensionFilters().addAll(csvFilter, excelFilter);

            // Nom de fichier par défaut avec date
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String defaultFileName = "produits_export_" + dateFormat.format(new Date(2025,05,9));
            fileChooser.setInitialFileName(defaultFileName);

            // Affiche la boîte de dialogue de sauvegarde
            Stage stage = (Stage) productTableView.getScene().getWindow();
            File file = fileChooser.showSaveDialog(stage);

            if (file != null) {
                String extension = getFileExtension(file.getName());

                // Récupération des données à exporter
                List<Product> productsToExport = productTableView.getItems();

                if (productsToExport.isEmpty()) {
                    showAlert(Alert.AlertType.WARNING, "Aucune donnée",
                            "Aucune donnée à exporter",
                            "Le tableau ne contient aucune donnée à exporter.");
                    return;
                }

                boolean success = false;

                // Export selon l'extension choisie
                if ("csv".equalsIgnoreCase(extension)) {
                    success = exportToCSV(productsToExport, file);
                } else if ("xlsx".equalsIgnoreCase(extension)) {
                    success = exportToExcel(productsToExport, file);
                }

                // Affichage du résultat
                if (success) {
                    productStatusLabel.setText("Exportation réussie vers " + file.getName());
                    showAlert(Alert.AlertType.INFORMATION, "Exportation réussie",
                            "Les données ont été exportées",
                            "Les données ont été exportées avec succès vers " + file.getAbsolutePath());
                } else {
                    productStatusLabel.setText("Échec de l'exportation");
                }
            }
        } catch (Exception e) {
            productStatusLabel.setText("Erreur lors de l'exportation: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Erreur d'exportation",
                    "Impossible d'exporter les données",
                    "Une erreur s'est produite: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private boolean exportToCSV(List<Product> products, File file) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {

            // En-tête CSV avec BOM UTF-8 pour meilleure compatibilité Excel
            writer.write('\ufeff');
            writer.write("ID;Nom;Description;Catégorie;Prix;Quantité;Unité;Emplacement\n");

            // Données des produits
            for (Product product : products) {
                StringBuilder line = new StringBuilder();
                line.append(product.getId()).append(";");
                line.append(escapeCsvField(product.getName())).append(";");
                line.append(escapeCsvField(product.getDescription())).append(";");
                line.append(escapeCsvField(product.getCategorie())).append(";");
                line.append(product.getPrix()).append(";");
                line.append(product.getQuantite()).append(";");
                line.append(escapeCsvField(product.getUnite())).append(";");
                line.append(escapeCsvField(product.getLocaleN())).append("\n");

                writer.write(line.toString());
            }

            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    private boolean exportToExcel(List<Product> products, File file) {
        try {
            // Création du classeur et de la feuille
            org.apache.poi.ss.usermodel.Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("Produits");

            // Style pour l'en-tête
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            org.apache.poi.ss.usermodel.CellStyle headerCellStyle = workbook.createCellStyle();
            headerCellStyle.setFont(headerFont);

            // Création de l'en-tête
            String[] columns = {"ID", "Nom", "Description", "Catégorie", "Prix", "Quantité", "Unité", "Emplacement"};
            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);

            for (int i = 0; i < columns.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerCellStyle);
            }

            // Remplissage des données
            int rowNum = 1;
            for (Product product : products) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(product.getId());
                row.createCell(1).setCellValue(product.getName());
                row.createCell(2).setCellValue(product.getDescription());
                row.createCell(3).setCellValue(product.getCategorie());
                row.createCell(4).setCellValue(product.getPrix());
                row.createCell(5).setCellValue(product.getQuantite());
                row.createCell(6).setCellValue(product.getUnite());
                row.createCell(7).setCellValue(product.getLocaleN());
            }

            // Ajustement automatique de la largeur des colonnes
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Écriture du fichier
            try (FileOutputStream fileOut = new FileOutputStream(file)) {
                workbook.write(fileOut);
            }

            workbook.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    private String escapeCsvField(String field) {
        if (field == null) {
            return "";
        }

        // Si le champ contient des caractères spéciaux, l'entourer de guillemets
        if (field.contains(";") || field.contains("\"") || field.contains("\n")) {
            // Doubler les guillemets si présents
            String escapedField = field.replace("\"", "\"\"");
            return "\"" + escapedField + "\"";
        }

        return field;
    }
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

}