package projet1.gestiondustock;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExternalOrderDAO {
    public void addExternalOrder(ExternalOrder order) throws SQLException {
        String sql = "INSERT INTO commandexterne (fournisseur, orderdate, status, productN) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, order.getFournisseur());
            pstmt.setString(2, order.getOrderDate());
            pstmt.setString(3, order.getStatus());
            pstmt.setString(4, order.getProductN());
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                order.setCommandeID(rs.getInt(1));
            }
        }
    }

    public List<ExternalOrder> getAllExternalOrders() throws SQLException {
        List<ExternalOrder> orders = new ArrayList<>();
        String sql = "SELECT * FROM commandexterne";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                orders.add(new ExternalOrder(
                        rs.getInt("commandeID"),
                        rs.getString("fournisseur"),
                        rs.getString("orderdate"),
                        rs.getString("status"),
                        rs.getString("productN")
                ));
            }
        }
        return orders;
    }

    public void updateExternalOrder(ExternalOrder order) throws SQLException {
        String sql = "UPDATE commandexterne SET fournisseur = ?, orderdate = ?, status = ?, productN = ? WHERE commandeID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, order.getFournisseur());
            pstmt.setString(2, order.getOrderDate());
            pstmt.setString(3, order.getStatus());
            pstmt.setString(4, order.getProductN());
            pstmt.setInt(5, order.getCommandeID());
            pstmt.executeUpdate();
        }
    }

    public void deleteExternalOrder(int id) throws SQLException {
        String sql = "DELETE FROM commandexterne WHERE commandeID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}