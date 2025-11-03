package views;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DatabaseConnection;

public class ViewCustomersFrame extends Frame {
    private List customerList;
    private TextArea taCustomerDetails;
    private TextField tfSearch;
    private Button btnSearch, btnEdit, btnDelete, btnRefresh;
    
    public ViewCustomersFrame() {
        setTitle("Customer Management");
        setSize(700, 500);
        setLayout(null);
        setLocationRelativeTo(null);
        
        Label lblTitle = new Label("Customer List", Label.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBounds(250, 40, 200, 30);
        
        // Search Panel
        Label lblSearch = new Label("Search:");
        lblSearch.setBounds(50, 80, 60, 25);
        tfSearch = new TextField();
        tfSearch.setBounds(120, 80, 200, 25);
        btnSearch = new Button("Search");
        btnSearch.setBounds(330, 80, 80, 25);
        btnSearch.addActionListener(e -> searchCustomers());
        
        // Customer List
        Label lblList = new Label("Customers:");
        lblList.setBounds(50, 120, 100, 25);
        customerList = new List();
        customerList.setBounds(50, 150, 600, 150);
        customerList.addItemListener(e -> showCustomerDetails());
        
        // Details Area
        Label lblDetails = new Label("Customer Details:");
        lblDetails.setBounds(50, 310, 120, 25);
        taCustomerDetails = new TextArea();
        taCustomerDetails.setBounds(50, 340, 600, 100);
        taCustomerDetails.setEditable(false);
        
        // Buttons
        btnEdit = new Button("Edit");
        btnEdit.setBounds(200, 450, 80, 30);
        btnEdit.addActionListener(e -> editCustomer());
        
        btnDelete = new Button("Delete");
        btnDelete.setBounds(300, 450, 80, 30);
        btnDelete.addActionListener(e -> deleteCustomer());
        
        btnRefresh = new Button("Refresh");
        btnRefresh.setBounds(400, 450, 80, 30);
        btnRefresh.addActionListener(e -> loadCustomers(""));
        
        // Add components
        add(lblTitle);
        add(lblSearch); add(tfSearch); add(btnSearch);
        add(lblList); add(customerList);
        add(lblDetails); add(taCustomerDetails);
        add(btnEdit); add(btnDelete); add(btnRefresh);
        
        loadCustomers("");
        
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });
    }
    
    private void loadCustomers(String searchTerm) {
        customerList.removeAll();
        String sql = "SELECT * FROM customers WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            
            String search = "%" + searchTerm + "%";
            pst.setString(1, search);
            pst.setString(2, search);
            pst.setString(3, search);
            
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                String customer = rs.getInt("customer_id") + " - " +
                                rs.getString("first_name") + " " +
                                rs.getString("last_name") + " - " +
                                rs.getString("phone");
                customerList.add(customer);
            }
        } catch (SQLException e) {
            showMessage("Error: " + e.getMessage());
        }
    }
    
    private void showCustomerDetails() {
        String selected = customerList.getSelectedItem();
        if (selected != null) {
            int customerId = Integer.parseInt(selected.split(" - ")[0]);
            
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(
                     "SELECT * FROM customers WHERE customer_id = ?")) {
                
                pst.setInt(1, customerId);
                ResultSet rs = pst.executeQuery();
                
                if (rs.next()) {
                    String details = "Customer ID: " + rs.getInt("customer_id") + "\n" +
                                   "Name: " + rs.getString("first_name") + " " + 
                                   rs.getString("last_name") + "\n" +
                                   "Email: " + rs.getString("email") + "\n" +
                                   "Phone: " + rs.getString("phone") + "\n" +
                                   "Address: " + rs.getString("address") + "\n" +
                                   "Registered: " + rs.getTimestamp("created_date");
                    
                    taCustomerDetails.setText(details);
                }
            } catch (SQLException e) {
                showMessage("Error: " + e.getMessage());
            }
        }
    }
    
    private void searchCustomers() {
        loadCustomers(tfSearch.getText());
    }
    
    private void editCustomer() {
        String selected = customerList.getSelectedItem();
        if (selected == null) {
            showMessage("Please select a customer to edit!");
            return;
        }
        
        int customerId = Integer.parseInt(selected.split(" - ")[0]);
        new EditCustomerFrame(customerId).setVisible(true);
    }
    
    private void deleteCustomer() {
        String selected = customerList.getSelectedItem();
        if (selected == null) {
            showMessage("Please select a customer to delete!");
            return;
        }
        
        // Confirm deletion
        Dialog confirm = new Dialog(this, "Confirm Delete", true);
        confirm.setLayout(new FlowLayout());
        confirm.setSize(300, 100);
        confirm.setLocationRelativeTo(this);
        
        confirm.add(new Label("Are you sure you want to delete this customer?"));
        
        Button btnYes = new Button("Yes");
        btnYes.addActionListener(e -> {
            deleteCustomerConfirmed(Integer.parseInt(selected.split(" - ")[0]));
            confirm.dispose();
        });
        
        Button btnNo = new Button("No");
        btnNo.addActionListener(e -> confirm.dispose());
        
        confirm.add(btnYes);
        confirm.add(btnNo);
        confirm.setVisible(true);
    }
    
    private void deleteCustomerConfirmed(int customerId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                 "DELETE FROM customers WHERE customer_id = ?")) {
            
            pst.setInt(1, customerId);
            pst.executeUpdate();
            showMessage("Customer deleted successfully!");
            loadCustomers("");
        } catch (SQLException e) {
            showMessage("Error: Cannot delete customer with active loans!");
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
