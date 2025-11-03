package views;

import java.awt.*;
import java.sql.*;
import database.DatabaseConnection;

public class DashboardPanel extends Panel {
    
    public DashboardPanel() {
        setLayout(new GridLayout(2, 3, 10, 10));
        setBackground(Color.WHITE);
        
        // Add statistics panels
        add(createStatPanel("Total Customers", getTotalCustomers(), Color.BLUE));
        add(createStatPanel("Active Loans", getActiveLoanCount(), Color.GREEN));
        add(createStatPanel("Total Loan Amount", getTotalLoanAmount(), Color.ORANGE));
        add(createStatPanel("Total Payments", getTotalPayments(), Color.CYAN));
        add(createStatPanel("Pending Amount", getPendingAmount(), Color.RED));
        add(createStatPanel("Today's Collection", getTodayCollection(), Color.MAGENTA));
    }
    
    private Panel createStatPanel(String title, String value, Color color) {
        Panel panel = new Panel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(color);
        
        Label lblTitle = new Label(title, Label.CENTER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 14));
        
        Label lblValue = new Label(value, Label.CENTER);
        lblValue.setForeground(Color.WHITE);
        lblValue.setFont(new Font("Arial", Font.BOLD, 20));
        
        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(lblValue, BorderLayout.CENTER);
        
        return panel;
    }
    
    private String getTotalCustomers() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM customers")) {
            
            if (rs.next()) {
                return String.valueOf(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "0";
    }
    
    private String getActiveLoanCount() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM loans WHERE status = 'ACTIVE'")) {
            
            if (rs.next()) {
                return String.valueOf(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "0";
    }
    
    private String getTotalLoanAmount() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT SUM(loan_amount) FROM loans")) {
            
            if (rs.next()) {
                return "$" + String.format("%.2f", rs.getDouble(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "$0.00";
    }
    
    private String getTotalPayments() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT SUM(payment_amount) FROM payments")) {
            
            if (rs.next()) {
                return "$" + String.format("%.2f", rs.getDouble(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "$0.00";
    }
    
    private String getPendingAmount() {
        // This is a simplified calculation
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Get total payable amount (simplified - should calculate actual EMI total)
            ResultSet rs1 = stmt.executeQuery("SELECT SUM(loan_amount * 1.1) FROM loans WHERE status = 'ACTIVE'");
            double totalPayable = 0;
            if (rs1.next()) {
                totalPayable = rs1.getDouble(1);
            }
            
            // Get total paid
            ResultSet rs2 = stmt.executeQuery("SELECT SUM(payment_amount) FROM payments");
            double totalPaid = 0;
            if (rs2.next()) {
                totalPaid = rs2.getDouble(1);
            }
            
            return "$" + String.format("%.2f", totalPayable - totalPaid);
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "$0.00";
    }
    
    private String getTodayCollection() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT SUM(payment_amount) FROM payments WHERE DATE(payment_date) = CURDATE()")) {
            
            if (rs.next()) {
                return "$" + String.format("%.2f", rs.getDouble(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "$0.00";
    }
}
