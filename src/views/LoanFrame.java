package views;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import database.DatabaseConnection;

public class LoanFrame extends Frame {
    private Choice choiceCustomer;
    private TextField tfLoanAmount, tfInterestRate, tfLoanTerm;
    private TextField tfStartDate, tfEndDate, tfEMI;
    private Button btnCalculate, btnSave, btnClear, btnView;
    private TextArea taLoanDetails;
    
    public LoanFrame() {
        setTitle("Loan Management");
        setSize(600, 500);
        setLayout(null);
        setLocationRelativeTo(null);
        
        Label lblTitle = new Label("New Loan Application", Label.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBounds(200, 40, 200, 30);
        
        // Customer Selection
        Label lblCustomer = new Label("Select Customer:");
        lblCustomer.setBounds(50, 90, 120, 25);
        choiceCustomer = new Choice();
        choiceCustomer.setBounds(180, 90, 350, 25);
        loadCustomers();
        
        // Loan Details
        Label lblAmount = new Label("Loan Amount:");
        lblAmount.setBounds(50, 130, 120, 25);
        tfLoanAmount = new TextField();
        tfLoanAmount.setBounds(180, 130, 150, 25);
        
        Label lblRate = new Label("Interest Rate (%):");
        lblRate.setBounds(50, 170, 120, 25);
        tfInterestRate = new TextField();
        tfInterestRate.setBounds(180, 170, 150, 25);
        
        Label lblTerm = new Label("Loan Term (months):");
        lblTerm.setBounds(50, 210, 120, 25);
        tfLoanTerm = new TextField();
        tfLoanTerm.setBounds(180, 210, 150, 25);
        
        Label lblStartDate = new Label("Start Date:");
        lblStartDate.setBounds(50, 250, 120, 25);
        tfStartDate = new TextField();
        tfStartDate.setBounds(180, 250, 150, 25);
        tfStartDate.setText(getCurrentDate());
        
        Label lblEndDate = new Label("End Date:");
        lblEndDate.setBounds(350, 250, 80, 25);
        tfEndDate = new TextField();
        tfEndDate.setBounds(430, 250, 100, 25);
        tfEndDate.setEditable(false);
        
        Label lblEMI = new Label("Monthly EMI:");
        lblEMI.setBounds(350, 130, 80, 25);
        tfEMI = new TextField();
        tfEMI.setBounds(430, 130, 100, 25);
        tfEMI.setEditable(false);
        
        // Buttons
        btnCalculate = new Button("Calculate");
        btnCalculate.setBounds(350, 170, 80, 30);
        btnCalculate.addActionListener(e -> calculateLoan());
        
        btnSave = new Button("Save Loan");
        btnSave.setBounds(150, 300, 100, 30);
        btnSave.addActionListener(e -> saveLoan());
        
        btnView = new Button("View Loans");
        btnView.setBounds(270, 300, 100, 30);
        btnView.addActionListener(e -> viewLoans());
        
        btnClear = new Button("Clear");
        btnClear.setBounds(390, 300, 80, 30);
        btnClear.addActionListener(e -> clearFields());
        
        // Loan Details Display
        Label lblDetails = new Label("Loan Summary:");
        lblDetails.setBounds(50, 340, 100, 25);
        taLoanDetails = new TextArea();
        taLoanDetails.setBounds(50, 370, 500, 100);
        taLoanDetails.setEditable(false);
        
        // Add all components
        add(lblTitle);
        add(lblCustomer); add(choiceCustomer);
        add(lblAmount); add(tfLoanAmount);
        add(lblRate); add(tfInterestRate);
        add(lblTerm); add(tfLoanTerm);
        add(lblStartDate); add(tfStartDate);
        add(lblEndDate); add(tfEndDate);
        add(lblEMI); add(tfEMI);
        add(btnCalculate); add(btnSave);
        add(btnView); add(btnClear);
        add(lblDetails); add(taLoanDetails);
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }
    
    private void loadCustomers() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT customer_id, first_name, last_name FROM customers")) {
            
            choiceCustomer.add("-- Select Customer --");
            while (rs.next()) {
                String customer = rs.getInt("customer_id") + " - " + 
                                rs.getString("first_name") + " " + 
                                rs.getString("last_name");
                choiceCustomer.add(customer);
            }
        } catch (SQLException e) {
            showMessage("Error loading customers: " + e.getMessage());
        }
    }
    
    private void calculateLoan() {
        try {
            double principal = Double.parseDouble(tfLoanAmount.getText());
            double rate = Double.parseDouble(tfInterestRate.getText()) / 100 / 12;
            int term = Integer.parseInt(tfLoanTerm.getText());
            
            // Calculate EMI
            double emi = (principal * rate * Math.pow(1 + rate, term)) / 
                        (Math.pow(1 + rate, term) - 1);
            
            tfEMI.setText(String.format("%.2f", emi));
            
            // Calculate end date
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH, term);
            tfEndDate.setText(sdf.format(cal.getTime()));
            
            // Show loan summary
            double totalAmount = emi * term;
            double totalInterest = totalAmount - principal;
            
            String summary = "Loan Summary:\n" +
                           "Principal Amount: $" + String.format("%.2f", principal) + "\n" +
                           "Monthly EMI: $" + String.format("%.2f", emi) + "\n" +
                           "Total Amount: $" + String.format("%.2f", totalAmount) + "\n" +
                           "Total Interest: $" + String.format("%.2f", totalInterest) + "\n" +
                           "Interest Rate: " + tfInterestRate.getText() + "% per annum";
            
            taLoanDetails.setText(summary);
            
        } catch (NumberFormatException e) {
            showMessage("Please enter valid numeric values!");
        }
    }
    
    private void saveLoan() {
        if (choiceCustomer.getSelectedIndex() == 0) {
            showMessage("Please select a customer!");
            return;
        }
        
        try {
            String customerStr = choiceCustomer.getSelectedItem();
            int customerId = Integer.parseInt(customerStr.split(" - ")[0]);
            
            String sql = "INSERT INTO loans (customer_id, loan_amount, interest_rate, loan_term, start_date, end_date) VALUES (?, ?, ?, ?, ?, ?)";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql)) {
                
                pst.setInt(1, customerId);
                pst.setDouble(2, Double.parseDouble(tfLoanAmount.getText()));
                pst.setDouble(3, Double.parseDouble(tfInterestRate.getText()));
                pst.setInt(4, Integer.parseInt(tfLoanTerm.getText()));
                pst.setDate(5, Date.valueOf(tfStartDate.getText()));
                pst.setDate(6, Date.valueOf(tfEndDate.getText()));
                
                pst.executeUpdate();
                showMessage("Loan saved successfully!");
                clearFields();
            }
        } catch (Exception e) {
            showMessage("Error saving loan: " + e.getMessage());
        }
    }
    
    private void viewLoans() {
        new ViewLoansFrame().setVisible(true);
    }
    
    private void clearFields() {
        choiceCustomer.select(0);
        tfLoanAmount.setText("");
        tfInterestRate.setText("");
        tfLoanTerm.setText("");
        tfStartDate.setText(getCurrentDate());
        tfEndDate.setText("");
        tfEMI.setText("");
        taLoanDetails.setText("");
    }
    
    private String getCurrentDate() {
        return new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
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
