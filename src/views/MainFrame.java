package views;

import java.awt.*;
import java.awt.event.*;

public class MainFrame extends Frame {
    
    public MainFrame() {
        setTitle("Loan Management System - Main Menu");
        setSize(800, 600);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        
        // Menu Bar
        MenuBar menuBar = new MenuBar();
        
        Menu fileMenu = new Menu("File");
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        
        Menu customerMenu = new Menu("Customers");
        MenuItem addCustomerItem = new MenuItem("Add Customer");
        MenuItem viewCustomersItem = new MenuItem("View Customers");
        addCustomerItem.addActionListener(e -> new CustomerFrame().setVisible(true));
        viewCustomersItem.addActionListener(e -> new ViewCustomersFrame().setVisible(true));
        customerMenu.add(addCustomerItem);
        customerMenu.add(viewCustomersItem);
        
        Menu loanMenu = new Menu("Loans");
        MenuItem newLoanItem = new MenuItem("New Loan");
        MenuItem viewLoansItem = new MenuItem("View Loans");
        newLoanItem.addActionListener(e -> new LoanFrame().setVisible(true));
        viewLoansItem.addActionListener(e -> new ViewLoansFrame().setVisible(true));
        loanMenu.add(newLoanItem);
        loanMenu.add(viewLoansItem);
        
        menuBar.add(fileMenu);
        menuBar.add(customerMenu);
        menuBar.add(loanMenu);
        setMenuBar(menuBar);
        
        // Main Panel with Dashboard
        Panel mainPanel = new Panel();
        mainPanel.setLayout(new BorderLayout());
        
        // Add Dashboard at top
        DashboardPanel dashboard = new DashboardPanel();
        mainPanel.add(dashboard, BorderLayout.NORTH);
        
        // Menu buttons panel
        Panel buttonPanel = new Panel();
        buttonPanel.setLayout(new GridLayout(2, 2, 20, 20));
        buttonPanel.setBackground(Color.LIGHT_GRAY);
        
        Button btnCustomers = new Button("Manage Customers");
        btnCustomers.setFont(new Font("Arial", Font.BOLD, 16));
        btnCustomers.addActionListener(e -> new ViewCustomersFrame().setVisible(true));
        
        Button btnLoans = new Button("Manage Loans");
        btnLoans.setFont(new Font("Arial", Font.BOLD, 16));
        btnLoans.addActionListener(e -> new LoanFrame().setVisible(true));
        
        Button btnReports = new Button("Reports");
        btnReports.setFont(new Font("Arial", Font.BOLD, 16));
        btnReports.addActionListener(e -> new ReportsFrame().setVisible(true));
        
        Button btnSettings = new Button("Settings");
        btnSettings.setFont(new Font("Arial", Font.BOLD, 16));
        btnSettings.addActionListener(e -> new SettingsFrame().setVisible(true));
        
        buttonPanel.add(btnCustomers);
        buttonPanel.add(btnLoans);
        buttonPanel.add(btnReports);
        buttonPanel.add(btnSettings);
        
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Status Bar
        Label statusBar = new Label("Welcome to Loan Management System");
        statusBar.setBackground(Color.GRAY);
        statusBar.setForeground(Color.WHITE);
        add(statusBar, BorderLayout.SOUTH);
        
        // Window closing event
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
        // In MainFrame constructor, after creating loanMenu:

MenuItem loanApplicationsItem = new MenuItem("Loan Applications");
loanApplicationsItem.addActionListener(e -> new LoanApplicationsFrame().setVisible(true));
loanMenu.add(loanApplicationsItem);
loanMenu.addSeparator(); // Add separator before other items

    }
}
