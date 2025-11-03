package views;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DatabaseConnection;

public class MyApplicationsFrame extends Frame {
    private int customerId;
    private List applicationList;
    private TextArea taDetails;
    
    public MyApplicationsFrame(int customerId) {
        this.customerId = customerId;
        setTitle("My Loan Applications");
        setSize(700, 500);
        setLayout(null);
        setLocationRelativeTo(null);
        
        Label lblTitle = new Label("My Loan Applications", Label.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBounds(250, 40, 200, 30);
        
        Label lblList = new Label("Applications:");
        lblList.setBounds(50, 80, 100, 25);
        
        applicationList = new List();
        applicationList.setBounds(50, 110, 600, 150);
        applicationList.addItemListener(e -> showDetails());
        
        Label lblDetails = new Label("Application Details:");
        lblDetails.setBounds(50, 270, 150, 25);
        
        taDetails = new TextArea();
        taDetails.setBounds(50, 300, 600, 140);
        taDetails.setEditable(false);
        
        Button btnClose = new Button("Close");
        btnClose.setBounds(310, 455, 80, 30);
        btnClose.addActionListener(e -> dispose());
        
        add(lblTitle);
        add(lblList); add(applicationList);
        add(lblDetails); add(taDetails);
        add(btnClose);
        
        loadApplications();
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }
    
    private void loadApplications() {
        applicationList.removeAll();
        
        String sql = "SELECT * FROM loan_applications WHERE customer_id = ? ORDER BY applied_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            
            pst.setInt(1, customerId);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                String status = rs.getString("status");
                Color statusColor = Color.BLACK;
                
                if (status.equals("APPROVED")) statusColor = Color.GREEN;
                else if (status.equals("REJECTED")) statusColor = Color.RED;
                else if (status.equals("PENDING")) statusColor = Color.ORANGE;
                
                String app = "App #" + rs.getInt("application_id") + 
                           " - $" + rs.getDouble("loan_amount") + 
                           " - " + status + 
                           " - " + rs.getDate("applied_date");
                applicationList.add(app);
            }
            
            if (applicationList.getItemCount() == 0) {
                applicationList.add("No applications found");
            }
            
        } catch (SQLException e) {
            applicationList.add("Error: " + e.getMessage());
        }
    }
    
    private void showDetails() {
        String selected = applicationList.getSelectedItem();
        if (selected != null && !selected.equals("No applications found")) {
            int appId = Integer.parseInt(selected.split("#")[1].split(" ")[0]);
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(
                     "SELECT * FROM loan_applications WHERE application_id = ?")) {
                
                pst.setInt(1, appId);
                ResultSet rs = pst.executeQuery();
                
                if (rs.next()) {
                    String details = "Application ID: " + rs.getInt("application_id") + "\n" +
                                   "Amount: $" + rs.getDouble("loan_amount") + "\n" +
                                   "Interest Rate: " + rs.getDouble("interest_rate") + "%\n" +
                                   "Term: " + rs.getInt("loan_term") + " months\n" +
                                   "Purpose: " + rs.getString("purpose") + "\n" +
                                   "Status: " + rs.getString("status") + "\n" +
                                   "Applied Date: " + rs.getTimestamp("applied_date");
                    
                    if (rs.getString("reviewed_date") != null) {
                        details += "\nReviewed Date: " + rs.getTimestamp("reviewed_date");
                    }
                    
                    if (rs.getString("rejection_reason") != null) {
                        details += "\nRejection Reason: " + rs.getString("rejection_reason");
                    }
                    
                    taDetails.setText(details);
                }
            } catch (SQLException e) {
                taDetails.setText("Error: " + e.getMessage());
            }
        }
    }
}
