package projet1.gestiondustock;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class localeDAO {
    private static final Logger LOGGER = Logger.getLogger(localeDAO.class.getName());

    public localeDAO() {
        // No need to store dbUrl since DatabaseConnection handles the connection
        initializeDatabase();
    }

    private void initializeDatabase() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            // Database is already created by DatabaseConnection
            // Optional: Verify table existence or perform initialization if needed
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error initializing database: " + e.getMessage(), e);
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    // Add a new locale
    public void addLocale(Locale locale) throws SQLException {
        String sql = "INSERT INTO locale (nom, adresse) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, locale.getNom());
            pstmt.setString(2, locale.getAdresse());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding locale: " + e.getMessage(), e);
            throw e;
        }
    }

    // Update an existing locale
    public void updateLocale(Locale locale) throws SQLException {
        String sql = "UPDATE locale SET adresse = ? WHERE nom = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, locale.getAdresse());
            pstmt.setString(2, locale.getNom());
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No locale found with name: " + locale.getNom());
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating locale: " + e.getMessage(), e);
            throw e;
        }
    }

    // Delete a locale by name
    public void deleteLocale(String nom) throws SQLException {
        String sql = "DELETE FROM locale WHERE nom = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nom);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No locale found with name: " + nom);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting locale: " + e.getMessage(), e);
            throw e;
        }
    }

    // Retrieve a locale by name
    public Locale getLocaleByName(String nom) throws SQLException {
        String sql = "SELECT * FROM locale WHERE nom = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nom);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Locale(
                        rs.getString("nom"),
                        rs.getString("adresse")
                );
            }
            return null;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving locale: " + e.getMessage(), e);
            throw e;
        }
    }

    // Retrieve all locales
    public ObservableList<Locale> getAllLocales() throws SQLException {
        ObservableList<Locale> locales = FXCollections.observableArrayList();
        String sql = "SELECT * FROM locale";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                locales.add(new Locale(
                        rs.getString("nom"),
                        rs.getString("adresse")
                ));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all locales: " + e.getMessage(), e);
            throw e;
        }
        return locales;
    }
    public List<Locale> getAllLocales1() throws SQLException {
        List<Locale> locales = new ArrayList<>();
        String sql = "SELECT nom, adresse FROM locale";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                locales.add(new Locale(
                        rs.getString("nom"),
                        rs.getString("adresse")
                ));
            }
        }
        return locales;
    }

    // Search locales by criterion (name or address)
    public ObservableList<Locale> searchLocales(String criterion, String searchText) throws SQLException {
        ObservableList<Locale> locales = FXCollections.observableArrayList();
        String sql = switch (criterion.toLowerCase()) {
            case "name" -> "SELECT * FROM locale WHERE nom LIKE ?";
            case "address" -> "SELECT * FROM locale WHERE adresse LIKE ?";
            default -> throw new IllegalArgumentException("Invalid search criterion: " + criterion);
        };
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + searchText + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                locales.add(new Locale(
                        rs.getString("nom"),
                        rs.getString("adresse")
                ));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error searching locales: " + e.getMessage(), e);
            throw e;
        }
        return locales;
    }
}