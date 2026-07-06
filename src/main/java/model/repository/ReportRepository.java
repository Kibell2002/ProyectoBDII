package model.repository;

import util.DataBaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportRepository {

    public static class ParticipationReport {
        private final String areaName;
        private final String surveyName;
        private final String sendDate;
        private final int totalEmployees;
        private final int totalResponded;
        private final String attendancePercentage;
        private final String participationStatus;

        public ParticipationReport(String areaName, String surveyName, String sendDate, 
                                   int totalEmployees, int totalResponded, 
                                   String attendancePercentage, String participationStatus) {
            this.areaName = areaName;
            this.surveyName = surveyName;
            this.sendDate = sendDate;
            this.totalEmployees = totalEmployees;
            this.totalResponded = totalResponded;
            this.attendancePercentage = attendancePercentage;
            this.participationStatus = participationStatus;
        }

        public String getAreaName() { return areaName; }
        public String getSurveyName() { return surveyName; }
        public String getSendDate() { return sendDate; }
        public int getTotalEmployees() { return totalEmployees; }
        public int getTotalResponded() { return totalResponded; }
        public String getAttendancePercentage() { return attendancePercentage; }
        public String getParticipationStatus() { return participationStatus; }
    }

    /**
     * USAGE OF VIEW: Querying from evaluacion.v_reporte_participacion_consolidado
     */
    public List<ParticipationReport> getConsolidatedParticipation() {
        List<ParticipationReport> list = new ArrayList<>();
        String sql = "SELECT nombre_area, nombre_encuesta, fecha_envio, total_empleados, total_respondidos, porcentaje_asistencia, estado_participacion " +
                     "FROM evaluacion.v_reporte_participacion_consolidado ORDER BY fecha_envio DESC";
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(new ParticipationReport(
                        rs.getString("nombre_area"),
                        rs.getString("nombre_encuesta"),
                        rs.getString("fecha_envio"),
                        rs.getInt("total_empleados"),
                        rs.getInt("total_respondidos"),
                        rs.getString("porcentaje_asistencia"),
                        rs.getString("estado_participacion")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error querying consolidated view: " + e.getMessage());
        }
        return list;
    }

    /**
     * USAGE OF FUNCTION: Invoking evaluacion.fn_calcular_tasa_participacion
     */
    public double calculateParticipationRate(int responded, int total) {
        String sql = "SELECT evaluacion.fn_calcular_tasa_participacion(?, ?)";
        try (Connection conn = DataBaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, responded);
            pstmt.setInt(2, total);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error calling fn_calcular_tasa_participacion: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * USAGE OF STORED PROCEDURE: Calling evaluacion.sp_registrar_y_notificar_encuesta
     */
    public boolean runRegisterAndNotifySurvey(Integer areaDestinoId, String nombreEncuesta, String enlaceForms, int enviadoPor) {
        String sql = "CALL evaluacion.sp_registrar_y_notificar_encuesta(?, ?, ?, ?)";
        try (Connection conn = DataBaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            if (areaDestinoId != null) {
                stmt.setInt(1, areaDestinoId);
            } else {
                stmt.setNull(1, java.sql.Types.INTEGER);
            }
            stmt.setString(2, nombreEncuesta);
            stmt.setString(3, enlaceForms);
            stmt.setInt(4, enviadoPor);

            stmt.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error executing stored procedure sp_registrar_y_notificar_encuesta: " + e.getMessage());
            return false;
        }
    }
}
