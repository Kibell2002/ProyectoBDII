package model.repository;

import model.entity.Employee;
import util.DataBaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeRepository {

    public List<Employee> getAll() {
        List<Employee> list = new ArrayList<>();
        // Querying Area name instead of Occupation
        String sql = "SELECT e.primer_nombre, e.apellido, a.nombre AS area_nombre, e.genero " +
                     "FROM organizacion.empleados e " +
                     "LEFT JOIN organizacion.areas a ON e.area_id = a.area_id " +
                     "WHERE e.activo = true ORDER BY e.empleado_id ASC";
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String firstName = rs.getString("primer_nombre");
                String lastName = rs.getString("apellido");
                String name = (firstName + " " + (lastName != null ? lastName : "")).trim();
                String areaName = rs.getString("area_nombre");
                String gender = rs.getString("genero");
                
                String imagePath = "assets/images/user.png";
                if ("Femenino".equalsIgnoreCase(gender)) {
                    imagePath = "assets/images/user1.png";
                }
                // We pass areaName as the second argument (position / subtitle) to display it on the employee card
                list.add(new Employee(name, areaName != null ? areaName : "Sin área", imagePath));
            }
        } catch (SQLException e) {
            System.err.println("Error listing employees from database: " + e.getMessage());
        }
        return list;
    }

    public List<Employee> search(String query) {
        List<Employee> list = new ArrayList<>();
        // Filter by name or Area name in database search
        String sql = "SELECT e.primer_nombre, e.apellido, a.nombre AS area_nombre, e.genero " +
                     "FROM organizacion.empleados e " +
                     "LEFT JOIN organizacion.areas a ON e.area_id = a.area_id " +
                     "WHERE e.activo = true AND (LOWER(e.primer_nombre) LIKE LOWER(?) OR LOWER(e.apellido) LIKE LOWER(?) OR LOWER(a.nombre) LIKE LOWER(?)) " +
                     "ORDER BY e.empleado_id ASC";
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + query + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String firstName = rs.getString("primer_nombre");
                    String lastName = rs.getString("apellido");
                    String name = (firstName + " " + (lastName != null ? lastName : "")).trim();
                    String areaName = rs.getString("area_nombre");
                    String gender = rs.getString("genero");
                    
                    String imagePath = "assets/images/user.png";
                    if ("Femenino".equalsIgnoreCase(gender)) {
                        imagePath = "assets/images/user1.png";
                    }
                    list.add(new Employee(name, areaName != null ? areaName : "Sin área", imagePath));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching employees in database: " + e.getMessage());
        }
        return list;
    }

    /**
     * Managed Transaction to create Employee, Address, and User Login Account with Area assignment
     */
    public boolean saveWithTransaction(String fullName, String dni, String phone, String email, String occupation, String birthdate, String gender, int areaId) {
        Connection conn = null;
        PreparedStatement pstmtEmp = null;
        PreparedStatement pstmtDir = null;
        PreparedStatement pstmtUser = null;
        ResultSet rs = null;

        try {
            conn = DataBaseConnection.getConnection();
            conn.setAutoCommit(false); // Start database transaction

            // 1. Parse Name
            String firstName = fullName.trim();
            String lastName = "";
            int spaceIdx = fullName.trim().indexOf(" ");
            if (spaceIdx > 0) {
                firstName = fullName.substring(0, spaceIdx).trim();
                lastName = fullName.substring(spaceIdx).trim();
            }

            // 2. Insert into organizacion.empleados
            String sqlEmp = "INSERT INTO organizacion.empleados (dni, primer_nombre, apellido, correo_electronico, ocupacion, fecha_nacimiento, genero, area_id, activo, creado_en) " +
                            "VALUES (?, ?, ?, ?, ?, CAST(? AS DATE), ?, ?, true, CURRENT_TIMESTAMP) RETURNING empleado_id";
            pstmtEmp = conn.prepareStatement(sqlEmp);
            pstmtEmp.setString(1, dni.length() > 8 ? dni.substring(0, 8) : dni); // limit to 8 chars
            pstmtEmp.setString(2, firstName);
            pstmtEmp.setString(3, lastName);
            pstmtEmp.setString(4, email);
            pstmtEmp.setString(5, occupation);
            
            // Validate birthdate format (YYYY-MM-DD)
            String dbBirthdate = birthdate;
            try {
                java.sql.Date.valueOf(birthdate);
            } catch (Exception ex) {
                dbBirthdate = "1990-01-01"; // Fallback to avoid SQL cast errors
            }
            pstmtEmp.setString(6, dbBirthdate);
            pstmtEmp.setString(7, gender != null ? gender : "Prefiero no decirlo");
            pstmtEmp.setInt(8, areaId);
            
            rs = pstmtEmp.executeQuery();
            int employeeId = -1;
            if (rs.next()) {
                employeeId = rs.getInt(1);
            }

            if (employeeId == -1) {
                throw new SQLException("Failed to retrieve generated employee ID.");
            }

            // 3. Insert into organizacion.empleado_direcciones
            String sqlDir = "INSERT INTO organizacion.empleado_direcciones (empleado_id, tipo_direccion_id, direccion, distrito, provincia, departamento) " +
                            "VALUES (?, 1, ?, 'Lima', 'Lima', 'Lima')";
            pstmtDir = conn.prepareStatement(sqlDir);
            pstmtDir.setInt(1, employeeId);
            pstmtDir.setString(2, "Tel: " + (phone != null ? phone : "Sin teléfono"));
            pstmtDir.executeUpdate();

            // 4. Insert into seguridad.usuarios
            // Generate username: first letter of name + last name
            String rawLastName = lastName.toLowerCase().replace(" ", "");
            String baseUser = (firstName.substring(0, 1).toLowerCase() + (rawLastName.isEmpty() ? "user" : rawLastName));
            
            // BCrypt hash of DNI
            String passHash = org.mindrot.jbcrypt.BCrypt.hashpw(dni, org.mindrot.jbcrypt.BCrypt.gensalt());
            // Format salt from $2a$ to $2b$ to match PostgreSQL standard hashes in DB
            String dbPassHash = passHash.replaceFirst("^\\$2a\\$", "\\$2b\\$");

            String sqlUser = "INSERT INTO seguridad.usuarios (username, password_hash, empleado_id, rol_id, activo, ultimo_login) " +
                             "VALUES (?, ?, ?, 2, true, null)";
            pstmtUser = conn.prepareStatement(sqlUser);
            pstmtUser.setString(1, baseUser);
            pstmtUser.setString(2, dbPassHash);
            pstmtUser.setInt(3, employeeId);
            pstmtUser.executeUpdate();

            conn.commit(); // Commit database transaction
            System.out.println("Transaction committed successfully for employee: " + fullName);
            return true;

        } catch (SQLException e) {
            System.err.println("Transaction failed, rolling back: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback database transaction
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (pstmtEmp != null) pstmtEmp.close(); } catch (SQLException e) {}
            try { if (pstmtDir != null) pstmtDir.close(); } catch (SQLException e) {}
            try { if (pstmtUser != null) pstmtUser.close(); } catch (SQLException e) {}
            try { if (conn != null) conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean delete(String name, String areaName) {
        String firstName = name;
        String lastName = "";
        int spaceIdx = name.trim().indexOf(" ");
        if (spaceIdx > 0) {
            firstName = name.substring(0, spaceIdx).trim();
            lastName = name.substring(spaceIdx).trim();
        }

        // Soft delete based on name and joined Area name
        String sql = "UPDATE organizacion.empleados " +
                     "SET activo = false " +
                     "FROM organizacion.areas " +
                     "WHERE organizacion.empleados.area_id = organizacion.areas.area_id " +
                     "  AND organizacion.empleados.primer_nombre = ? " +
                     "  AND (organizacion.empleados.apellido = ? OR ? = '') " +
                     "  AND organizacion.areas.nombre = ?";
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, firstName);
            pstmt.setString(2, lastName);
            pstmt.setString(3, lastName);
            pstmt.setString(4, areaName);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error soft-deleting employee from database using Area: " + e.getMessage());
            return false;
        }
    }
}
