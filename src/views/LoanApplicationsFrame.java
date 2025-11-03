package views;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import database.DatabaseConnection;

public class LoanApplicationsFrame extends Frame {
    private List applicationList;
    private TextArea taApplicationDetails;
    private Button btnApprove, btnReject, btnRefresh;
    private Choice choiceFilter;
    
    public LoanApplicationsFrame() {
        setTitle("Loan Applications Management");
        setSize(800, 600);
        setLayout(null);
        setLocationRelativeTo(null);
        
        Label lblTitle = new Label("Loan Applications", Label.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setBounds(250, 40, 300, 30);
        
        // Filter
        Label lblFilter = new Label("Filter:");
        lblFilter.setBounds(50, 80, 50, 25);
        
        choiceFilter = new Choice();
        choiceFilter.setBounds(110, 80, 150, 25);
        choiceFilter.add("All Applications");
        choiceFilter.add("Pending");
        choiceFilter.add("Approved");
        choiceFilter.add("Rejected");
        choiceFilter.addItemListener(e -> loadApplications());
        
        // Applications List
        Label lblList = new Label("Applications:");
        lblList.setBounds(50, 120, 100, 25);
        
        applicationList = new List();
        applicationList.setBounds(50, 150, 700, 200);
        applicationList.addItemListener(e -> showApplicationDetails());
        
        // Details Area
        Label lblDetails = new Label("Application Details:");
        lblDetails.setBounds(50, 360, 150, 25);
        
        taApplicationDetails = new TextArea();
        taApplicationDetails.setBounds(50, 390, 700, 150);
        taApplicationDetails.setEditable(false);
        
        // Buttons
        btnApprove = new Button("Approve");
        btnApprove.setBounds(250, 550, 100, 30);
        btnApprove.setBackground(new Color(76, 175, 80));
        btnApprove.setForeground(Color.WHITE);
        btnApprove.addActionListener(e -> processApplication("APPROVED"));
        
        btnReject = new Button("Reject");
        btnReject.setBounds(370, 550, 100, 30);
        btnReject.setBackground(new Color(244, 67, 54));
        btnReject.setForeground(Color.WHITE);
        btnReject.addActionListener(e -> processApplication("REJECTED"));
        
        btnRefresh = new Button("Refresh");
        btnRefresh.setBounds(490, 550, 80, 30);
        btnRefresh.addActionListener(e -> loadApplications());
        
        // Add components
        add(lblTitle);
        add(lblFilter); add(choiceFilter);
        add(lblList); add(applicationList);
        add(lblDetails); add(taApplicationDetails);
        add(btnApprove); add(btnReject); add(btnRefresh);
        
        loadApplications();
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }
    
    private void loadApplications() {
        applicationList.removeAll();
        String filter = choiceFilter.getSelectedItem();
        
        String sql = "SELECT la.*, c.first_name, c.last_name " +
                    "FROM loan_applications la " +
                    "JOIN customers c ON la.customer_id = c.customer_id";
        
        if (!filter.equals("All Applications")) {
            sql += " WHERE la.status = '" + filter.toUpperCase() + "'";
        }
        
        sql += " ORDER BY la.applied_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String app = "App #" + rs.getInt("application_id") + 
                            " - " + rs.getString("first_name") + " " + rs.getString("last_name") +
                            " - $" + rs.getDouble("loan_amount") +
                            " - " + rs.getString("status") +
                            " - " + rs.getDate("applied_date");
                applicationList.add(app);
            }
            
            if (applicationList.getItemCount() == 0) {
                applicationList.add("No applications found");
            }
            
        } catch (SQLException e) {
            showMessage("Error loading applications: " + e.getMessage());
        }
    }
    
    private void showApplicationDetails() {
        String selected = applicationList.getSelectedItem();
        if (selected != null && !selected.equals("No applications found")) {
            int appId = Integer.parseInt(selected.split("#")[1].split(" ")[0]);
            
            String sql = "SELECT la.*, c.* FROM loan_applications la " +
                        "JOIN customers c ON la.customer_id = c.customer_id " +
                        "WHERE la.application_id = ?";
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql)) {
                
                pst.setInt(1, appId);
                ResultSet rs = pst.executeQuery();
                
                if (rs.next()) {
                    // Calculate EMI
                    double principal = rs.getDouble("loan_amount");
                    double rate = rs.getDouble("interest_rate") / 100 / 12;
                    int term = rs.getInt("loan_term");
                    double emi = (principal * rate * Math.pow(1 + rate, term)) / 
                               (Math.pow(1 + rate, term) - 1);
                    
                    String details = "APPLICATION DETAILS\n" +
                                   "==================\n" +
                                   "Application ID: " + rs.getInt("application_id") + "\n" +
                                   "Customer: " + rs.getString("first_name") + " " + rs.getString("last_name") + "\n" +
                                   "Email: " + rs.getString("email") + "\n" +
                                   "Phone: " + rs.getString("phone") + "\n\n" +
                                   "LOAN DETAILS\n" +
                                   "============\n" +
                                   "Amount Requested: $" + principal + "\n" +
                                   "Interest Rate: " + rs.getDouble("interest_rate") + "% p.a.\n" +
                                   "Term: " + term + " months\n" +
                                   "Monthly EMI: $" + String.format("%.2f", emi) + "\n" +
                                   "Purpose: " + rs.getString("purpose") + "\n\n" +
                                   "FINANCIAL INFO\n" +
                                   "==============\n" +
                                   "Monthly Income: $" + rs.getDouble("monthly_income") + "\n" +
                                   "Employer: " + rs.getString("employer") + "\n" +
                                   "Debt-to-Income Ratio: " + String.format("%.2f%%", (emi/rs.getDouble("monthly_income")*100)) + "\n\n" +
                                   "Status: " + rs.getString("status") + "\n" +
                                   "Applied Date: " + rs.getTimestamp("applied_date");
                    
                    if (rs.getString("reviewed_date") != null) {
                        details += "\nReviewed Date: " + rs.getTimestamp("reviewed_date");
                        details += "\nReviewed By: " + rs.getString("reviewed_by");
                    }
                    
                    if (rs.getString("rejection_reason") != null) {
                        details += "\nRejection Reason: " + rs.getString("rejection_reason");
                    }
                    
                    taApplicationDetails.setText(details);
                    
                    // Enable/disable buttons based on status
                    String status = rs.getString("status");
                    btnApprove.setEnabled(status.equals("PENDING"));
                    btnReject.setEnabled(status.equals("PENDING"));
                }
            } catch (SQLException e) {
                taApplicationDetails.setText("Error: " + e.getMessage());
            }
        }
    }
    
    private void processApplication(String decision) {
        String selected = applicationList.getSelectedItem();
        if (selected == null || selected.equals("No applications found")) {
            showMessage("Please select an application!");
            return;
        }
        
        int appId = Integer.parseInt(selected.split("#")[1].split(" ")[0]);
        
        if (decision.equals("APPROVED")) {
            approveApplication(appId);
        } else {
            rejectApplication(appId);
        }
    }
    
    private void approveApplication(int applicationId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            // Get application details
            PreparedStatement pst1 = conn.prepareStatement(
                "SELECT * FROM loan_applications WHERE application_id = ?");
            pst1.setInt(1, applicationId);
            ResultSet rs = pst1.executeQuery();
            
            if (rs.next()) {
                // Create loan record
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Calendar cal = Calendar.getInstance();
                String startDate = sdf.format(cal.getTime());
                cal.add(Calendar.MONTH, rs.getInt("loan_term"));
                String endDate = sdf.format(cal.getTime());
                
                PreparedStatement pst2 = conn.prepareStatement(
                    "INSERT INTO loans (customer_id, loan_amount, interest_rate, loan_term, " +
                    "start_date, end_date, status, application_id) VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE', ?)");
                
                pst2.setInt(1, rs.getInt("customer_id"));
                pst2.setDouble(2, rs.getDouble("loan_amount"));
                pst2.setDouble(3, rs.getDouble("interest_rate"));
                pst2.setInt(4, rs.getInt("loan_term"));
                pst2.setDate(5, Date.valueOf(startDate));
                pst2.setDate(6, Date.valueOf(endDate));
                pst2.setInt(7, applicationId);
                pst2.executeUpdate();
                
                // Update application status
                PreparedStatement pst3 = conn.prepareStatement(
                    "UPDATE loan_applications SET status = 'APPROVED', reviewed_date = NOW(), " +
                    "reviewed_by = 'admin' WHERE application_id = ?");
                pst3.setInt(1, applicationId);
                pst3.executeUpdate();
                
                conn.commit();
                showMessage("Loan application approved successfully!");
                loadApplications();
            }
        } catch (SQLException e) {
            showMessage("Error approving application: " + e.getMessage());
        }
    }
    
    private void rejectApplication(int applicationId) {
        // Show rejection reason dialog
        Dialog dialog = new Dialog(this, "Rejection Reason", true);
        dialog.setLayout(null);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        
        Label lblReason = new Label("Please provide rejection reason:");
        lblReason.setBounds(50, 50, 300, 25);
        
        TextArea taReason = new TextArea();
        taReason.setBounds(50, 80, 300, 60);
        
        Button btnSubmit = new Button("Submit");
        btnSubmit.setBounds(120, 150, 80, 30);
        btnSubmit.addActionListener(e -> {
            String reason = taReason.getText();
            if (reason.isEmpty()) {
                showMessage("Please provide a reason!");
                return;
            }
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(
                     "UPDATE loan_applications SET status = 'REJECTED', reviewed_date = NOW(), " +
                     "reviewed_by = 'admin', rejection_reason = ? WHERE application_id = ?")) {
                
                pst.setString(1, reason);
                pst.setInt(2, applicationId);
                pst.executeUpdate();
                
                dialog.dispose();
                showMessage("Application rejected!");
                loadApplications();
                
            } catch (SQLException ex) {
                showMessage("Error: " + ex.getMessage());
            }
        });
        
        Button btnCancel = new Button("Cancel");
        btnCancel.setBounds(220, 150, 80, 30);
        btnCancel.addActionListener(e -> dialog.dispose());
        
        dialog.add(lblReason);
        dialog.add(taReason);
        dialog.add(btnSubmit);
        dialog.add(btnCancel);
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
