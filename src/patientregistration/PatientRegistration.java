package patientregistration;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PatientRegistration extends JFrame {
    JTextField nameField, ageField, phoneField, emailField, searchField;
    JTextArea addressArea;
    JComboBox<String> genderBox, bloodBox;
    JButton registerButton, clearButton, searchButton, updateButton, deleteButton;
    JTable patientTable;
    DefaultTableModel tableModel;
    PatientBackend backend = new PatientBackend();
    int selectedId = -1;

    PatientRegistration() {
        setTitle("Hospital Patient Management System");
        setSize(1000, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel heading = new JLabel("HOSPITAL PATIENT REGISTRATION", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(Color.BLUE);
        main.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Patient Details"));
        nameField = new JTextField();
        ageField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        addressArea = new JTextArea(3, 15);
        genderBox = new JComboBox<>(new String[]{"Select", "Male", "Female", "Other"});
        bloodBox = new JComboBox<>(new String[]{"Select", "A+", "A-", "B+", "B-",
                "O+", "O-", "AB+", "AB-"});

        form.add(new JLabel("Patient Name:")); form.add(nameField);
        form.add(new JLabel("Age:")); form.add(ageField);
        form.add(new JLabel("Gender:")); form.add(genderBox);
        form.add(new JLabel("Phone:")); form.add(phoneField);
        form.add(new JLabel("Email:")); form.add(emailField);
        form.add(new JLabel("Blood Group:")); form.add(bloodBox);
        form.add(new JLabel("Address:")); form.add(new JScrollPane(addressArea));

        JPanel buttons = new JPanel();
        registerButton = new JButton("Register Patient");
        updateButton = new JButton("Edit / Update");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("Clear");
        buttons.add(registerButton); buttons.add(updateButton);
        buttons.add(deleteButton); buttons.add(clearButton);

        JPanel formPanel = new JPanel(new BorderLayout(10, 10));
        formPanel.add(form, BorderLayout.CENTER);
        formPanel.add(buttons, BorderLayout.SOUTH);

        JPanel searchPanel = new JPanel();
        searchField = new JTextField(15);
        searchButton = new JButton("Search");
        searchPanel.add(new JLabel("Patient ID:"));
        searchPanel.add(searchField); searchPanel.add(searchButton);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.add(searchPanel, BorderLayout.NORTH);
        center.add(formPanel, BorderLayout.CENTER);
        main.add(center, BorderLayout.CENTER);

        String[] columns = {"Patient ID", "Name", "Age", "Gender", "Phone", "Blood Group"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        patientTable = new JTable(tableModel);
        JScrollPane scroll = new JScrollPane(patientTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Saved Patient Records"));
        scroll.setPreferredSize(new Dimension(900, 200));
        main.add(scroll, BorderLayout.SOUTH);
        add(main);

        registerButton.addActionListener(e -> registerPatient());
        searchButton.addActionListener(e -> searchPatient());
        updateButton.addActionListener(e -> updatePatient());
        deleteButton.addActionListener(e -> deletePatient());
        clearButton.addActionListener(e -> clearForm());
        patientTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedPatient();
        });

        refreshTable();
        setVisible(true);
    }

    void registerPatient() {
        if (!validateForm()) return;
        try {
            Patient p = backend.register(nameField.getText().trim(),
                    Integer.parseInt(ageField.getText().trim()),
                    (String) genderBox.getSelectedItem(), phoneField.getText().trim(),
                    emailField.getText().trim(), (String) bloodBox.getSelectedItem(),
                    addressArea.getText().trim());
            refreshTable();
            JOptionPane.showMessageDialog(this, "Patient saved successfully!\nPatient ID: " + p.id);
            clearForm();
        } catch (Exception e) { showError(e); }
    }

    void searchPatient() {
        try {
            int id = Integer.parseInt(searchField.getText().trim().replace("PAT-", ""));
            Patient p = backend.search(id);
            if (p == null) {
                JOptionPane.showMessageDialog(this, "Patient not found!");
                return;
            }
            displayPatient(p);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid ID, such as PAT-1001");
        }
    }

    void displayPatient(Patient p) {
        selectedId = p.id;
        nameField.setText(p.name);
        ageField.setText(String.valueOf(p.age));
        phoneField.setText(p.phone);
        emailField.setText(p.email);
        addressArea.setText(p.address);
        genderBox.setSelectedItem(p.gender);
        bloodBox.setSelectedItem(p.blood);
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (Integer.parseInt(tableModel.getValueAt(i, 0).toString()) == p.id) {
                patientTable.setRowSelectionInterval(i, i);
                break;
            }
        }
    }

    void loadSelectedPatient() {
        int row = patientTable.getSelectedRow();
        if (row == -1) return;
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        Patient p = backend.search(id);
        if (p != null) displayPatient(p);
    }

    void updatePatient() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Search or select a patient first!");
            return;
        }
        if (!validateForm()) return;
        try {
            boolean result = backend.update(selectedId, nameField.getText().trim(),
                    Integer.parseInt(ageField.getText().trim()),
                    (String) genderBox.getSelectedItem(), phoneField.getText().trim(),
                    emailField.getText().trim(), (String) bloodBox.getSelectedItem(),
                    addressArea.getText().trim());
            if (result) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Patient details updated successfully!");
                clearForm();
            }
        } catch (Exception e) { showError(e); }
    }

    void deletePatient() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Select a patient first!");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Delete this patient?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                backend.delete(selectedId);
                refreshTable();
                clearForm();
                JOptionPane.showMessageDialog(this, "Patient deleted successfully!");
            } catch (Exception e) { showError(e); }
        }
    }

    boolean validateForm() {
        String name = nameField.getText().trim();
        String age = ageField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || age.isEmpty() || phone.isEmpty()
                || addressArea.getText().trim().isEmpty()
                || genderBox.getSelectedIndex() == 0 || bloodBox.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields!");
            return false;
        }
        try {
            int a = Integer.parseInt(age);
            if (a < 1 || a > 120) {
                JOptionPane.showMessageDialog(this, "Invalid age!");
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Age must be numeric!");
            return false;
        }
        if (!phone.matches("[0-9]{10}")) {
            JOptionPane.showMessageDialog(this, "Enter a valid 10-digit phone number!");
            return false;
        }
        if (!email.isEmpty() && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            JOptionPane.showMessageDialog(this, "Invalid email!");
            return false;
        }
        return true;
    }

    void refreshTable() {
        tableModel.setRowCount(0);
        for (Patient p : backend.getAllPatients()) {
            tableModel.addRow(new Object[]{p.id, p.name, p.age, p.gender, p.phone, p.blood});
        }
    }

    void clearForm() {
        nameField.setText(""); ageField.setText(""); phoneField.setText("");
        emailField.setText(""); addressArea.setText(""); searchField.setText("");
        genderBox.setSelectedIndex(0); bloodBox.setSelectedIndex(0);
        selectedId = -1;
        patientTable.clearSelection();
    }

    void showError(Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PatientRegistration());
    }
}