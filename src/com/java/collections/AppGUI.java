package com.java.collections;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AppGUI extends JFrame implements ActionListener {
    private final JTextField studentIdField, firstNameField, lastNameField, majorField, phoneField, gpaField, dobField;
    private final JButton addButton, displayButton, sortButton, searchButton, modifyButton;
    private Statement stmt;

    public AppGUI() {
        super("Student Database Management");
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 245, 245));

        // ===== Top Form Panel =====
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 12, 12));
        formPanel.setBorder(new TitledBorder(new EtchedBorder(), "Student Details", TitledBorder.LEFT, TitledBorder.TOP));
        formPanel.setBackground(Color.WHITE);

        studentIdField = createFieldWithLabel(formPanel, "Student ID:");
        firstNameField = createFieldWithLabel(formPanel, "First Name:");
        lastNameField = createFieldWithLabel(formPanel, "Last Name:");
        majorField = createFieldWithLabel(formPanel, "Major:");
        phoneField = createFieldWithLabel(formPanel, "Phone:");
        gpaField = createFieldWithLabel(formPanel, "GPA:");
        dobField = createFieldWithLabel(formPanel, "Date of Birth (yyyy-mm-dd):");

        // ===== Button Panel =====
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        buttonPanel.setBackground(new Color(250, 250, 250));

        addButton = createStyledButton("Add");
        displayButton = createStyledButton("Display");
        sortButton = createStyledButton("Sort");
        searchButton = createStyledButton("Search");
        modifyButton = createStyledButton("Modify");

        buttonPanel.add(addButton);
        buttonPanel.add(displayButton);
        buttonPanel.add(sortButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(modifyButton);

        // Add Listeners
        addButton.addActionListener(this);
        displayButton.addActionListener(this);
        sortButton.addActionListener(this);
        searchButton.addActionListener(this);
        modifyButton.addActionListener(this);

        // ===== Frame Layout =====
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(buttonPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Frame setup
        setSize(550, 470);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
    }

    private JTextField createFieldWithLabel(JPanel panel, String labelText) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField field = new JTextField(15);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        panel.add(label);
        panel.add(field);
        return field;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(new Color(60, 120, 200));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try (Connection conn = dbConnect.getConnection()) {
            stmt = conn.createStatement();
            Table tb = new Table();

            if (e.getSource() == addButton) {
                String sql = "INSERT INTO students VALUES('" + studentIdField.getText() + "', '"
                        + firstNameField.getText() + "', '" + lastNameField.getText() + "', '" + majorField.getText()
                        + "', '" + phoneField.getText() + "', '" + gpaField.getText() + "', '" + dobField.getText() + "')";
                stmt.executeUpdate(sql);
                JOptionPane.showMessageDialog(this, "Student added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);

            } else if (e.getSource() == displayButton) {
                ResultSet rs = stmt.executeQuery("SELECT * FROM students");
                showTable(rs, tb, "All Students");

            } else if (e.getSource() == sortButton) {
                String[] options = {"First Name", "Last Name", "Major"};
                int choice = JOptionPane.showOptionDialog(this, "Sort by:", "Sort",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

                String sql = switch (choice) {
                    case 0 -> "SELECT * FROM students ORDER BY first_name";
                    case 1 -> "SELECT * FROM students ORDER BY last_name";
                    case 2 -> "SELECT * FROM students ORDER BY major";
                    default -> "";
                };

                if (!sql.isEmpty()) {
                    ResultSet rs = stmt.executeQuery(sql);
                    showTable(rs, tb, "Sorted Students");
                }

            } else if (e.getSource() == searchButton) {
                String[] options = {"Student ID", "Last Name", "Major"};
                int choice = JOptionPane.showOptionDialog(this, "Search by:", "Search",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

                String column = switch (choice) {
                    case 0 -> "student_id";
                    case 1 -> "last_name";
                    case 2 -> "major";
                    default -> "";
                };

                String searchTerm = JOptionPane.showInputDialog("Enter search term:");
                ResultSet rs = stmt.executeQuery("SELECT * FROM students WHERE " + column + " LIKE '%" + searchTerm + "%'");
                showTable(rs, tb, "Search Results");

            } else if (e.getSource() == modifyButton) {
                String studentId = JOptionPane.showInputDialog("Enter student ID:");
                ResultSet rs = stmt.executeQuery("SELECT * FROM students WHERE student_id = '" + studentId + "'");

                if (rs.next()) {
                    String[] options = {"First Name", "Last Name", "Major", "Phone", "GPA", "Date of Birth"};
                    int choice = JOptionPane.showOptionDialog(this, "Select field to modify:", "Modify",
                            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

                    String column = switch (choice) {
                        case 0 -> "first_name";
                        case 1 -> "last_name";
                        case 2 -> "major";
                        case 3 -> "phone";
                        case 4 -> "gpa";
                        case 5 -> "date_of_birth";
                        default -> "";
                    };

                    String newValue = JOptionPane.showInputDialog("Enter new value:");
                    stmt.executeUpdate("UPDATE students SET " + column + " = '" + newValue + "' WHERE student_id = '" + studentId + "'");
                    JOptionPane.showMessageDialog(this, "Student data updated successfully.", "Updated", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Student not found.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showTable(ResultSet rs, Table tb, String title) throws SQLException {
        JTable table = new JTable(tb.buildTableModel(rs));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(22);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setGridColor(new Color(220, 220, 220));
        table.setShowVerticalLines(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(500, 300));
        JOptionPane.showMessageDialog(this, scrollPane, title, JOptionPane.PLAIN_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AppGUI().setVisible(true));
    }
}




//package com.java.collections;
//
//import javax.swing.*;
//import java.awt.*;
//import java.awt.event.*;
//import java.sql.*;
//
//public class AppGUI extends JFrame implements ActionListener {
//    private final JLabel studentIdLabel, firstNameLabel, lastNameLabel, majorLabel, phoneLabel, gpaLabel, dobLabel;
//    private final JTextField studentIdField, firstNameField, lastNameField, majorField, phoneField, gpaField, dobField;
//    private final JButton addButton, displayButton, sortButton, searchButton, modifyButton;
//
//    private Statement stmt;
//
//    public AppGUI() {
//        super("Student Database");
//        JPanel panel = new JPanel(new GridLayout(9, 2, 5, 5)); // 9 rows, 2 columns
//
//        // Initialize labels & text fields
//        studentIdLabel = new JLabel("Student ID:");
//        studentIdField = new JTextField(10);
//        firstNameLabel = new JLabel("First Name:");
//        firstNameField = new JTextField(10);
//        lastNameLabel = new JLabel("Last Name:");
//        lastNameField = new JTextField(10);
//        majorLabel = new JLabel("Major:");
//        majorField = new JTextField(10);
//        phoneLabel = new JLabel("Phone:");
//        phoneField = new JTextField(10);
//        gpaLabel = new JLabel("GPA:");
//        gpaField = new JTextField(10);
//        dobLabel = new JLabel("Date of Birth (yyyy-mm-dd):");
//        dobField = new JTextField(10);
//
//        // Initialize buttons
//        addButton = new JButton("Add");
//        displayButton = new JButton("Display");
//        sortButton = new JButton("Sort");
//        searchButton = new JButton("Search");
//        modifyButton = new JButton("Modify");
//
//        // Add action listeners
//        addButton.addActionListener(this);
//        displayButton.addActionListener(this);
//        sortButton.addActionListener(this);
//        searchButton.addActionListener(this);
//        modifyButton.addActionListener(this);
//
//        // Add components
//        panel.add(studentIdLabel); panel.add(studentIdField);
//        panel.add(firstNameLabel); panel.add(firstNameField);
//        panel.add(lastNameLabel); panel.add(lastNameField);
//        panel.add(majorLabel); panel.add(majorField);
//        panel.add(phoneLabel); panel.add(phoneField);
//        panel.add(gpaLabel); panel.add(gpaField);
//        panel.add(dobLabel); panel.add(dobField);
//        panel.add(addButton); panel.add(displayButton);
//        panel.add(sortButton); panel.add(searchButton);
//        panel.add(modifyButton);
//
//        // Frame setup
//        add(panel, BorderLayout.CENTER);
//        setSize(400, 400);
//        setLocationRelativeTo(null);
//        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//    }
//
//    @Override
//    public void actionPerformed(ActionEvent e) {
//        System.out.println("Button clicked: " + e.getActionCommand()); // Debug check
//
//        try (Connection conn = dbConnect.getConnection()) {
//            stmt = conn.createStatement();
//            Table tb = new Table();
//
//            if (e.getSource() == addButton) {
//                String sql = "INSERT INTO students VALUES('" + studentIdField.getText() + "', '"
//                        + firstNameField.getText() + "', '" + lastNameField.getText() + "', '" + majorField.getText()
//                        + "', '" + phoneField.getText() + "', '" + gpaField.getText() + "', '" + dobField.getText() + "')";
//                stmt.executeUpdate(sql);
//                JOptionPane.showMessageDialog(this, "Student added successfully.");
//
//            } else if (e.getSource() == displayButton) {
//                ResultSet rs = stmt.executeQuery("SELECT * FROM students");
//                JTable table = new JTable(tb.buildTableModel(rs));
//                JOptionPane.showMessageDialog(this, new JScrollPane(table));
//
//            } else if (e.getSource() == sortButton) {
//                String[] options = {"First Name", "Last Name", "Major"};
//                int choice = JOptionPane.showOptionDialog(this, "Sort by:", "Sort",
//                        JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
//
//                String sql = switch (choice) {
//                    case 0 -> "SELECT * FROM students ORDER BY first_name";
//                    case 1 -> "SELECT * FROM students ORDER BY last_name";
//                    case 2 -> "SELECT * FROM students ORDER BY major";
//                    default -> "";
//                };
//
//                if (!sql.isEmpty()) {
//                    ResultSet rs = stmt.executeQuery(sql);
//                    JTable table = new JTable(tb.buildTableModel(rs));
//                    JOptionPane.showMessageDialog(this, new JScrollPane(table));
//                }
//
//            } else if (e.getSource() == searchButton) {
//                String[] options = {"Student ID", "Last Name", "Major"};
//                int choice = JOptionPane.showOptionDialog(this, "Search by:", "Search",
//                        JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
//
//                String column = switch (choice) {
//                    case 0 -> "student_id";
//                    case 1 -> "last_name";
//                    case 2 -> "major";
//                    default -> "";
//                };
//
//                String searchTerm = JOptionPane.showInputDialog("Enter search term:");
//                ResultSet rs = stmt.executeQuery("SELECT * FROM students WHERE " + column + " LIKE '%" + searchTerm + "%'");
//                JTable table = new JTable(tb.buildTableModel(rs));
//                JOptionPane.showMessageDialog(this, new JScrollPane(table));
//
//            } else if (e.getSource() == modifyButton) {
//                String studentId = JOptionPane.showInputDialog("Enter student ID:");
//                ResultSet rs = stmt.executeQuery("SELECT * FROM students WHERE student_id = '" + studentId + "'");
//
//                if (rs.next()) {
//                    String[] options = {"First Name", "Last Name", "Major", "Phone", "GPA", "Date of Birth"};
//                    int choice = JOptionPane.showOptionDialog(this, "Select field to modify:", "Modify",
//                            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
//
//                    String column = switch (choice) {
//                        case 0 -> "first_name";
//                        case 1 -> "last_name";
//                        case 2 -> "major";
//                        case 3 -> "phone";
//                        case 4 -> "gpa";
//                        case 5 -> "date_of_birth";
//                        default -> "";
//                    };
//
//                    String newValue = JOptionPane.showInputDialog("Enter new value:");
//                    stmt.executeUpdate("UPDATE students SET " + column + " = '" + newValue + "' WHERE student_id = '" + studentId + "'");
//                    JOptionPane.showMessageDialog(this, "Student data updated successfully.");
//                } else {
//                    JOptionPane.showMessageDialog(this, "Student not found.");
//                }
//            }
//
//        } catch (SQLException ex) {
//            ex.printStackTrace();
//            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
//        }
//    }
//}
