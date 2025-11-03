package views;

import database.DatabaseConnection;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class CustomerMainFrame extends Frame {
    private String username;
    private int customerId;
    
    public CustomerMainFrame(String username) {
        this.username = username;
        setTitle("Loan Management System - Customer Portal");
        setSize(800, 600);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        
        // Get customer ID from username
        getCustomerId();
        
        // Menu Bar
        MenuBar menuBar = new MenuBar();
        
        Menu fileMenu = new Menu("File");
        MenuItem exitItem = new MenuItem("Logout");
        exitItem.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        fileMenu.add(exitItem);
        
        Menu accountMenu = new Menu("My Account");
        MenuItem viewProfileItem = new MenuItem("View Profile");
        MenuItem viewLoansItem = new MenuItem("My Loans");
        MenuItem viewPaymentsItem = new MenuItem("My Payments");
        
        accountMenu.add(viewProfileItem);
        accountMenu.add(viewLoansItem);
        accountMenu.add(viewPaymentsItem);
        
        menuBar.add(fileMenu);
        menuBar.add(accountMenu);
        setMenuBar(menuBar);
        
        // Main Panel
        Panel mainPanel = new Panel();
        mainPanel.setLayout(new GridLayout(3, 2, 20, 20));
        mainPanel.setBackground(Color.LIGHT_GRAY);
        
        Button btnMyLoans = new Button("My Loans");
        btnMyLoans.setFont(new Font("Arial", Font.BOLD, 16));
        btnMyLoans.addActionListener(e -> new CustomerLoansFrame(customerId).setVisible(true));
        // Add new button in the grid
Button btnMyApplications = new Button("My Applications");
btnMyApplications.setFont(new Font("Arial", Font.BOLD, 16));
btnMyApplications.addActionListener(e -> new MyApplicationsFrame(customerId).setVisible(true));

// Replace one of the existing buttons or adjust the grid

        Button btnMyPayments = new Button("My Payments");
        btnMyPayments.setFont(new Font("Arial", Font.BOLD, 16));
        btnMyPayments.addActionListener(e -> new CustomerPaymentHistoryFrame(customerId).setVisible(true));
        
        Button btnApplyLoan = new Button("Apply for Loan");
        btnApplyLoan.setFont(new Font("Arial", Font.BOLD, 16));
       btnApplyLoan.addActionListener(e -> new ApplyLoanFrame(customerId).setVisible(true));
        
        Button btnProfile = new Button("My Profile");
        btnProfile.setFont(new Font("Arial", Font.BOLD, 16));
        btnProfile.addActionListener(e -> showCustomerProfile());
        
        mainPanel.add(btnMyLoans);
mainPanel.add(btnMyPayments);
mainPanel.add(btnApplyLoan);
mainPanel.add(btnMyApplications); // Add this button
mainPanel.add(btnProfile);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Status Bar
        Label statusBar = new Label("Welcome " + username + " - Customer Portal");
        statusBar.setBackground(Color.GRAY);
        statusBar.setForeground(Color.WHITE);
        add(statusBar, BorderLayout.SOUTH);
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
    }
    
    private void getCustomerId() {
    try (Connection conn = DatabaseConnection.getConnection()) {
        // First check if users table has customer_id column
        DatabaseMetaData meta = conn.getMetaData();
        ResultSet rsColumns = meta.getColumns(null, null, "users", "customer_id");
        
        if (rsColumns.next()) {
            // Column exists, use it
            PreparedStatement pst = conn.prepareStatement(
                "SELECT customer_id FROM users WHERE username = ?");
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                customerId = rs.getInt("customer_id");
                if (rs.wasNull() || customerId == 0) {
                    createCustomerForUser();
                }
            }
        } else {
            // Column doesn't exist, try to match by email
            PreparedStatement pst = conn.prepareStatement(
                "SELECT customer_id FROM customers WHERE email LIKE ? OR first_name = ?");
            pst.setString(1, "%" + username + "%");
            pst.setString(2, username);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                customerId = rs.getInt("customer_id");
            } else {
                // No customer found, create one
                createCustomerForUser();
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
        showMessage("Error getting customer information: " + e.getMessage());
        customerId = 0;
    }
}

private void createCustomerForUser() {
    Dialog dialog = new Dialog(this, "Create Customer Profile", true);
    dialog.setSize(450, 350);
    dialog.setLayout(null);
    dialog.setLocationRelativeTo(this);
    
    Label lblInfo = new Label("No customer profile found. Please create one:");
    lblInfo.setBounds(50, 50, 350, 25);
    lblInfo.setForeground(Color.RED);
    
    Label lblFirstName = new Label("First Name:");
    lblFirstName.setBounds(50, 90, 80, 25);
    TextField tfFirstName = new TextField();
    tfFirstName.setBounds(140, 90, 250, 25);
    
    Label lblLastName = new Label("Last Name:");
    lblLastName.setBounds(50, 130, 80, 25);
    TextField tfLastName = new TextField();
    tfLastName.setBounds(140, 130, 250, 25);
    
    Label lblEmail = new Label("Email:");
    lblEmail.setBounds(50, 170, 80, 25);
    TextField tfEmail = new TextField(username + "@email.com");
    tfEmail.setBounds(140, 170, 250, 25);
    
    Label lblPhone = new Label("Phone:");
    lblPhone.setBounds(50, 210, 80, 25);
    TextField tfPhone = new TextField();
    tfPhone.setBounds(140, 210, 250, 25);
    
    Label lblAddress = new Label("Address:");
    lblAddress.setBounds(50, 250, 80, 25);
    TextField tfAddress = new TextField();
    tfAddress.setBounds(140, 250, 250, 25);
    
    Button btnCreate = new Button("Create Profile");
    btnCreate.setBounds(140, 300, 100, 30);
    btnCreate.addActionListener(e -> {
        if (tfFirstName.getText().isEmpty() || tfLastName.getText().isEmpty()) {
            showMessage("Please fill in all required fields!");
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Insert customer
            PreparedStatement pst1 = conn.prepareStatement(
                "INSERT INTO customers (first_name, last_name, email, phone, address) VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS);
            
            pst1.setString(1, tfFirstName.getText());
            pst1.setString(2, tfLastName.getText());
            pst1.setString(3, tfEmail.getText());
            pst1.setString(4, tfPhone.getText());
            pst1.setString(5, tfAddress.getText());
            pst1.executeUpdate();
            
            ResultSet rs = pst1.getGeneratedKeys();
            if (rs.next()) {
                customerId = rs.getInt(1);
                
                // Try to update user with customer_id if column exists
                try {
                    PreparedStatement pst2 = conn.prepareStatement(
                        "UPDATE users SET customer_id = ? WHERE username = ?");
                    pst2.setInt(1, customerId);
                    pst2.setString(2, username);
                    pst2.executeUpdate();
                } catch (SQLException ex) {
                    // Column might not exist, continue anyway
                    System.out.println("Could not update user customer_id: " + ex.getMessage());
                }
            }
            
            dialog.dispose();
            showMessage("Customer profile created successfully!");
            
            // Refresh the main frame
            refreshCustomerInfo();
            
        } catch (SQLException ex) {
            showMessage("Error creating profile: " + ex.getMessage());
        }
    });
    
    Button btnCancel = new Button("Cancel");
    btnCancel.setBounds(260, 300, 80, 30);
    btnCancel.addActionListener(e -> {
        dialog.dispose();
        dispose();
        new LoginFrame().setVisible(true);
    });
    
    dialog.add(lblInfo);
    dialog.add(lblFirstName); dialog.add(tfFirstName);
    dialog.add(lblLastName); dialog.add(tfLastName);
    dialog.add(lblEmail); dialog.add(tfEmail);
    dialog.add(lblPhone); dialog.add(tfPhone);
    dialog.add(lblAddress); dialog.add(tfAddress);
    dialog.add(btnCreate);
    dialog.add(btnCancel);
    
    dialog.addWindowListener(new WindowAdapter() {
        public void windowClosing(WindowEvent e) {
            dialog.dispose();
            dispose();
            new LoginFrame().setVisible(true);
        }
    });
    
    dialog.setVisible(true);
}

private void refreshCustomerInfo() {
    // Update the status bar with customer info
    Component[] components = getComponents();
    for (Component comp : components) {
        if (comp instanceof Label && comp.getBounds().y == getHeight() - 30) {
            ((Label)comp).setText("Welcome " + username + " - Customer ID: " + customerId);
            break;
        }
    }
}

    
    private void showCustomerProfile() {
        if (customerId == 0) {
            showMessage("No customer profile found for this user!");
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                 "SELECT * FROM customers WHERE customer_id = ?")) {
            
            pst.setInt(1, customerId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                String profile = "Customer Profile\n\n" +
                               "Name: " + rs.getString("first_name") + " " + 
                               rs.getString("last_name") + "\n" +
                               "Email: " + rs.getString("email") + "\n" +
                               "Phone: " + rs.getString("phone") + "\n" +
                               "Address: " + rs.getString("address");
                
                showMessage(profile);
            }
        } catch (SQLException e) {
            showMessage("Error loading profile: " + e.getMessage());
        }
    }
    
    private void showMessage(String message) {
        Dialog dialog = new Dialog(this, "Information", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        TextArea ta = new TextArea(message);
        ta.setEditable(false);
        dialog.add(ta, BorderLayout.CENTER);
        
        Button btnOK = new Button("OK");
        btnOK.addActionListener(e -> dialog.dispose());
        Panel p = new Panel();
        p.add(btnOK);
        dialog.add(p, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }
}
