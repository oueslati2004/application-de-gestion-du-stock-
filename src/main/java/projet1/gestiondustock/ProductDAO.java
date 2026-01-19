package projet1.gestiondustock;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ProductDAO {
    private static final Logger LOGGER = Logger.getLogger(ProductDAO.class.getName());

    public ProductDAO() {
        initializeDatabase();
    }

    private void initializeDatabase() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            // Database is managed by DatabaseConnection
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error initializing database: " + e.getMessage(), e);
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    // Add a new product
    public void addProduct(Product product) throws SQLException {
        String sql = "INSERT INTO produit (id, name, description, categorie, prix, quantite, unite, localeN) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, product.getId());
            pstmt.setString(2, product.getName());
            pstmt.setString(3, product.getDescription());
            pstmt.setString(4, product.getCategorie());
            pstmt.setDouble(5, product.getPrix());
            pstmt.setInt(6, product.getQuantite());
            pstmt.setString(7, product.getUnite());
            pstmt.setString(8, product.getLocaleN());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding product: " + e.getMessage(), e);
            throw e;
        }
    }

    // Update an existing product
    public void updateProduct(Product product) throws SQLException {
        String sql = "UPDATE produit SET name = ?, description = ?, categorie = ?, prix = ?, quantite = ?, unite = ?, localeN = ? " +
                "WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, product.getName());
            pstmt.setString(2, product.getDescription());
            pstmt.setString(3, product.getCategorie());
            pstmt.setDouble(4, product.getPrix());
            pstmt.setInt(5, product.getQuantite());
            pstmt.setString(6, product.getUnite());
            pstmt.setString(7, product.getLocaleN());
            pstmt.setInt(8, product.getId());
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No product found with ID: " + product.getId());
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating product: " + e.getMessage(), e);
            throw e;
        }
    }

    // Delete a product by ID
    public void deleteProduct(int id) throws SQLException {
        String sql = "DELETE FROM produit WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No product found with ID: " + id);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting product: " + e.getMessage(), e);
            throw e;
        }
    }

    // Retrieve a product by ID
    public Product getProductById(int id) throws SQLException {
        String sql = "SELECT * FROM produit WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("categorie"),
                        rs.getDouble("prix"),
                        rs.getInt("quantite"),
                        rs.getString("unite"),
                        rs.getString("localeN")
                );
            }
            return null;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving product: " + e.getMessage(), e);
            throw e;
        }
    }

    // Retrieve all products
    public ObservableList<Product> getAllProducts() throws SQLException {
        ObservableList<Product> products = FXCollections.observableArrayList();
        String sql = "SELECT * FROM produit";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                products.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("categorie"),
                        rs.getDouble("prix"),
                        rs.getInt("quantite"),
                        rs.getString("unite"),
                        rs.getString("localeN")
                ));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all products: " + e.getMessage(), e);
            throw e;
        }
        return products;
    }

    // Search products by criteria (ID, name, or category)
    public ObservableList<Product> searchProducts(String criterion, String searchText) throws SQLException {
        ObservableList<Product> products = FXCollections.observableArrayList();
        String sql;
        switch (criterion.toLowerCase()) {
            case "id":
                sql = "SELECT * FROM produit WHERE id = ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, Integer.parseInt(searchText));
                    ResultSet rs = pstmt.executeQuery();
                    if (rs.next()) {
                        products.add(new Product(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("description"),
                                rs.getString("categorie"),
                                rs.getDouble("prix"),
                                rs.getInt("quantite"),
                                rs.getString("unite"),
                                rs.getString("localeN")
                        ));
                    }
                }
                break;
            case "name":
                sql = "SELECT * FROM produit WHERE name LIKE ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, "%" + searchText + "%");
                    ResultSet rs = pstmt.executeQuery();
                    while (rs.next()) {
                        products.add(new Product(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("description"),
                                rs.getString("categorie"),
                                rs.getDouble("prix"),
                                rs.getInt("quantite"),
                                rs.getString("unite"),
                                rs.getString("localeN")
                        ));
                    }
                }
                break;
            case "category":
                sql = "SELECT * FROM produit WHERE categorie LIKE ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, "%" + searchText + "%");
                    ResultSet rs = pstmt.executeQuery();
                    while (rs.next()) {
                        products.add(new Product(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("description"),
                                rs.getString("categorie"),
                                rs.getDouble("prix"),
                                rs.getInt("quantite"),
                                rs.getString("unite"),
                                rs.getString("localeN")
                        ));
                    }
                }
                break;
            default:
                throw new IllegalArgumentException("Invalid search criterion: " + criterion);
        }
        return products;
    }

    // Get total stock quantity and value
    public double[] getStockSummary() throws SQLException {
        double[] summary = new double[2]; // [totalQuantity, totalValue]
        String sql = "SELECT SUM(quantite) AS totalQty, SUM(prix * quantite) AS totalVal FROM produit";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                summary[0] = rs.getInt("totalQty");
                summary[1] = rs.getDouble("totalVal");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving stock summary: " + e.getMessage(), e);
            throw e;
        }
        return summary;
    }
    public Product getProductByName(String name) throws SQLException {
        String sql = "SELECT * FROM produit WHERE name = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("categorie"),
                        rs.getDouble("prix"),
                        rs.getInt("quantite"),
                        rs.getString("unite"),
                        rs.getString("localeN")
                );
            }
            return null;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving product by name: " + e.getMessage(), e);
            throw e;
        }
    }
}