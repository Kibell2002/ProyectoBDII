package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataBaseConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/sistema_psicologia_laboral";
    private static final String USER = "postgres";
    private static final String PASSWORD = "123456";

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver PostgreSQL no encontrado en el classpath.");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection()) {
            System.out.println("Conexión exitosa a la base de datos PostgreSQL: sistema_psicologia_laboral");
        } catch (SQLException e) {
            System.err.println("Error al verificar la conexión a la base de datos: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
