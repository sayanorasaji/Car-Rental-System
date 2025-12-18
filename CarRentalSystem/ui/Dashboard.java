package ui;

import model.User;
import model.Car;
import service.CarService;
import service.UserService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class Dashboard extends JFrame {
    private User currentUser;
    private CarService carService;
    private UserService userService;
    private JTable carTable;
    private DefaultTableModel carTableModel;
    
    public Dashboard(User user) {
        this.currentUser = user;
        this.carService = new CarService();
        this.userService = new UserService();
        initializeUI();
        loadCars();
    }
    
    private void initializeUI() {
        setTitle("Car Rental System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        
        // Create menu bar
        JMenuBar menuBar = new JMenuBar();
        
        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Logout");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        logoutItem.addActionListener(e -> logout());
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // Car menu
        JMenu carMenu = new JMenu("Cars");
        JMenuItem addCarItem = new JMenuItem("Add Car");
        JMenuItem viewCarsItem = new JMenuItem("View All Cars");
        JMenuItem manageCarsItem = new JMenuItem("Manage Cars");
        
        addCarItem.addActionListener(e -> showAddCarDialog());
        viewCarsItem.addActionListener(e -> loadCars());
        manageCarsItem.addActionListener(e -> showCarManagement());
        
        carMenu.add(addCarItem);
        carMenu.add(viewCarsItem);
        carMenu.add(manageCarsItem);
        
        // Add menus to menu bar
        menuBar.add(fileMenu);
        menuBar.add(carMenu);
        
        // Add user management for admin
        if ("ADMIN".equals(currentUser.getRole())) {
            JMenu adminMenu = new JMenu("Admin");
            JMenuItem manageUsersItem = new JMenuItem("Manage Users");
            JMenuItem viewAllUsersItem = new JMenuItem("View All Users");
            JMenuItem systemReportItem = new JMenuItem("System Report");
            
            manageUsersItem.addActionListener(e -> showUserManagement());
            viewAllUsersItem.addActionListener(e -> showAllUsers());
            systemReportItem.addActionListener(e -> showSystemReport());
            
            adminMenu.add(manageUsersItem);
            adminMenu.add(viewAllUsersItem);
            adminMenu.addSeparator();
            adminMenu.add(systemReportItem);
            menuBar.add(adminMenu);
        }
        
        setJMenuBar(menuBar);
        
        // Main content
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Welcome label
        JLabel welcomeLabel = new JLabel("Welcome, " + currentUser.getFullName() + " (" + currentUser.getRole() + ")", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Car table
        String[] columnNames = {"ID", "Brand", "Model", "Year", "Color", "License Plate", "Daily Rate", "Available", "Status"};
        carTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        carTable = new JTable(carTableModel);
        carTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScrollPane = new JScrollPane(carTable);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("Refresh");
        JButton rentButton = new JButton("Rent Car");
        JButton deleteCarButton = new JButton("Delete Car");
        JButton editCarButton = new JButton("Edit Car");
        
        refreshButton.addActionListener(e -> loadCars());
        rentButton.addActionListener(e -> rentSelectedCar());
        deleteCarButton.addActionListener(e -> deleteSelectedCar());
        editCarButton.addActionListener(e -> editSelectedCar());
        
        buttonPanel.add(refreshButton);
        
        if ("ADMIN".equals(currentUser.getRole())) {
            buttonPanel.add(editCarButton);
            buttonPanel.add(deleteCarButton);
        } else {
            buttonPanel.add(rentButton);
        }
        
        // Add components to main panel
        mainPanel.add(welcomeLabel, BorderLayout.NORTH);
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadCars() {
        carTableModel.setRowCount(0);
        List<Car> cars = carService.getAllCars();
        
        for (Car car : cars) {
            Object[] rowData = {
                car.getId(),
                car.getBrand(),
                car.getModel(),
                car.getYear(),
                car.getColor(),
                car.getLicensePlate(),
                String.format("$%.2f", car.getDailyRate()),
                car.isAvailable() ? "Yes" : "No",
                car.getStatus()
            };
            carTableModel.addRow(rowData);
        }
    }
    
    // ==================== ADMIN OPERATIONS ====================
    
    private void showAddCarDialog() {
        JDialog addCarDialog = new JDialog(this, "Add New Car", true);
        addCarDialog.setSize(400, 400);
        addCarDialog.setLocationRelativeTo(this);
        addCarDialog.setLayout(new GridLayout(8, 2, 10, 10));
        
        JTextField brandField = new JTextField();
        JTextField modelField = new JTextField();
        JTextField yearField = new JTextField();
        JTextField colorField = new JTextField();
        JTextField licenseField = new JTextField();
        JTextField dailyRateField = new JTextField();
        
        addCarDialog.add(new JLabel("Brand:"));
        addCarDialog.add(brandField);
        addCarDialog.add(new JLabel("Model:"));
        addCarDialog.add(modelField);
        addCarDialog.add(new JLabel("Year:"));
        addCarDialog.add(yearField);
        addCarDialog.add(new JLabel("Color:"));
        addCarDialog.add(colorField);
        addCarDialog.add(new JLabel("License Plate:"));
        addCarDialog.add(licenseField);
        addCarDialog.add(new JLabel("Daily Rate:"));
        addCarDialog.add(dailyRateField);
        
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(e -> {
            try {
                Car car = new Car();
                car.setBrand(brandField.getText());
                car.setModel(modelField.getText());
                car.setYear(Integer.parseInt(yearField.getText()));
                car.setColor(colorField.getText());
                car.setLicensePlate(licenseField.getText());
                car.setDailyRate(Double.parseDouble(dailyRateField.getText()));
                car.setAvailable(true);
                car.setStatus("AVAILABLE");
                
                if (carService.addCar(car)) {
                    JOptionPane.showMessageDialog(addCarDialog, "Car added successfully!");
                    loadCars();
                    addCarDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(addCarDialog, "Failed to add car.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(addCarDialog, "Please enter valid numbers for year and daily rate.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> addCarDialog.dispose());
        
        addCarDialog.add(saveButton);
        addCarDialog.add(cancelButton);
        
        addCarDialog.setVisible(true);
    }
    
    private void showCarManagement() {
        JDialog manageDialog = new JDialog(this, "Car Management", true);
        manageDialog.setSize(800, 500);
        manageDialog.setLocationRelativeTo(this);
        manageDialog.setLayout(new BorderLayout());
        
        // Create management table
        String[] columns = {"ID", "Brand", "Model", "License Plate", "Daily Rate", "Available", "Status"};
        DefaultTableModel manageModel = new DefaultTableModel(columns, 0);
        JTable manageTable = new JTable(manageModel);
        
        // Load cars data
        List<Car> cars = carService.getAllCars();
        for (Car car : cars) {
            manageModel.addRow(new Object[]{
                car.getId(),
                car.getBrand(),
                car.getModel(),
                car.getLicensePlate(),
                String.format("$%.2f", car.getDailyRate()),
                car.isAvailable() ? "Yes" : "No",
                car.getStatus()
            });
        }
        
        JScrollPane scrollPane = new JScrollPane(manageTable);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel();
        JButton updateStatusButton = new JButton("Update Status");
        JButton closeButton = new JButton("Close");
        
        updateStatusButton.addActionListener(e -> {
            int selectedRow = manageTable.getSelectedRow();
            if (selectedRow >= 0) {
                int carId = (Integer) manageModel.getValueAt(selectedRow, 0);
                updateCarStatus(carId);
                manageDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(manageDialog, "Please select a car.");
            }
        });
        
        closeButton.addActionListener(e -> manageDialog.dispose());
        
        buttonPanel.add(updateStatusButton);
        buttonPanel.add(closeButton);
        
        manageDialog.add(scrollPane, BorderLayout.CENTER);
        manageDialog.add(buttonPanel, BorderLayout.SOUTH);
        manageDialog.setVisible(true);
    }
    
    private void updateCarStatus(int carId) {
        Car car = carService.getCarById(carId);
        if (car == null) return;
        
        String[] options = {"AVAILABLE", "RENTED", "MAINTENANCE"};
        String newStatus = (String) JOptionPane.showInputDialog(this,
            "Select new status for " + car.getBrand() + " " + car.getModel() + ":",
            "Update Car Status",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            car.getStatus());
        
        if (newStatus != null) {
            car.setStatus(newStatus);
            car.setAvailable("AVAILABLE".equals(newStatus));
            
            if (carService.updateCar(car)) {
                JOptionPane.showMessageDialog(this, "Car status updated successfully!");
                loadCars();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update car status.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void deleteSelectedCar() {
        int selectedRow = carTable.getSelectedRow();
        if (selectedRow >= 0) {
            int carId = (Integer) carTableModel.getValueAt(selectedRow, 0);
            String carInfo = carTableModel.getValueAt(selectedRow, 1) + " " + carTableModel.getValueAt(selectedRow, 2);
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete:\n" + carInfo + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                if (carService.deleteCar(carId)) {
                    JOptionPane.showMessageDialog(this, "Car deleted successfully!");
                    loadCars();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete car.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a car to delete.");
        }
    }
    
    private void editSelectedCar() {
        int selectedRow = carTable.getSelectedRow();
        if (selectedRow >= 0) {
            int carId = (Integer) carTableModel.getValueAt(selectedRow, 0);
            editCar(carId);
        } else {
            JOptionPane.showMessageDialog(this, "Please select a car to edit.");
        }
    }
    
    private void editCar(int carId) {
        Car car = carService.getCarById(carId);
        if (car == null) return;
        
        JDialog editDialog = new JDialog(this, "Edit Car", true);
        editDialog.setSize(400, 450);
        editDialog.setLocationRelativeTo(this);
        editDialog.setLayout(new GridLayout(9, 2, 10, 10));
        
        JTextField brandField = new JTextField(car.getBrand());
        JTextField modelField = new JTextField(car.getModel());
        JTextField yearField = new JTextField(String.valueOf(car.getYear()));
        JTextField colorField = new JTextField(car.getColor());
        JTextField licenseField = new JTextField(car.getLicensePlate());
        JTextField dailyRateField = new JTextField(String.valueOf(car.getDailyRate()));
        JCheckBox availableCheckbox = new JCheckBox("Available", car.isAvailable());
        
        editDialog.add(new JLabel("Brand:"));
        editDialog.add(brandField);
        editDialog.add(new JLabel("Model:"));
        editDialog.add(modelField);
        editDialog.add(new JLabel("Year:"));
        editDialog.add(yearField);
        editDialog.add(new JLabel("Color:"));
        editDialog.add(colorField);
        editDialog.add(new JLabel("License Plate:"));
        editDialog.add(licenseField);
        editDialog.add(new JLabel("Daily Rate:"));
        editDialog.add(dailyRateField);
        editDialog.add(new JLabel("Available:"));
        editDialog.add(availableCheckbox);
        
        JButton updateButton = new JButton("Update");
        JButton cancelButton = new JButton("Cancel");
        
        updateButton.addActionListener(e -> {
            try {
                car.setBrand(brandField.getText());
                car.setModel(modelField.getText());
                car.setYear(Integer.parseInt(yearField.getText()));
                car.setColor(colorField.getText());
                car.setLicensePlate(licenseField.getText());
                car.setDailyRate(Double.parseDouble(dailyRateField.getText()));
                car.setAvailable(availableCheckbox.isSelected());
                car.setStatus(availableCheckbox.isSelected() ? "AVAILABLE" : "MAINTENANCE");
                
                if (carService.updateCar(car)) {
                    JOptionPane.showMessageDialog(editDialog, "Car updated successfully!");
                    loadCars();
                    editDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(editDialog, "Failed to update car.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(editDialog, "Please enter valid numbers for year and daily rate.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> editDialog.dispose());
        
        editDialog.add(updateButton);
        editDialog.add(cancelButton);
        
        editDialog.setVisible(true);
    }
    
    private void showUserManagement() {
        JDialog userDialog = new JDialog(this, "User Management", true);
        userDialog.setSize(800, 500);
        userDialog.setLocationRelativeTo(this);
        userDialog.setLayout(new BorderLayout());
        
        // Create users table
        String[] columns = {"ID", "Username", "Email", "Full Name", "Phone", "Role"};
        DefaultTableModel userModel = new DefaultTableModel(columns, 0);
        JTable userTable = new JTable(userModel);
        
        // Load users data
        List<User> users = userService.getAllUsers();
        for (User user : users) {
            userModel.addRow(new Object[]{
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getRole()
            });
        }
        
        JScrollPane scrollPane = new JScrollPane(userTable);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel();
        JButton deleteUserButton = new JButton("Delete User");
        JButton changeRoleButton = new JButton("Change Role");
        JButton closeButton = new JButton("Close");
        
        deleteUserButton.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow >= 0) {
                int userId = (Integer) userModel.getValueAt(selectedRow, 0);
                String username = (String) userModel.getValueAt(selectedRow, 1);
                
                // Prevent admin from deleting themselves
                if (userId == currentUser.getId()) {
                    JOptionPane.showMessageDialog(userDialog, "You cannot delete your own account!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                int confirm = JOptionPane.showConfirmDialog(userDialog,
                    "Are you sure you want to delete user: " + username + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    if (userService.deleteUser(userId)) {
                        JOptionPane.showMessageDialog(userDialog, "User deleted successfully!");
                        userModel.removeRow(selectedRow);
                    } else {
                        JOptionPane.showMessageDialog(userDialog, "Failed to delete user.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(userDialog, "Please select a user.");
            }
        });
        
        changeRoleButton.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow >= 0) {
                int userId = (Integer) userModel.getValueAt(selectedRow, 0);
                String username = (String) userModel.getValueAt(selectedRow, 1);
                changeUserRole(userId, username);
                userDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(userDialog, "Please select a user.");
            }
        });
        
        closeButton.addActionListener(e -> userDialog.dispose());
        
        buttonPanel.add(deleteUserButton);
        buttonPanel.add(changeRoleButton);
        buttonPanel.add(closeButton);
        
        userDialog.add(scrollPane, BorderLayout.CENTER);
        userDialog.add(buttonPanel, BorderLayout.SOUTH);
        userDialog.setVisible(true);
    }
    
    private void changeUserRole(int userId, String username) {
        String[] roles = {"ADMIN", "CUSTOMER"};
        String newRole = (String) JOptionPane.showInputDialog(this,
            "Select new role for user: " + username,
            "Change User Role",
            JOptionPane.QUESTION_MESSAGE,
            null,
            roles,
            "CUSTOMER");
        
        if (newRole != null) {
            User user = userService.getUserById(userId);
            if (user != null) {
                user.setRole(newRole);
                if (userService.updateUser(user)) {
                    JOptionPane.showMessageDialog(this, "User role updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update user role.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    private void showAllUsers() {
        List<User> users = userService.getAllUsers();
        
        StringBuilder userList = new StringBuilder();
        userList.append("Total Users: ").append(users.size()).append("\n\n");
        
        for (User user : users) {
            userList.append("ID: ").append(user.getId())
                   .append(" | Username: ").append(user.getUsername())
                   .append(" | Role: ").append(user.getRole())
                   .append(" | Email: ").append(user.getEmail())
                   .append("\n");
        }
        
        JTextArea textArea = new JTextArea(userList.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));
        
        JOptionPane.showMessageDialog(this, scrollPane, "All Users", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showSystemReport() {
        List<User> users = userService.getAllUsers();
        List<Car> cars = carService.getAllCars();
        List<Car> availableCars = carService.getAvailableCars();
        
        int totalUsers = users.size();
        int totalCars = cars.size();
        int availableCarsCount = availableCars.size();
        int rentedCarsCount = totalCars - availableCarsCount;
        
        String report = String.format(
            "=== SYSTEM REPORT ===\n\n" +
            "Total Users: %d\n" +
            "Total Cars: %d\n" +
            "Available Cars: %d\n" +
            "Rented Cars: %d\n" +
            "Maintenance Cars: %d\n\n" +
            "System Status: %s",
            totalUsers, totalCars, availableCarsCount, rentedCarsCount,
            cars.stream().filter(c -> "MAINTENANCE".equals(c.getStatus())).count(),
            availableCarsCount > 5 ? "HEALTHY" : "NEEDS ATTENTION"
        );
        
        JOptionPane.showMessageDialog(this, report, "System Report", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void rentSelectedCar() {
        int selectedRow = carTable.getSelectedRow();
        if (selectedRow >= 0) {
            int carId = (Integer) carTableModel.getValueAt(selectedRow, 0);
            String carInfo = carTableModel.getValueAt(selectedRow, 1) + " " + carTableModel.getValueAt(selectedRow, 2);
            
            String daysInput = JOptionPane.showInputDialog(this, 
                "How many days do you want to rent: " + carInfo + "?");
            
            if (daysInput != null && !daysInput.trim().isEmpty()) {
                try {
                    int days = Integer.parseInt(daysInput);
                    if (days > 0) {
                        double dailyRate = Double.parseDouble(carTableModel.getValueAt(selectedRow, 6).toString().replace("$", ""));
                        double totalCost = days * dailyRate;
                        
                        int confirm = JOptionPane.showConfirmDialog(this, 
                            "Total cost for " + days + " days: $" + totalCost + "\nConfirm rental?", 
                            "Confirm Rental", JOptionPane.YES_NO_OPTION);
                        
                        if (confirm == JOptionPane.YES_OPTION) {
                            JOptionPane.showMessageDialog(this, "Car rented successfully!\nTotal: $" + totalCost);
                        }
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid number of days.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a car to rent.");
        }
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginPage().setVisible(true);
            dispose();
        }
    }
}