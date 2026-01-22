// Enhanced DoctorDAO
package com.clinic.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.clinic.model.Doctor;
import com.clinic.util.DatabaseConnection;

public class DoctorDAO {
    
    public boolean addDoctor(Doctor doctor) {
        String sql = "INSERT INTO Doctors (name, specialization, phone, email, license_number, " +
                     "qualification, experience_years, consultation_fee, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, doctor.getName());
            pstmt.setString(2, doctor.getSpecialization());
            pstmt.setString(3, doctor.getPhone());
            pstmt.setString(4, doctor.getEmail());
            pstmt.setString(5, doctor.getLicenseNumber());
            pstmt.setString(6, doctor.getQualification());
            pstmt.setInt(7, doctor.getExperienceYears());
            pstmt.setDouble(8, doctor.getConsultationFee());
            pstmt.setBoolean(9, doctor.isActive());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateDoctor(Doctor doctor) {
        String sql = "UPDATE Doctors SET name=?, specialization=?, phone=?, email=?, license_number=?, " +
                     "qualification=?, experience_years=?, consultation_fee=?, is_active=? WHERE doctor_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, doctor.getName());
            pstmt.setString(2, doctor.getSpecialization());
            pstmt.setString(3, doctor.getPhone());
            pstmt.setString(4, doctor.getEmail());
            pstmt.setString(5, doctor.getLicenseNumber());
            pstmt.setString(6, doctor.getQualification());
            pstmt.setInt(7, doctor.getExperienceYears());
            pstmt.setDouble(8, doctor.getConsultationFee());
            pstmt.setBoolean(9, doctor.isActive());
            pstmt.setInt(10, doctor.getDoctorId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public Doctor getDoctorById(int doctorId) {
        String sql = "SELECT * FROM Doctors WHERE doctor_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, doctorId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractDoctorFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Doctor> getAllDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        String sql = "SELECT * FROM Doctors WHERE is_active=TRUE ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                doctors.add(extractDoctorFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return doctors;
    }
    
    private Doctor extractDoctorFromResultSet(ResultSet rs) throws SQLException {
        Doctor doctor = new Doctor();
        doctor.setDoctorId(rs.getInt("doctor_id"));
        doctor.setName(rs.getString("name"));
        doctor.setSpecialization(rs.getString("specialization"));
        doctor.setPhone(rs.getString("phone"));
        doctor.setEmail(rs.getString("email"));
        doctor.setLicenseNumber(rs.getString("license_number"));
        doctor.setQualification(rs.getString("qualification"));
        doctor.setExperienceYears(rs.getInt("experience_years"));
        doctor.setConsultationFee(rs.getDouble("consultation_fee"));
        doctor.setActive(rs.getBoolean("is_active"));
        return doctor;
    }
}
