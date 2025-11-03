package views;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DatabaseConnection;

public class LoginFrame extends Frame {
    private TextField tfUsername, tfPassword;
    private Button btnLogin, btnCancel;
    
    public LoginFrame() {
        setTitle("Loan Management System - Login");
        setSize(400, 300);
        setLayout(null);
        setLocationRelativeTo(null);
        
        // Components
        Label lblTitle = new Label("Login to System", Label.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setBounds(100, 50, 200, 30);
        
        Label lblUsername = new Label("Username:");
        lblUsername.setBounds(80, 100, 80, 25);
        
        tfUsername = new TextField();
        tfUsername.setBounds(170, 100, 150, 25);
        
        Label lblPassword = new Label("Password:");
        lblPassword.setBounds(80, 140, 80, 25);
        
        tfPassword = new TextField();
        tfPassword.setEchoChar('*');
        tfPassword.setBounds(170, 140, 150, 25);
        
        btnLogin = new Button("Login");
        btnLogin.setBounds(120, 190, 80, 30);
        btnLogin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
        
        btnCancel = new Button("Cancel");
        btnCancel.setBounds(220, 190, 80, 30);
        btnCancel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        // Add components
        add(lblTitle);
        add(lblUsername);
        add(tfUsername);
        add(lblPassword);
        add(tfPassword);
        add(btnLogin);
        add(btnCancel);
        
        // Window closing event
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
    }
    
    private void login() {
    String username = tfUsername.getText();
    String password = tfPassword.getText();
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(
             "SELECT * FROM users WHERE username = ? AND password = ?")) {
        
        pst.setString(1, username);
        pst.setString(2, password);
        ResultSet rs = pst.executeQuery();
        
        if (rs.next()) {
            dispose();
            String role = rs.getString("role");
            
            if ("ADMIN".equals(role)) {
                new MainFrame().setVisible(true);
            } else if ("CUSTOMER".equals(role)) {
                new CustomerMainFrame(username).setVisible(true);
            } else {
                showMessage("Unknown user role!");
            }
        } else {
            showMessage("Invalid username or password!");
        }
    } catch (SQLException e) {
        showMessage("Database error: " + e.getMessage());
    }
}

    private void showMessage(String message) {
        Dialog dialog = new Dialog(this, "Message", true);
        dialog.setLayout(new FlowLayout());
        dialog.setSize(300, 100);
        dialog.setLocationRelativeTo(this);
        
        dialog.add(new Label(message));
        Button btnOK = new Button("OK");
        btnOK.addActionListener(e -> dialog.dispose());
        dialog.add(btnOK);
        
        dialog.setVisible(true);
    }
}
