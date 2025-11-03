package views;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import database.DatabaseConnection;

public class PaymentFrame extends Frame {
    private int loanId;
    private Label lblLoanInfo, lblBalance;
    private TextField tfAmount, tfDate;
    private Choice choiceMethod;
    private TextArea taRemarks;
    private Button btnPay, btnCancel;
    
    public PaymentFrame(int loanId) {
        this.loanId = loanId;
        setTitle("Make Payment - Loan #" + loanId);
        setSize(500, 400);
        setLayout(null);
        setLocationRelativeTo(null);
        
        Label lblTitle = new Label("Payment Details", Label.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBounds(150, 40, 200, 30);
        
        lblLoanInfo = new Label();
        lblLoanInfo.setBounds(50, 80, 400, 25);
        
        lblBalance = new Label();
        lblBalance.setBounds(50, 110, 400, 25);
        lblBalance.setForeground(Color.RED);
        
        Label lblAmount = new Label("Payment Amount:");
        lblAmount.setBounds(50, 150, 120, 25);
        tfAmount = new TextField();
        tfAmount.setBounds(180, 150, 150, 25);
        
        Label lblDate = new Label("Payment Date:");
        lblDate.setBounds(50, 190, 120, 25);
        tfDate = new TextField();
        tfDate.setBounds(180, 190, 150, 25);
        tfDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        
        Label lblMethod = new Label("Payment Method:");
        lblMethod.setBounds(50, 230, 120, 25);
        choiceMethod = new Choice();
        choiceMethod.setBounds(180, 230, 150, 25);
        choiceMethod.add("Cash");
        choiceMethod.add("Bank Transfer");
        choiceMethod.add("Check");
        choiceMethod.add("Online");
        
        Label lblRemarks = new Label("Remarks:");
        lblRemarks.setBounds(50, 270, 120, 25);
        taRemarks = new TextArea();
        taRemarks.setBounds(180, 270, 250, 60);
        
        btnPay = new Button("Make Payment");
        btnPay.setBounds(150, 350, 100, 30);
        btnPay.addActionListener(e -> makePayment());
        
        btnCancel = new Button("Cancel");
        btnCancel.setBounds(270, 350, 80, 30);
        btnCancel.addActionListener(e -> dispose());
        
        add(lblTitle);
        add(lblLoanInfo);
        add(lblBalance);
        add(lblAmount); add(tfAmount);
        add(lblDate); add(tfDate);
        add(lblMethod); add(choiceMethod);
        add(lblRemarks); add(taRemarks);
        add(btnPay); add(btnCancel);
        
        loadLoanInfo();
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }
    
    private void loadLoanInfo() {
        String sql = "SELECT l.*, c.first_name, c.last_name " +
                    "FROM loans l JOIN customers c ON l.customer_id = c.customer_id " +
                    "WHERE l.loan_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            
            pst.setInt(1, loanId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                String info = "Customer: " + rs.getString("first_name") + " " + 
                             rs.getString("last_name") + " | Amount: $" + 
                             rs.getDouble("loan_amount");
                lblLoanInfo.setText(info);
                
                // Calculate balance
                double totalPaid = getTotalPaid();
                double loanAmount = rs.getDouble("loan_amount");
                double rate = rs.getDouble("interest_rate") / 100 / 12;
                int term = rs.getInt("loan_term");
                
                double emi = (loanAmount * rate * Math.pow(1 + rate, term)) / 
                           (Math.pow(1 + rate, term) - 1);
                double totalPayable = emi * term;
                double balance = totalPayable - totalPaid;
                
                lblBalance.setText("Balance: $" + String.format("%.2f", balance) + 
                                 " | EMI: $" + String.format("%.2f", emi));
                tfAmount.setText(String.format("%.2f", emi));
            }
        } catch (SQLException e) {
            showMessage("Error: " + e.getMessage());
        }
    }
    
    private double getTotalPaid() {
        double total = 0;
        String sql = "SELECT SUM(payment_amount) as total FROM payments WHERE loan_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            
            pst.setInt(1, loanId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                total = rs.getDouble("total");
            }
        } catch (SQLException e) {
            showMessage("Error: " + e.getMessage());
        }
        
        return total;
    }
    
    private void makePayment() {
        try {
            String sql = "INSERT INTO payments (loan_id, payment_date, payment_amount, payment_method, remarks) VALUES (?, ?, ?, ?, ?)";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql)) {
                
                pst.setInt(1, loanId);
                pst.setDate(2, Date.valueOf(tfDate.getText()));
                pst.setDouble(3, Double.parseDouble(tfAmount.getText()));
                pst.setString(4, choiceMethod.getSelectedItem());
                pst.setString(5, taRemarks.getText());
                
                pst.executeUpdate();
                showMessage("Payment recorded successfully!");
                dispose();
            }
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage());
        }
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

