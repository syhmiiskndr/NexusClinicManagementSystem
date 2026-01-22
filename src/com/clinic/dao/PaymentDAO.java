// PaymentDAO.java
package com.clinic.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.clinic.model.Payment;
import com.clinic.util.DatabaseConnection;

public class PaymentDAO {
    
    public boolean addPayment(Payment payment) {
        String sql = "INSERT INTO Payments (appointment_id, total_amount, points_redeemed, " +
                     "discount_amount, final_amount_paid, payment_method, payment_status, " +
                     "transaction_id, processed_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, payment.getAppointmentId());
            pstmt.setDouble(2, payment.getTotalAmount());
            pstmt.setInt(3, payment.getPointsRedeemed());
            pstmt.setDouble(4, payment.getDiscountAmount());
            pstmt.setDouble(5, payment.getFinalAmountPaid());
            pstmt.setString(6, payment.getPaymentMethod());
            pstmt.setString(7, payment.getPaymentStatus());
            pstmt.setString(8, payment.getTransactionId());
            pstmt.setInt(9, payment.getProcessedBy());
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    payment.setPaymentId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public Payment getPaymentByAppointmentId(int appointmentId) {
        String sql = "SELECT * FROM Payments WHERE appointment_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, appointmentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractPaymentFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Payment> getAllPayments() {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT p.*, a.appointment_date, pt.name as patient_name, d.name as doctor_name " +
                     "FROM Payments p " +
                     "JOIN Appointments a ON p.appointment_id = a.appointment_id " +
                     "JOIN Patients pt ON a.patient_id = pt.patient_id " +
                     "JOIN Doctors d ON a.doctor_id = d.doctor_id " +
                     "ORDER BY p.payment_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Payment payment = extractPaymentFromResultSet(rs);
                payments.add(payment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payments;
    }
    
    public boolean updatePaymentStatus(int paymentId, String status) {
        String sql = "UPDATE Payments SET payment_status=? WHERE payment_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, paymentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    private Payment extractPaymentFromResultSet(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setAppointmentId(rs.getInt("appointment_id"));
        payment.setTotalAmount(rs.getDouble("total_amount"));
        payment.setPointsRedeemed(rs.getInt("points_redeemed"));
        payment.setDiscountAmount(rs.getDouble("discount_amount"));
        payment.setFinalAmountPaid(rs.getDouble("final_amount_paid"));
        payment.setPaymentMethod(rs.getString("payment_method"));
        payment.setPaymentStatus(rs.getString("payment_status"));
        payment.setTransactionId(rs.getString("transaction_id"));
        payment.setPaymentDate(rs.getTimestamp("payment_date"));
        payment.setProcessedBy(rs.getInt("processed_by"));
        return payment;
    }
}