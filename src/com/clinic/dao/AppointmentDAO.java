// Enhanced AppointmentDAO
package com.clinic.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.clinic.model.Appointment;
import com.clinic.util.DatabaseConnection;

public class AppointmentDAO {
    
    public boolean addAppointment(Appointment appointment) {
        String sql = "INSERT INTO Appointments (patient_id, doctor_id, appointment_date, status, reason, is_deleted, created_by) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, appointment.getPatientId());
            pstmt.setInt(2, appointment.getDoctorId());
            pstmt.setTimestamp(3, appointment.getAppointmentDate());
            pstmt.setString(4, appointment.getStatus());
            pstmt.setString(5, appointment.getReason());
            pstmt.setBoolean(6, appointment.isDeleted());
            pstmt.setInt(7, appointment.getCreatedBy());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateAppointment(Appointment appointment) {
        String sql = "UPDATE Appointments SET patient_id=?, doctor_id=?, appointment_date=?, status=?, reason=?, is_deleted=? WHERE appointment_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, appointment.getPatientId());
            pstmt.setInt(2, appointment.getDoctorId());
            pstmt.setTimestamp(3, appointment.getAppointmentDate());
            pstmt.setString(4, appointment.getStatus());
            pstmt.setString(5, appointment.getReason());
            pstmt.setBoolean(6, appointment.isDeleted());
            pstmt.setInt(7, appointment.getAppointmentId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Appointment> getAllAppointments() {
        List<Appointment> appointments = new ArrayList<>();
        String sql = "SELECT a.*, p.name as patient_name, d.name as doctor_name " +
                     "FROM Appointments a " +
                     "JOIN Patients p ON a.patient_id = p.patient_id " +
                     "JOIN Doctors d ON a.doctor_id = d.doctor_id " +
                     "WHERE a.is_deleted = FALSE ORDER BY a.appointment_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Appointment appt = extractAppointmentFromResultSet(rs);
                appt.setPatientName(rs.getString("patient_name"));
                appt.setDoctorName(rs.getString("doctor_name"));
                appointments.add(appt);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;
    }
    
    private Appointment extractAppointmentFromResultSet(ResultSet rs) throws SQLException {
        Appointment appointment = new Appointment();
        appointment.setAppointmentId(rs.getInt("appointment_id"));
        appointment.setPatientId(rs.getInt("patient_id"));
        appointment.setDoctorId(rs.getInt("doctor_id"));
        appointment.setAppointmentDate(rs.getTimestamp("appointment_date"));
        appointment.setStatus(rs.getString("status"));
        appointment.setReason(rs.getString("reason"));
        appointment.setDeleted(rs.getBoolean("is_deleted"));
        appointment.setCreatedBy(rs.getInt("created_by"));
        return appointment;
    }
}