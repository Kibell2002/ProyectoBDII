package model.repository;

import util.DataBaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AreaRepository {

    public static class Area {
        private final int id;
        private final String name;

        public Area(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() { return id; }
        public String getName() { return name; }

        @Override
        public String toString() {
            return name;
        }
    }

    public List<Area> getAll() {
        List<Area> list = new ArrayList<>();
        String sql = "SELECT area_id, nombre FROM organizacion.areas ORDER BY nombre ASC";
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Area(rs.getInt("area_id"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching areas from database: " + e.getMessage());
        }
        return list;
    }
}
