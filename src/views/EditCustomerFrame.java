package views;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DatabaseConnection;
import models.Customer;

public class EditCustomerFrame extends Frame {
    private int customerId;
    private TextField tfFirstName, tfLastName, tfEmail, tfPhone;
    private TextArea taAddress;
    private Button btnUpdate, btnCancel;
    
    public EditCustomerFrame(int customerId) {
        this.customerId = customerId;
        setTitle("Edit Customer - ID: " + customerId);
        setSize(500, 400);
        setLayout(null);
        setLocationRelativeTo(null);
        
        Label lblTitle = new Label("Edit Customer Details", Label.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBounds(150, 40, 200, 30);
        
        Label lblFirstName = new Label("First Name:");
        lblFirstName.setBounds(50, 90, 100, 25);
        tfFirstName = new TextField();
        tfFirstName.setBounds(160, 90, 280, 25);
        
        Label lblLastName = new Label("Last Name:");
        lblLastName.setBounds(50, 130, 100, 25);
        tfLastName = new TextField();
        tfLastName.setBounds(160, 130, 280, 25);
        
        Label lblEmail = new Label("Email:");
        lblEmail.setBounds(50, 170, 100, 25);
        tfEmail = new TextField();
        tfEmail.setBounds(160, 170, 280, 25);
        
        Label lblPhone = new Label("Phone:");
        lblPhone.setBounds(50, 210, 100, 25);
        tfPhone = new TextField();
        tfPhone.setBounds(160, 210, 280, 25);
        
        Label lblAddress = new Label("Address:");
        lblAddress.setBounds(50, 250, 100, 25);
        taAddress = new TextArea();
        taAddress.setBounds(160, 250, 280, 60);
        
        btnUpdate = new Button("Update");
        btnUpdate.setBounds(180, 330, 80, 30);
        btnUpdate.addActionListener(e -> updateCustomer());
        
        btnCancel = new Button("Cancel");
        btnCancel.setBounds(280, 330, 80, 30);
        btnCancel.addActionListener(e -> dispose());
        
        add(lblTitle);
        add(lblFirstName); add(tfFirstName);
        add(lblLastName); add(tfLastName);
        add(lblEmail); add(tfEmail);
        add(lblPhone); add(tfPhone);
        add(lblAddress); add(taAddress);
        add(btnUpdate); add(btnCancel);
        
        loadCustomerData();
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }
    
    private void loadCustomerData() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                 "SELECT * FROM customers WHERE customer_id = ?")) {
            
            pst.setInt(1, customerId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                tfFirstName.setText(rs.getString("first_name"));
                tfLastName.setText(rs.getString("last_name"));
                tfEmail.setText(rs.getString("email"));
                tfPhone.setText(rs.getString("phone"));
                taAddress.setText(rs.getString("address"));
            }
        } catch (SQLException e) {
            showMessage("Error loading customer: " + e.getMessage());
        }
    }
    
    private void updateCustomer() {
        String sql = "UPDATE customers SET first_name = ?, last_name = ?, " +
                    "email = ?, phone = ?, address = ? WHERE customer_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            
            pst.setString(1, tfFirstName.getText());
            pst.setString(2, tfLastName.getText());
            pst.setString(3, tfEmail.getText());
            pst.setString(4, tfPhone.getText());
            pst.setString(5, taAddress.getText());
            pst.setInt(6, customerId);
            
            pst.executeUpdate();
            showMessage("Customer updated successfully!");
            dispose();
            
        } catch (SQLException e) {
            showMessage("Error updating customer: " + e.getMessage());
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
