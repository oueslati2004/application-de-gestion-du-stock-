package projet1.gestiondustock;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class InternalOrderDAO {
    private static final Logger LOGGER = Logger.getLogger(InternalOrderDAO.class.getName());

    public InternalOrderDAO() {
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

    // Add a new internal order
    public void addInternalOrder(InternalOrder order) throws SQLException {
        String sql = "INSERT INTO commandeinterne (localnom, date, orderItem) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, order.getLocalnom());
            pstmt.setString(2, order.getDate());
            pstmt.setString(3, order.getOrderItem());
            pstmt.executeUpdate();
            // Retrieve auto-generated ID
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                order.idProperty().set(rs.getInt(1));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding internal order: " + e.getMessage(), e);
            throw e;
        }
    }

    // Update an existing internal order
    public void updateInternalOrder(InternalOrder order) throws SQLException {
        String sql = "UPDATE commandeinterne SET localnom = ?, date = ?, orderItem = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, order.getLocalnom());
            pstmt.setString(2, order.getDate());
            pstmt.setString(3, order.getOrderItem());
            pstmt.setInt(4, order.getId());
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No internal order found with ID: " + order.getId());
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating internal order: " + e.getMessage(), e);
            throw e;
        }
    }

    // Delete an internal order by ID
    public void deleteInternalOrder(int id) throws SQLException {
        String sql = "DELETE FROM commandeinterne WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("No internal order found with ID: " + id);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting internal order: " + e.getMessage(), e);
            throw e;
        }
    }

    // Retrieve an internal order by ID
    public InternalOrder getInternalOrderById(int id) throws SQLException {
        String sql = "SELECT * FROM commandeinterne WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new InternalOrder(
                        rs.getInt("id"),
                        rs.getString("localnom"),
                        rs.getString("date"),
                        rs.getString("orderItem")
                );
            }
            return null;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving internal order: " + e.getMessage(), e);
            throw e;
        }
    }

    // Retrieve all internal orders
    public ObservableList<InternalOrder> getAllInternalOrders() throws SQLException {
        ObservableList<InternalOrder> orders = FXCollections.observableArrayList();
        String sql = "SELECT * FROM commandeinterne";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                orders.add(new InternalOrder(
                        rs.getInt("id"),
                        rs.getString("localnom"),
                        rs.getString("date"),
                        rs.getString("orderItem")
                ));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all internal orders: " + e.getMessage(), e);
            throw e;
        }
        return orders;
    }

    // Search internal orders by location or order item
    public ObservableList<InternalOrder> searchInternalOrders(String criterion, String searchText) throws SQLException {
        ObservableList<InternalOrder> orders = FXCollections.observableArrayList();
        String sql = switch (criterion.toLowerCase()) {
            case "location" -> "SELECT * FROM commandeinterne WHERE localnom LIKE ?";
            case "item" -> "SELECT * FROM commandeinterne WHERE orderItem LIKE ?";
            default -> throw new IllegalArgumentException("Invalid search criterion: " + criterion);
        };
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + searchText + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                orders.add(new InternalOrder(
                        rs.getInt("id"),
                        rs.getString("localnom"),
                        rs.getString("date"),
                        rs.getString("orderItem")
                ));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error searching internal orders: " + e.getMessage(), e);
            throw e;
        }
        return orders;
    }


}