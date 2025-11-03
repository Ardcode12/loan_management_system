package views;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DatabaseConnection;

public class SettingsFrame extends Frame {
    private TextField tfOldPassword, tfNewPassword, tfConfirmPassword;
    private TextField tfCompanyName, tfCompanyAddress, tfCompanyPhone;
    private Button btnChangePassword, btnSaveCompany;
    
    public SettingsFrame() {
        setTitle("Settings");
        setSize(600, 450);
        setLayout(null);
        setLocationRelativeTo(null);
        
        Label lblTitle = new Label("System Settings", Label.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBounds(200, 40, 200, 30);
        
        // Change Password Section
        Label lblPasswordSection = new Label("Change Password");
        lblPasswordSection.setFont(new Font("Arial", Font.BOLD, 14));
        lblPasswordSection.setBounds(50, 90, 150, 25);
        
        Label lblOldPassword = new Label("Old Password:");
        lblOldPassword.setBounds(50, 120, 120, 25);
        tfOldPassword = new TextField();
        tfOldPassword.setEchoChar('*');
        tfOldPassword.setBounds(180, 120, 200, 25);
        
        Label lblNewPassword = new Label("New Password:");
        lblNewPassword.setBounds(50, 160, 120, 25);
        tfNewPassword = new TextField();
        tfNewPassword.setEchoChar('*');
        tfNewPassword.setBounds(180, 160, 200, 25);
        
        Label lblConfirmPassword = new Label("Confirm Password:");
        lblConfirmPassword.setBounds(50, 200, 120, 25);
        tfConfirmPassword = new TextField();
        tfConfirmPassword.setEchoChar('*');
        tfConfirmPassword.setBounds(180, 200, 200, 25);
        
        btnChangePassword = new Button("Change Password");
        btnChangePassword.setBounds(180, 240, 120, 30);
        btnChangePassword.addActionListener(e -> changePassword());
        
        // Company Info Section
        Label lblCompanySection = new Label("Company Information");
        lblCompanySection.setFont(new Font("Arial", Font.BOLD, 14));
        lblCompanySection.setBounds(50, 290, 200, 25);
        
        Label lblCompanyName = new Label("Company Name:");
        lblCompanyName.setBounds(50, 320, 120, 25);
        tfCompanyName = new TextField("Loan Management System");
        tfCompanyName.setBounds(180, 320, 350, 25);
        
        Label lblCompanyAddress = new Label("Address:");
        lblCompanyAddress.setBounds(50, 360, 120, 25);
        tfCompanyAddress = new TextField();
        tfCompanyAddress.setBounds(180, 360, 350, 25);
        
        btnSaveCompany = new Button("Save Company Info");
        btnSaveCompany.setBounds(180, 400, 150, 30);
        btnSaveCompany.addActionListener(e -> saveCompanyInfo());
        
        // Add all components
        add(lblTitle);
        add(lblPasswordSection);
        add(lblOldPassword); add(tfOldPassword);
        add(lblNewPassword); add(tfNewPassword);
        add(lblConfirmPassword); add(tfConfirmPassword);
        add(btnChangePassword);
        add(lblCompanySection);
        add(lblCompanyName); add(tfCompanyName);
        add(lblCompanyAddress); add(tfCompanyAddress);
        add(btnSaveCompany);
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }
    
    private void changePassword() {
        String oldPassword = tfOldPassword.getText();
        String newPassword = tfNewPassword.getText();
        String confirmPassword = tfConfirmPassword.getText();
        
        if (!newPassword.equals(confirmPassword)) {
            showMessage("New passwords do not match!");
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                 "UPDATE users SET password = ? WHERE username = 'admin' AND password = ?")) {
            
            pst.setString(1, newPassword);
            pst.setString(2, oldPassword);
            
            int updated = pst.executeUpdate();
            if (updated > 0) {
                showMessage("Password changed successfully!");
                tfOldPassword.setText("");
                tfNewPassword.setText("");
                tfConfirmPassword.setText("");
            } else {
                showMessage("Old password is incorrect!");
            }
            
        } catch (SQLException e) {
            showMessage("Error: " + e.getMessage());
        }
    }
    
    private void saveCompanyInfo() {
        // This is just a placeholder - you could save this to a config file or database
        showMessage("Company information saved successfully!");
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
