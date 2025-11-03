package views;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DatabaseConnection;

public class ApplyLoanFrame extends Frame {
    private int customerId;
    private TextField tfLoanAmount, tfLoanTerm, tfPurpose;
    private TextField tfMonthlyIncome, tfEmployer;
    private TextArea taRemarks;
    private Label lblEMI, lblTotalAmount, lblInterestRate;
    private Button btnCalculate, btnApply, btnCancel;
    private double interestRate = 12.0; // Default interest rate
    
    public ApplyLoanFrame(int customerId) {
        this.customerId = customerId;
        setTitle("Loan Application Form");
        setSize(650, 550);
        setLayout(null);
        setLocationRelativeTo(null);
        setBackground(Color.WHITE);
        
        // Title
        Label lblTitle = new Label("New Loan Application", Label.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setBounds(200, 40, 250, 30);
        lblTitle.setForeground(new Color(33, 150, 243));
        
        // Application Details Section
        Label lblAppSection = new Label("Loan Details:");
        lblAppSection.setFont(new Font("Arial", Font.BOLD, 14));
        lblAppSection.setBounds(50, 90, 150, 25);
        
        Label lblAmount = new Label("Loan Amount ($):");
        lblAmount.setBounds(50, 120, 120, 25);
        tfLoanAmount = new TextField();
        tfLoanAmount.setBounds(180, 120, 150, 25);
        
        Label lblTerm = new Label("Term (months):");
        lblTerm.setBounds(50, 160, 120, 25);
        tfLoanTerm = new TextField();
        tfLoanTerm.setBounds(180, 160, 150, 25);
        
        Label lblPurpose = new Label("Loan Purpose:");
        lblPurpose.setBounds(50, 200, 120, 25);
        tfPurpose = new TextField();
        tfPurpose.setBounds(180, 200, 400, 25);
        
        // Applicant Details Section
        Label lblAppDetailsSection = new Label("Applicant Details:");
        lblAppDetailsSection.setFont(new Font("Arial", Font.BOLD, 14));
        lblAppDetailsSection.setBounds(50, 240, 150, 25);
        
        Label lblIncome = new Label("Monthly Income ($):");
        lblIncome.setBounds(50, 270, 120, 25);
        tfMonthlyIncome = new TextField();
        tfMonthlyIncome.setBounds(180, 270, 150, 25);
        
        Label lblEmployer = new Label("Employer:");
        lblEmployer.setBounds(50, 310, 120, 25);
        tfEmployer = new TextField();
        tfEmployer.setBounds(180, 310, 400, 25);
        
        Label lblRemarks = new Label("Additional Info:");
        lblRemarks.setBounds(50, 350, 120, 25);
        taRemarks = new TextArea();
        taRemarks.setBounds(180, 350, 400, 60);
        
        // Calculation Display
        Panel calcPanel = new Panel();
        calcPanel.setBounds(350, 100, 250, 120);
        calcPanel.setBackground(new Color(245, 245, 245));
        calcPanel.setLayout(null);
        
        lblInterestRate = new Label("Interest Rate: " + interestRate + "% p.a.");
        lblInterestRate.setBounds(10, 10, 230, 25);
        lblInterestRate.setFont(new Font("Arial", Font.BOLD, 12));
        
        lblEMI = new Label("Monthly EMI: $0.00");
        lblEMI.setBounds(10, 40, 230, 25);
        lblEMI.setForeground(new Color(0, 128, 0));
        lblEMI.setFont(new Font("Arial", Font.BOLD, 14));
        
        lblTotalAmount = new Label("Total Payable: $0.00");
        lblTotalAmount.setBounds(10, 70, 230, 25);
        lblTotalAmount.setForeground(new Color(255, 87, 34));
        lblTotalAmount.setFont(new Font("Arial", Font.BOLD, 12));
        
        calcPanel.add(lblInterestRate);
        calcPanel.add(lblEMI);
        calcPanel.add(lblTotalAmount);
        
        // Buttons
        btnCalculate = new Button("Calculate EMI");
        btnCalculate.setBounds(180, 430, 100, 30);
        btnCalculate.setBackground(new Color(33, 150, 243));
        btnCalculate.setForeground(Color.WHITE);
        btnCalculate.addActionListener(e -> calculateEMI());
        
        btnApply = new Button("Submit Application");
        btnApply.setBounds(300, 430, 130, 30);
        btnApply.setBackground(new Color(76, 175, 80));
        btnApply.setForeground(Color.WHITE);
        btnApply.addActionListener(e -> submitApplication());
        
        btnCancel = new Button("Cancel");
        btnCancel.setBounds(450, 430, 80, 30);
        btnCancel.setBackground(new Color(244, 67, 54));
        btnCancel.setForeground(Color.WHITE);
        btnCancel.addActionListener(e -> dispose());
        
        // Info Label
        Label lblInfo = new Label("* All loan applications are subject to approval");
        lblInfo.setBounds(50, 480, 300, 20);
        lblInfo.setForeground(Color.GRAY);
        lblInfo.setFont(new Font("Arial", Font.ITALIC, 11));
        
        // Add all components
        add(lblTitle);
        add(lblAppSection);
        add(lblAmount); add(tfLoanAmount);
        add(lblTerm); add(tfLoanTerm);
        add(lblPurpose); add(tfPurpose);
        add(lblAppDetailsSection);
        add(lblIncome); add(tfMonthlyIncome);
        add(lblEmployer); add(tfEmployer);
        add(lblRemarks); add(taRemarks);
        add(calcPanel);
        add(btnCalculate); add(btnApply); add(btnCancel);
        add(lblInfo);
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }
    
    private void calculateEMI() {
        try {
            double principal = Double.parseDouble(tfLoanAmount.getText());
            double monthlyRate = interestRate / 100 / 12;
            int term = Integer.parseInt(tfLoanTerm.getText());
            
            double emi = (principal * monthlyRate * Math.pow(1 + monthlyRate, term)) / 
                        (Math.pow(1 + monthlyRate, term) - 1);
            
            double totalAmount = emi * term;
            double totalInterest = totalAmount - principal;
            
            lblEMI.setText("Monthly EMI: $" + String.format("%.2f", emi));
            lblTotalAmount.setText("Total Payable: $" + String.format("%.2f", totalAmount));
            
        } catch (NumberFormatException e) {
            showMessage("Please enter valid numeric values!");
        }
    }
    
    private void submitApplication() {
        // Validate required fields
        if (tfLoanAmount.getText().isEmpty() || tfLoanTerm.getText().isEmpty() ||
            tfPurpose.getText().isEmpty() || tfMonthlyIncome.getText().isEmpty()) {
            showMessage("Please fill all required fields!");
            return;
        }
        
        try {
            String sql = "INSERT INTO loan_applications (customer_id, loan_amount, interest_rate, " +
                        "loan_term, purpose, monthly_income, employer, remarks, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                
                pst.setInt(1, customerId);
                pst.setDouble(2, Double.parseDouble(tfLoanAmount.getText()));
                pst.setDouble(3, interestRate);
                pst.setInt(4, Integer.parseInt(tfLoanTerm.getText()));
                pst.setString(5, tfPurpose.getText());
                pst.setDouble(6, Double.parseDouble(tfMonthlyIncome.getText()));
                pst.setString(7, tfEmployer.getText());
                pst.setString(8, taRemarks.getText());
                
                pst.executeUpdate();
                
                ResultSet rs = pst.getGeneratedKeys();
                if (rs.next()) {
                    int applicationId = rs.getInt(1);
                    showSuccessDialog(applicationId);
                }
                
            }
        } catch (SQLException e) {
            showMessage("Error submitting application: " + e.getMessage());
        } catch (NumberFormatException e) {
            showMessage("Please enter valid numeric values!");
        }
    }
    
    private void showSuccessDialog(int applicationId) {
        Dialog dialog = new Dialog(this, "Application Submitted", true);
        dialog.setLayout(null);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        
        Label lblSuccess = new Label("Application Submitted Successfully!", Label.CENTER);
        lblSuccess.setBounds(50, 50, 300, 25);
        lblSuccess.setFont(new Font("Arial", Font.BOLD, 14));
        lblSuccess.setForeground(new Color(76, 175, 80));
        
        Label lblAppId = new Label("Application ID: #" + applicationId, Label.CENTER);
        lblAppId.setBounds(50, 80, 300, 25);
        
        Label lblInfo = new Label("You will be notified once reviewed.", Label.CENTER);
        lblInfo.setBounds(50, 110, 300, 25);
        
        Button btnOK = new Button("OK");
        btnOK.setBounds(160, 150, 80, 30);
        btnOK.addActionListener(e -> {
            dialog.dispose();
            dispose();
        });
        
        dialog.add(lblSuccess);
        dialog.add(lblAppId);
        dialog.add(lblInfo);
        dialog.add(btnOK);
        dialog.setVisible(true);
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
