package views;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DatabaseConnection;

public class CustomerPaymentHistoryFrame extends Frame {
    private int customerId;
    private List paymentList;
    private TextArea taPaymentDetails;
    
    public CustomerPaymentHistoryFrame(int customerId) {
        this.customerId = customerId;
        setTitle("My Payment History");
        setSize(700, 500);
        setLayout(null);
        setLocationRelativeTo(null);
        
        Label lblTitle = new Label("Payment History", Label.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBounds(250, 40, 200, 30);
        
        Label lblPayments = new Label("Your Payments:");
        lblPayments.setBounds(50, 80, 100, 25);
        
        paymentList = new List();
        paymentList.setBounds(50, 110, 600, 200);
        paymentList.addItemListener(e -> showPaymentDetails());
        
        Label lblDetails = new Label("Payment Details:");
        lblDetails.setBounds(50, 320, 100, 25);
        
        taPaymentDetails = new TextArea();
        taPaymentDetails.setBounds(50, 350, 600, 100);
        taPaymentDetails.setEditable(false);
        
        Button btnClose = new Button("Close");
        btnClose.setBounds(310, 460, 80, 30);
        btnClose.addActionListener(e -> dispose());
        
        add(lblTitle);
        add(lblPayments);
        add(paymentList);
        add(lblDetails);
        add(taPaymentDetails);
        add(btnClose);
        
        loadPayments();
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }
    
    private void loadPayments() {
        paymentList.removeAll();
        
        String sql = "SELECT p.*, l.loan_amount FROM payments p " +
                    "JOIN loans l ON p.loan_id = l.loan_id " +
                    "WHERE l.customer_id = ? " +
                    "ORDER BY p.payment_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            
            pst.setInt(1, customerId);
            ResultSet rs = pst.executeQuery();
            
            double totalPaid = 0;
            
            while (rs.next()) {
                String payment = "Payment #" + rs.getInt("payment_id") + 
                               " - Date: " + rs.getDate("payment_date") + 
                               " - Amount: $" + rs.getDouble("payment_amount") + 
                               " - Loan #" + rs.getInt("loan_id");
                paymentList.add(payment);
                totalPaid += rs.getDouble("payment_amount");
            }
            
            if (paymentList.getItemCount() == 0) {
                paymentList.add("No payments found");
            } else {
                paymentList.add("-----------------------------------");
                paymentList.add("Total Paid: $" + String.format("%.2f", totalPaid));
            }
            
        } catch (SQLException e) {
            paymentList.add("Error loading payments: " + e.getMessage());
        }
    }
    
    private void showPaymentDetails() {
        String selected = paymentList.getSelectedItem();
        if (selected != null && selected.startsWith("Payment #")) {
            int paymentId = Integer.parseInt(selected.split("#")[1].split(" ")[0]);
            
            String sql = "SELECT p.*, l.loan_amount FROM payments p " +
                        "JOIN loans l ON p.loan_id = l.loan_id " +
                        "WHERE p.payment_id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql)) {
                
                pst.setInt(1, paymentId);
                ResultSet rs = pst.executeQuery();
                
                if (rs.next()) {
                    String details = "Payment ID: " + rs.getInt("payment_id") + "\n" +
                                   "Loan ID: " + rs.getInt("loan_id") + "\n" +
                                   "Payment Date: " + rs.getDate("payment_date") + "\n" +
                                   "Amount Paid: $" + rs.getDouble("payment_amount") + "\n" +
                                   "Payment Method: " + rs.getString("payment_method") + "\n" +
                                   "Remarks: " + rs.getString("remarks") + "\n" +
                                   "Recorded On: " + rs.getTimestamp("created_date");
                    
                    taPaymentDetails.setText(details);
                }
            } catch (SQLException e) {
                taPaymentDetails.setText("Error: " + e.getMessage());
            }
        }
    }
}
