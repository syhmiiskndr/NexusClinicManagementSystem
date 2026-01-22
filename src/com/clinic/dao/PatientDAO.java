// Enhanced PatientDAO
package com.clinic.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.clinic.model.Patient;
import com.clinic.util.DatabaseConnection;

public class PatientDAO {
    
    public boolean addPatient(Patient patient) {
        String sql = "INSERT INTO Patients (name, ic_number, phone, email, address, date_of_birth, " +
                     "gender, blood_type, allergies, loyalty_points, is_active, created_by) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, patient.getName());
            pstmt.setString(2, patient.getIcNumber());
            pstmt.setString(3, patient.getPhone());
            pstmt.setString(4, patient.getEmail());
            pstmt.setString(5, patient.getAddress());
            pstmt.setDate(6, patient.getDateOfBirth());
            pstmt.setString(7, patient.getGender());
            pstmt.setString(8, patient.getBloodType());
            pstmt.setString(9, patient.getAllergies());
            pstmt.setInt(10, patient.getLoyaltyPoints());
            pstmt.setBoolean(11, patient.isActive());
            pstmt.setInt(12, patient.getCreatedBy());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updatePatient(Patient patient) {
        String sql = "UPDATE Patients SET name=?, ic_number=?, phone=?, email=?, address=?, " +
                     "date_of_birth=?, gender=?, blood_type=?, allergies=?, loyalty_points=?, is_active=? " +
                     "WHERE patient_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, patient.getName());
            pstmt.setString(2, patient.getIcNumber());
            pstmt.setString(3, patient.getPhone());
            pstmt.setString(4, patient.getEmail());
            pstmt.setString(5, patient.getAddress());
            pstmt.setDate(6, patient.getDateOfBirth());
            pstmt.setString(7, patient.getGender());
            pstmt.setString(8, patient.getBloodType());
            pstmt.setString(9, patient.getAllergies());
            pstmt.setInt(10, patient.getLoyaltyPoints());
            pstmt.setBoolean(11, patient.isActive());
            pstmt.setInt(12, patient.getPatientId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public Patient getPatientById(int patientId) {
        String sql = "SELECT * FROM Patients WHERE patient_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractPatientFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Patient> getAllPatients() {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM Patients ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                patients.add(extractPatientFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patients;
    }
    
    private Patient extractPatientFromResultSet(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setPatientId(rs.getInt("patient_id"));
        patient.setName(rs.getString("name"));
        patient.setIcNumber(rs.getString("ic_number"));
        patient.setPhone(rs.getString("phone"));
        patient.setEmail(rs.getString("email"));
        patient.setAddress(rs.getString("address"));
        patient.setDateOfBirth(rs.getDate("date_of_birth"));
        patient.setGender(rs.getString("gender"));
        patient.setBloodType(rs.getString("blood_type"));
        patient.setAllergies(rs.getString("allergies"));
        patient.setLoyaltyPoints(rs.getInt("loyalty_points"));
        patient.setActive(rs.getBoolean("is_active"));
        patient.setCreatedBy(rs.getInt("created_by"));
        return patient;
    }
}