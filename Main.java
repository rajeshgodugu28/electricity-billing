// This is an updated version of your existing Java Swing Electricity Billing System
// with appliance-level bill breakdown, full bill view and payment option for customers

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        createTableIfNotExists();
        SwingUtilities.invokeLater(() -> new TitleScreen());
    }

    static class TitleScreen extends JFrame {
        public TitleScreen() {
            setTitle("Electricity Billing System");
            setSize(500, 300);
            setLocationRelativeTo(null);
            setUndecorated(true);
            getContentPane().setBackground(Color.BLACK);
            JLabel title = new JLabel("ELECTRICITY BILLING SYSTEM", SwingConstants.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 32));
            title.setForeground(Color.WHITE);
            add(title);
            javax.swing.Timer timer = new javax.swing.Timer(2500, e -> {
                dispose();
                new WelcomeScreen();
            });
            timer.setRepeats(false);
            timer.start();
            setVisible(true);
        }
    }

    static class WelcomeScreen extends JFrame {
        public WelcomeScreen() {
            setTitle("Welcome");
            setSize(500, 300);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout());

            JLabel title = new JLabel("Welcome to Electricity Billing System", SwingConstants.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 24));
            add(title, BorderLayout.NORTH);

            JPanel panel = new JPanel(new GridLayout(1, 2, 20, 10));
            JButton adminButton = createIconButton("Admin", "icons/admin.png");
            JButton customerButton = createIconButton("Customer", "icons/customer.png");

            panel.add(adminButton);
            panel.add(customerButton);
            add(panel, BorderLayout.CENTER);

            adminButton.addActionListener(e -> {
                dispose();
                new AdminLogin(this);
            });

            customerButton.addActionListener(e -> {
                dispose();
                new CustomerPage(this);
            });

            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setVisible(true);
        }
    }

    static class AdminLogin extends JFrame {
        public AdminLogin(JFrame backFrame) {
            setTitle("Admin Login");
            setSize(400, 250);
            setLocationRelativeTo(null);
            setLayout(new GridLayout(4, 2, 10, 10));

            JTextField phoneField = new JTextField();
            JPasswordField passField = new JPasswordField();
            JButton loginButton = createIconButton("Login", "icons/login.png");
            JButton backButton = createIconButton("Back", "icons/back.png");

            add(new JLabel("Phone Number:")); add(phoneField);
            add(new JLabel("Password:")); add(passField);
            add(backButton); add(loginButton);

            phoneField.addActionListener(e -> passField.requestFocus());
            passField.addActionListener(e -> loginButton.doClick());

            loginButton.addActionListener(e -> {
                if (phoneField.getText().equals("1234567890") && new String(passField.getPassword()).equals("admin")) {
                    dispose();
                    new BillingFrame(new WelcomeScreen());
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Credentials!");
                }
            });

            backButton.addActionListener(e -> {
                dispose();
                backFrame.setVisible(true);
            });

            addKeyBindings(this, backButton);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setVisible(true);
        }
    }

    static class BillingFrame extends JFrame {
        public BillingFrame(JFrame backFrame) {
            setTitle("Billing System");
            setSize(500, 400);
            setLocationRelativeTo(null);
            setLayout(new GridLayout(6, 2, 10, 10));

            JTextField nameField = new JTextField();
            JTextField meterField = new JTextField();
            JTextField unitsField = new JTextField();
            JButton saveButton = createIconButton("Calculate & Save", "icons/save.png");
            JButton viewButton = createIconButton("View Bills", "icons/view.png");
            JButton customerButton = createIconButton("Customer Page", "icons/customer.png");
            JButton backButton = createIconButton("Back", "icons/back.png");

            add(new JLabel("Customer Name:")); add(nameField);
            add(new JLabel("Meter Number:")); add(meterField);
            add(new JLabel("Units Consumed:")); add(unitsField);
            add(saveButton); add(viewButton);
            add(customerButton); add(backButton);

            nameField.addActionListener(e -> meterField.requestFocus());
            meterField.addActionListener(e -> unitsField.requestFocus());
            unitsField.addActionListener(e -> saveButton.doClick());

            saveButton.addActionListener(e -> {
                try (Connection conn = DriverManager.getConnection("jdbc:sqlite:billing.db")) {
                    int units = Integer.parseInt(unitsField.getText());
                    String name = nameField.getText();
                    String meter = meterField.getText();
                    double amount = units * 5.5;
                    String date = LocalDate.now().toString();

                    String sql = "INSERT INTO bills (customer_name, meter_number, units_consumed, bill_amount, billing_date) VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, name);
                    ps.setString(2, meter);
                    ps.setInt(3, units);
                    ps.setDouble(4, amount);
                    ps.setString(5, date);
                    ps.executeUpdate();

                    showApplianceBreakdown(units);
                    JOptionPane.showMessageDialog(this, "Bill Saved!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            });

            viewButton.addActionListener(e -> new ViewBillsFrame());
            customerButton.addActionListener(e -> new CustomerPage(this));
            backButton.addActionListener(e -> {
                dispose();
                backFrame.setVisible(true);
            });

            addKeyBindings(this, backButton);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setVisible(true);
        }

        void showApplianceBreakdown(int totalUnits) {
            String[] appliances = {"Refrigerator", "Air Cooler (AC)", "Ceiling Fans", "LED Bulbs", "Coolers", "Mixer Grinders", "Smart Phones", "Other Sockets"};
            Random rand = new Random();
            double[] shares = new double[appliances.length];
            double total = 0;
            for (int i = 0; i < appliances.length; i++) {
                shares[i] = 10 + rand.nextInt(11);
                total += shares[i];
            }
            for (int i = 0; i < shares.length; i++) shares[i] /= total;

            DefaultTableModel model = new DefaultTableModel(new String[]{"Appliance", "Units", "Watts", "Cost (₹)"}, 0);
            double totalWatts = 0, totalCost = 0;
            for (int i = 0; i < appliances.length; i++) {
                double units = totalUnits * shares[i];
                double watts = units * 1000;
                double cost = units * 5.5;
                totalWatts += watts;
                totalCost += cost;
                model.addRow(new Object[]{appliances[i], String.format("%.2f", units), (int) watts, String.format("₹%.2f", cost)});
            }
            model.addRow(new Object[]{"TOTAL", "-", (int) totalWatts, String.format("₹%.2f", totalCost)});
            JTable table = new JTable(model);
            JScrollPane scroll = new JScrollPane(table);
            scroll.setPreferredSize(new Dimension(600, 200));
            JOptionPane.showMessageDialog(this, scroll, "Appliance Breakdown", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    static class CustomerPage extends JFrame {
        public CustomerPage(JFrame backFrame) {
            setTitle("Customer Page");
            setSize(700, 400);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout());

            JTextField nameField = new JTextField();
            JTextField meterField = new JTextField();
            JButton searchButton = createIconButton("Search", "icons/search.png");
            JButton backButton = createIconButton("Back", "icons/back.png");
            JButton fullBillButton = createIconButton("View Full Bill", "icons/view.png");
            JButton payButton = createIconButton("Pay Bill", "icons/pay.png");

            JPanel topPanel = new JPanel(new GridLayout(4, 2, 10, 10));
            topPanel.add(new JLabel("Customer Name:")); topPanel.add(nameField);
            topPanel.add(new JLabel("Meter Number:")); topPanel.add(meterField);
            topPanel.add(backButton); topPanel.add(searchButton);
            topPanel.add(fullBillButton); topPanel.add(payButton);

            DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Meter", "Units", "Amount", "Date"}, 0);
            JTable table = new JTable(model);

            add(topPanel, BorderLayout.NORTH);
            add(new JScrollPane(table), BorderLayout.CENTER);

            fullBillButton.setEnabled(false);
            payButton.setEnabled(false);

            searchButton.addActionListener(e -> {
                model.setRowCount(0);
                try (Connection conn = DriverManager.getConnection("jdbc:sqlite:billing.db")) {
                    String sql = "SELECT * FROM bills WHERE customer_name = ? AND meter_number = ?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, nameField.getText());
                    stmt.setString(2, meterField.getText());
                    ResultSet rs = stmt.executeQuery();
                    while (rs.next()) {
                        model.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("customer_name"),
                            rs.getString("meter_number"),
                            rs.getInt("units_consumed"),
                            "₹" + rs.getDouble("bill_amount"),
                            rs.getString("billing_date")
                        });
                    }
                    if (model.getRowCount() > 0) {
                        fullBillButton.setEnabled(true);
                        payButton.setEnabled(true);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            });

            fullBillButton.addActionListener(e -> {
                int units = Integer.parseInt(table.getValueAt(0, 3).toString());
                showApplianceBreakdown(units);
            });

            payButton.addActionListener(e -> {
                JOptionPane.showMessageDialog(this, "Bill was paid successfully!", "Payment", JOptionPane.INFORMATION_MESSAGE);
            });

            backButton.addActionListener(e -> {
                dispose();
                backFrame.setVisible(true);
            });

            addKeyBindings(this, backButton);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            setVisible(true);
        }

        void showApplianceBreakdown(int totalUnits) {
            String[] appliances = {"Refrigerator", "Air Cooler (AC)", "Ceiling Fans", "LED Bulbs", "Coolers", "Mixer Grinders", "Smart Phones", "Other Sockets"};
            Random rand = new Random();
            double[] shares = new double[appliances.length];
            double total = 0;
            for (int i = 0; i < appliances.length; i++) {
                shares[i] = 10 + rand.nextInt(11);
                total += shares[i];
            }
            for (int i = 0; i < shares.length; i++) shares[i] /= total;

            DefaultTableModel model = new DefaultTableModel(new String[]{"Appliance", "Units", "Watts", "Cost (₹)"}, 0);
            double totalWatts = 0, totalCost = 0;
            for (int i = 0; i < appliances.length; i++) {
                double units = totalUnits * shares[i];
                double watts = units * 1000;
                double cost = units * 5.5;
                totalWatts += watts;
                totalCost += cost;
                model.addRow(new Object[]{appliances[i], String.format("%.2f", units), (int) watts, String.format("₹%.2f", cost)});
            }
            model.addRow(new Object[]{"TOTAL", "-", (int) totalWatts, String.format("₹%.2f", totalCost)});
            JTable table = new JTable(model);
            JScrollPane scroll = new JScrollPane(table);
            scroll.setPreferredSize(new Dimension(600, 200));
            JOptionPane.showMessageDialog(this, scroll, "Appliance Bill Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    static class ViewBillsFrame extends JFrame {
        public ViewBillsFrame() {
            setTitle("View All Bills");
            setSize(700, 300);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout());

            DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Meter", "Units", "Amount", "Date"}, 0);
            JTable table = new JTable(model);
            JScrollPane scroll = new JScrollPane(table);
            add(scroll, BorderLayout.CENTER);
            JButton deleteButton = new JButton("Delete Bill");
JButton updateButton = new JButton("Update Bill");
JPanel buttonPanel = new JPanel();
buttonPanel.add(deleteButton);
buttonPanel.add(updateButton);
add(buttonPanel, BorderLayout.SOUTH);

// Delete action
deleteButton.addActionListener(e -> {
    int selectedRow = table.getSelectedRow();
    if (selectedRow != -1) {
        int id = (int) model.getValueAt(selectedRow, 0);
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:billing.db")) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM bills WHERE id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();
            model.removeRow(selectedRow);
            JOptionPane.showMessageDialog(this, "Bill deleted!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    } else {
        JOptionPane.showMessageDialog(this, "Select a bill to delete.");
    }
});

// Update action
updateButton.addActionListener(e -> {
    int selectedRow = table.getSelectedRow();
    if (selectedRow != -1) {
        int id = (int) model.getValueAt(selectedRow, 0);
        String newName = JOptionPane.showInputDialog(this, "Enter new customer name:", model.getValueAt(selectedRow, 1));
        String newMeter = JOptionPane.showInputDialog(this, "Enter new meter number:", model.getValueAt(selectedRow, 2));
        String newUnitsStr = JOptionPane.showInputDialog(this, "Enter new units consumed:", model.getValueAt(selectedRow, 3));
        try {
            int newUnits = Integer.parseInt(newUnitsStr);
            double newAmount = newUnits * 5.5;
            try (Connection conn = DriverManager.getConnection("jdbc:sqlite:billing.db")) {
                PreparedStatement ps = conn.prepareStatement("UPDATE bills SET customer_name=?, meter_number=?, units_consumed=?, bill_amount=? WHERE id=?");
                ps.setString(1, newName);
                ps.setString(2, newMeter);
                ps.setInt(3, newUnits);
                ps.setDouble(4, newAmount);
                ps.setInt(5, id);
                ps.executeUpdate();
                model.setValueAt(newName, selectedRow, 1);
                model.setValueAt(newMeter, selectedRow, 2);
                model.setValueAt(newUnits, selectedRow, 3);
                model.setValueAt("₹" + newAmount, selectedRow, 4);
                JOptionPane.showMessageDialog(this, "Bill updated!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    } else {
        JOptionPane.showMessageDialog(this, "Select a bill to update.");
    }
});

            try (Connection conn = DriverManager.getConnection("jdbc:sqlite:billing.db")) {
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM bills");
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("customer_name"),
                            rs.getString("meter_number"),
                            rs.getInt("units_consumed"),
                            "₹" + rs.getDouble("bill_amount"),
                            rs.getString("billing_date")
                    });
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }

            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            setVisible(true);
        }
    }

    public static void createTableIfNotExists() {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:billing.db")) {
            Statement stmt = conn.createStatement();
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS bills (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    customer_name TEXT,
                    meter_number TEXT,
                    units_consumed INTEGER,
                    bill_amount REAL,
                    billing_date TEXT
                )
            """);
        } catch (Exception e) {
            System.out.println("DB Error: " + e.getMessage());
        }
    }
    static JButton createIconButton(String text, String iconPath) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 16));
        try {
            btn.setIcon(new ImageIcon(iconPath));
        } catch (Exception e) {
            System.out.println("Missing icon: " + iconPath);
        }
        return btn;
    }

    static void addKeyBindings(JFrame frame, JButton backButton) {
        JRootPane rootPane = frame.getRootPane();
        rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "BACK");
        rootPane.getActionMap().put("BACK", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                backButton.doClick();
            }
        });
    }
}