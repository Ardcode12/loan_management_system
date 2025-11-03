package views;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DatabaseConnection;

public class ViewLoansFrame extends Frame {
    private List loanList;
    private TextArea taLoanDetails;
    private Button btnRefresh, btnClose, btnPayment;
    
    public ViewLoansFrame() {
        setTitle("View All Loans");
        setSize(700, 500);
        setLayout(null);
        setLocationRelativeTo(null);
        
        Label lblTitle = new Label("All Loans", Label.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBounds(250, 40, 200, 30);
        
        Label lblLoans = new Label("Loan List:");
        lblLoans.setBounds(50, 80, 100, 25);
        
        loanList = new List();
        loanList.setBounds(50, 110, 600, 150);
        loanList.addItemListener(e -> showLoanDetails());
        
        Label lblDetails = new Label("Loan Details:");
        lblDetails.setBounds(50, 270, 100, 25);
        
        taLoanDetails = new TextArea();
        taLoanDetails.setBounds(50, 300, 600, 120);
        taLoanDetails.setEditable(false);
        
        btnRefresh = new Button("Refresh");
        btnRefresh.setBounds(200, 440, 80, 30);
        btnRefresh.addActionListener(e -> loadLoans());
        
        btnPayment = new Button("Make Payment");
        btnPayment.setBounds(300, 440, 100, 30);
        btnPayment.addActionListener(e -> makePayment());
        
        btnClose = new Button("Close");
        btnClose.setBounds(420, 440, 80, 30);
        btnClose.addActionListener(e -> dispose());
        
        add(lblTitle);
        add(lblLoans);
        add(loanList);
        add(lblDetails);
        add(taLoanDetails);
        add(btnRefresh);
        add(btnPayment);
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
        String sql = "SELECT l.loan_id, c.first_name, c.last_name, l.loan_amount, l.status " +
                    "FROM loans l JOIN customers c ON l.customer_id = c.customer_id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String loan = "Loan #" + rs.getInt("loan_id") + " - " +
                             rs.getString("first_name") + " " + 
                             rs.getString("last_name") + " - $" +
                             rs.getDouble("loan_amount") + " - " +
                             rs.getString("status");
                loanList.add(loan);
            }
        } catch (SQLException e) {
            showMessage("Error loading loans: " + e.getMessage());
        }
    }
    
    private void showLoanDetails() {
        String selected = loanList.getSelectedItem();
        if (selected != null) {
            int loanId = Integer.parseInt(selected.split("#")[1].split(" - ")[0]);
            
            String sql = "SELECT l.*, c.first_name, c.last_name, c.phone " +
                        "FROM loans l JOIN customers c ON l.customer_id = c.customer_id " +
                        "WHERE l.loan_id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql)) {
                
                pst.setInt(1, loanId);
                ResultSet rs = pst.executeQuery();
                
                if (rs.next()) {
                    double principal = rs.getDouble("loan_amount");
                    double rate = rs.getDouble("interest_rate") / 100 / 12;
                    int term = rs.getInt("loan_term");
                    
                    double emi = (principal * rate * Math.pow(1 + rate, term)) / 
                                (Math.pow(1 + rate, term) - 1);
                    
                    String details = "Customer: " + rs.getString("first_name") + " " + 
                                   rs.getString("last_name") + "\n" +
                                   "Phone: " + rs.getString("phone") + "\n" +
                                   "Loan Amount: $" + principal + "\n" +
                                   "Interest Rate: " + rs.getDouble("interest_rate") + "%\n" +
                                   "Term: " + term + " months\n" +
                                   "Monthly EMI: $" + String.format("%.2f", emi) + "\n" +
                                   "Start Date: " + rs.getDate("start_date") + "\n" +
                                   "End Date: " + rs.getDate("end_date") + "\n" +
                                   "Status: " + rs.getString("status");
                    
                    taLoanDetails.setText(details);
                }
            } catch (SQLException e) {
                showMessage("Error: " + e.getMessage());
            }
        }
    }
    
    private void makePayment() {
        String selected = loanList.getSelectedItem();
        if (selected == null) {
            showMessage("Please select a loan first!");
            return;
        }
        
        int loanId = Integer.parseInt(selected.split("#")[1].split(" - ")[0]);
        new PaymentFrame(loanId).setVisible(true);
    }
    
    private void showMessage(String message) {
        Dialog dialog = new Dialog(this, "Message", true);
        dialog.setLayout(new FlowLayout());
        dialog.setSize(350, 100);
        dialog.setLocationRelativeTo(this);
        dialog.add(new Label(message));
        Button btnOK = new Button("OK");
        btnOK.addActionListener(e -> dialog.dispose());
        dialog.add(btnOK);
        dialog.setVisible(true);
    }
}
