
package views;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DatabaseConnection;

public class CustomerLoansFrame extends Frame {
    private int customerId;
    private List loanList;
    private TextArea taLoanDetails;
    
    public CustomerLoansFrame(int customerId) {
        this.customerId = customerId;
        setTitle("My Loans");
        setSize(600, 400);
        setLayout(null);
        setLocationRelativeTo(null);
        
        Label lblTitle = new Label("My Loan Details", Label.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBounds(200, 40, 200, 30);
        
        Label lblLoans = new Label("Your Loans:");
        lblLoans.setBounds(50, 80, 100, 25);
        
        loanList = new List();
        loanList.setBounds(50, 110, 500, 100);
        loanList.addItemListener(e -> showLoanDetails());
        
        Label lblDetails = new Label("Loan Details:");
        lblDetails.setBounds(50, 220, 100, 25);
        
        taLoanDetails = new TextArea();
        taLoanDetails.setBounds(50, 250, 500, 100);
        taLoanDetails.setEditable(false);
        
        Button btnClose = new Button("Close");
        btnClose.setBounds(260, 360, 80, 30);
        btnClose.addActionListener(e -> dispose());
        
        add(lblTitle);
        add(lblLoans);
        add(loanList);
        add(lblDetails);
        add(taLoanDetails);
        add(btnClose);
        
        loadLoans();
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }
    
    private void loadLoans() {
        loanList.removeAll();
        
        String sql = "SELECT * FROM loans WHERE customer_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            
            pst.setInt(1, customerId);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                String loan = "Loan #" + rs.getInt("loan_id") + 
                             " - Amount: $" + rs.getDouble("loan_amount") + 
                             " - Status: " + rs.getString("status");
                loanList.add(loan);
            }
            
            if (loanList.getItemCount() == 0) {
                loanList.add("No loans found");
            }
            
        } catch (SQLException e) {
            loanList.add("Error loading loans: " + e.getMessage());
        }
    }
    
    private void showLoanDetails() {
        String selected = loanList.getSelectedItem();
        if (selected != null && !selected.equals("No loans found")) {
            int loanId = Integer.parseInt(selected.split("#")[1].split(" ")[0]);
            
            String sql = "SELECT * FROM loans WHERE loan_id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql)) {
                
                pst.setInt(1, loanId);
                ResultSet rs = pst.executeQuery();
                
                if (rs.next()) {
                    double principal = rs.getDouble("loan_amount");
                    double rate = rs.getDouble("interest_rate");
                    int term = rs.getInt("loan_term");
                    
                    String details = "Loan Amount: $" + principal + "\n" +
                                   "Interest Rate: " + rate + "%\n" +
                                   "Term: " + term + " months\n" +
                                   "Start Date: " + rs.getDate("start_date") + "\n" +
                                   "End Date: " + rs.getDate("end_date") + "\n" +
                                   "Status: " + rs.getString("status");
                    
                    taLoanDetails.setText(details);
                }
            } catch (SQLException e) {
                taLoanDetails.setText("Error: " + e.getMessage());
            }
        }
    }
}
