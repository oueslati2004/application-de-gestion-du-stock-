    package projet1.gestiondustock;

    import java.sql.Connection;
    import java.sql.DriverManager;
    import java.sql.SQLException;

    public class DatabaseConnection {

        private static final String URL = "jdbc:sqlite:C:/Users/ouesl/OneDrive/Desktop/gestion du stock l'isimm/gestiondustock/src/main/resources/database.db";
        private static final String USER = "root";
        private static final String PASSWORD = "password";
        private static Connection connection = null;

        private DatabaseConnection() {}

        public static Connection getConnection() throws SQLException {
            if (connection == null || connection.isClosed()) {
                try {
                    Class.forName("org.sqlite.JDBC"
                            );
                    connection = DriverManager.getConnection(URL, USER, PASSWORD);
                } catch (ClassNotFoundException e) {
                    throw new SQLException("Database driver not found", e);
                }
            }
            return connection;
        }

        public static void closeConnection() {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }}