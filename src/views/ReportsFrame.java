package views;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DatabaseConnection;

public class ReportsFrame extends Frame {
    private TextArea taReport;
    private Choice choiceReportType;
    private Button btnGenerate, btnPrint, btnClose;
    
    public ReportsFrame() {
        setTitle("Reports");
        setSize(700, 500);
        setLayout(null);
        setLocationRelativeTo(null);
        
        Label lblTitle = new Label("Generate Reports", Label.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBounds(250, 40, 200, 30);
        
        Label lblType = new Label("Report Type:");
        lblType.setBounds(50, 90, 100, 25);
        
        choiceReportType = new Choice();
        choiceReportType.setBounds(160, 90, 200, 25);
        choiceReportType.add("All Active Loans");
        choiceReportType.add("Overdue Loans");
        choiceReportType.add("Customer Summary");
        choiceReportType.add("Payment History");
        choiceReportType.add("Monthly Collection");
        
        btnGenerate = new Button("Generate Report");
        btnGenerate.setBounds(380, 90, 120, 25);
        btnGenerate.addActionListener(e -> generateReport());
        
        taReport = new TextArea();
        taReport.setBounds(50, 130, 600, 300);
        taReport.setEditable(false);
        taReport.setFont(new Font("Courier", Font.PLAIN, 12));
        
        btnPrint = new Button("Print");
        btnPrint.setBounds(250, 450, 80, 30);
        
        btnClose = new Button("Close");
        btnClose.setBounds(350, 450, 80, 30);
        btnClose.addActionListener(e -> dispose());
        
        add(lblTitle);
        add(lblType);
        add(choiceReportType);
        add(btnGenerate);
        add(taReport);
        add(btnPrint);
        add(btnClose);
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }
    
    private void generateReport() {
        String reportType = choiceReportType.getSelectedItem();
        String report = "";
        
        switch (reportType) {
            case "All Active Loans":
                report = generateActiveLoansReport();
                break;
            case "Customer Summary":
                report = generateCustomerSummaryReport();
                break;
            case "Payment History":
                report = generatePaymentHistoryReport();
                break;
            case "Monthly Collection":
                report = generateMonthlyCollectionReport();
                break;
            default:
                report = "Report not implemented yet.";
        }
        
        taReport.setText(report);
    }
    
    private String generateActiveLoansReport() {
        StringBuilder report = new StringBuilder();
        report.append("ACTIVE LOANS REPORT\n");
        report.append("Generated: ").append(new java.util.Date()).append("\n");
        report.append("=" .repeat(80)).append("\n\n");
        report.append(String.format("%-10s %-25s %-15s %-10s %-10s %-10s%n",
                     "Loan ID", "Customer Name", "Amount", "Rate %", "Term", "EMI"));
        report.append("-" .repeat(80)).append("\n");
        
        String sql = "SELECT l.*, c.first_name, c.last_name FROM loans l " +
                    "JOIN customers c ON l.customer_id = c.customer_id " +
                    "WHERE l.status = 'ACTIVE'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            double totalLoanAmount = 0;
            int count = 0;
            
            while (rs.next()) {
                double principal = rs.getDouble("loan_amount");
                double rate = rs.getDouble("interest_rate") / 100 / 12;
                int term = rs.getInt("loan_term");
                
                double emi = (principal * rate * Math.pow(1 + rate, term)) / 
                           (Math.pow(1 + rate, term) - 1);
                
                report.append(String.format("%-10d %-25s $%-14.2f %-10.2f %-10d $%-10.2f%n",
                             rs.getInt("loan_id"),
                             rs.getString("first_name") + " " + rs.getString("last_name"),
                             principal,
                             rs.getDouble("interest_rate"),
                             term,
                             emi));
                
                totalLoanAmount += principal;
                count++;
            }
            
            report.append("-" .repeat(80)).append("\n");
            report.append(String.format("Total Active Loans: %d%n", count));
            report.append(String.format("Total Loan Amount: $%.2f%n", totalLoanAmount));
            
        } catch (SQLException e) {
            report.append("Error generating report: ").append(e.getMessage());
        }
        
        return report.toString();
    }
    
    private String generateCustomerSummaryReport() {
    StringBuilder report = new StringBuilder();
    report.append("CUSTOMER SUMMARY REPORT\n");
    report.append("Generated: ").append(new java.util.Date()).append("\n");
    report.append("=" .repeat(80)).append("\n\n");
    
    String sql = "SELECT c.*, COUNT(l.loan_id) as loan_count, " +
                "SUM(l.loan_amount) as total_borrowed " +
                "FROM customers c " +
                "LEFT JOIN loans l ON c.customer_id = l.customer_id " +
                "GROUP BY c.customer_id";
    
    try (Connection conn = DatabaseConnection.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {
        
        report.append(String.format("%-20s %-30s %-15s %-15s%n",
                     "Customer Name", "Email", "Loans", "Total Borrowed"));
        report.append("-" .repeat(80)).append("\n");
        
        int totalCustomers = 0;
        double grandTotal = 0;
        
        while (rs.next()) {
            String name = rs.getString("first_name") + " " + rs.getString("last_name");
            report.append(String.format("%-20s %-30s %-15d $%-14.2f%n",
                         name,
                         rs.getString("email"),
                         rs.getInt("loan_count"),
                         rs.getDouble("total_borrowed")));
            
            totalCustomers++;
            grandTotal += rs.getDouble("total_borrowed");
        }
        
        report.append("-" .repeat(80)).append("\n");
        report.append(String.format("Total Customers: %d%n", totalCustomers));
        report.append(String.format("Total Amount Borrowed: $%.2f%n", grandTotal));
        
    } catch (SQLException e) {
        report.append("Error: ").append(e.getMessage());
    }
    
    return report.toString();
}

private String generatePaymentHistoryReport() {
    StringBuilder report = new StringBuilder();
    report.append("PAYMENT HISTORY REPORT\n");
    report.append("Generated: ").append(new java.util.Date()).append("\n");
    report.append("=" .repeat(80)).append("\n\n");
    
    String sql = "SELECT p.*, l.loan_amount, c.first_name, c.last_name " +
                "FROM payments p " +
                "JOIN loans l ON p.loan_id = l.loan_id " +
                "JOIN customers c ON l.customer_id = c.customer_id " +
                "ORDER BY p.payment_date DESC";
    
    try (Connection conn = DatabaseConnection.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {
        
        report.append(String.format("%-12s %-20s %-15s %-15s %-15s%n",
                     "Date", "Customer", "Loan Amount", "Payment", "Method"));
        report.append("-" .repeat(80)).append("\n");
        
        double totalPayments = 0;
        
        while (rs.next()) {
            String name = rs.getString("first_name") + " " + rs.getString("last_name");
            report.append(String.format("%-12s %-20s $%-14.2f $%-14.2f %-15s%n",
                         rs.getDate("payment_date"),
                         name,
                         rs.getDouble("loan_amount"),
                         rs.getDouble("payment_amount"),
                         rs.getString("payment_method")));
            
            totalPayments += rs.getDouble("payment_amount");
        }
        
        report.append("-" .repeat(80)).append("\n");
        report.append(String.format("Total Payments Collected: $%.2f%n", totalPayments));
        
    } catch (SQLException e) {
        report.append("Error: ").append(e.getMessage());
    }
    
    return report.toString();
}

private String generateMonthlyCollectionReport() {
    StringBuilder report = new StringBuilder();
    report.append("MONTHLY COLLECTION REPORT\n");
    report.append("Generated: ").append(new java.util.Date()).append("\n");
    report.append("=" .repeat(80)).append("\n\n");
    
    String sql = "SELECT YEAR(payment_date) as year, MONTH(payment_date) as month, " +
                "COUNT(*) as payment_count, SUM(payment_amount) as total " +
                "FROM payments " +
                "GROUP BY YEAR(payment_date), MONTH(payment_date) " +
                "ORDER BY year DESC, month DESC";
    
    try (Connection conn = DatabaseConnection.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {
        
        report.append(String.format("%-10s %-15s %-20s%n",
                     "Month", "Payments", "Total Collected"));
        report.append("-" .repeat(50)).append("\n");
        
        double grandTotal = 0;
        
        while (rs.next()) {
            String monthYear = rs.getInt("month") + "/" + rs.getInt("year");
            report.append(String.format("%-10s %-15d $%-19.2f%n",
                         monthYear,
                         rs.getInt("payment_count"),
                         rs.getDouble("total")));
            
            grandTotal += rs.getDouble("total");
        }
        
        report.append("-" .repeat(50)).append("\n");
        report.append(String.format("Grand Total: $%.2f%n", grandTotal));
        
    } catch (SQLException e) {
        report.append("Error: ").append(e.getMessage());
    }
    
    return report.toString();
}
}