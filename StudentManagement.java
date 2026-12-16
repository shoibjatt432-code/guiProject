import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentManagement extends JFrame {

    JTextField nameField, phoneField, courseField, addressField;
    JComboBox<String> genderBox;
    JTable table;
    DefaultTableModel model;

    int selectedId = -1;

    public StudentManagement() {

        setTitle("Student Management System");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("STUDENT MANAGEMENT SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setHorizontalAlignment(JLabel.CENTER);


        // Student Form
        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Student Details"));

        nameField = new JTextField();
        genderBox = new JComboBox<>(
            new String[]{"Male", "Female", "Other"}
        );
        phoneField = new JTextField();
        courseField = new JTextField();
        addressField = new JTextField();

        form.add(new JLabel("Student Name:"));
        form.add(nameField);

        form.add(new JLabel("Gender:"));
        form.add(genderBox);

        form.add(new JLabel("Phone:"));
        form.add(phoneField);

        form.add(new JLabel("Course:"));
        form.add(courseField);

        form.add(new JLabel("Address:"));
        form.add(addressField);

        // Buttons
        JButton addButton = new JButton("Add Student");
        JButton updateButton = new JButton("Update Student");
        JButton deleteButton = new JButton("Delete Student");
        JButton clearButton = new JButton("Clear");

        JPanel buttons = new JPanel();

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(buttons, BorderLayout.SOUTH);

        // Student Table
        model = new DefaultTableModel(
            new String[]{
                "ID", "Name", "Gender", "Phone",
                "Course", "Address"
            }, 0
        );

        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
JPanel upperPanel = new JPanel(new BorderLayout(10, 10));

upperPanel.add(title, BorderLayout.NORTH);
upperPanel.add(topPanel, BorderLayout.CENTER);

mainPanel.add(upperPanel, BorderLayout.NORTH);
mainPanel.add(scrollPane, BorderLayout.CENTER);
        add(mainPanel);

        // Button Actions
        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        clearButton.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedStudent();
            }
        });

        loadStudents();

        setVisible(true);
    }

    // ADD STUDENT
    private void addStudent() {

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String course = courseField.getText().trim();
        String address = addressField.getText().trim();
        String gender = (String) genderBox.getSelectedItem();

        if (name.isEmpty() || phone.isEmpty() || course.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Please enter Name, Phone and Course."
            );
            return;
        }

        String sql = "INSERT INTO students "
                + "(name, gender, phone, course, address) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, name);
            ps.setString(2, gender);
            ps.setString(3, phone);
            ps.setString(4, course);
            ps.setString(5, address);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Student Added Successfully!"
            );

            clearFields();
            loadStudents();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // VIEW STUDENTS
    private void loadStudents() {

        model.setRowCount(0);

        String sql = "SELECT * FROM students ORDER BY student_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("gender"),
                    rs.getString("phone"),
                    rs.getString("course"),
                    rs.getString("address")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // SELECT STUDENT
    private void loadSelectedStudent() {

        int row = table.getSelectedRow();

        if (row == -1) return;

        selectedId = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        nameField.setText(
            model.getValueAt(row, 1).toString()
        );

        genderBox.setSelectedItem(
            model.getValueAt(row, 2).toString()
        );

        phoneField.setText(
            model.getValueAt(row, 3).toString()
        );

        courseField.setText(
            model.getValueAt(row, 4).toString()
        );

        addressField.setText(
            model.getValueAt(row, 5) == null
                ? "" : model.getValueAt(row, 5).toString()
        );
    }

    // UPDATE STUDENT
    private void updateStudent() {

        if (selectedId == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select a student first."
            );
            return;
        }

        String sql = "UPDATE students SET name=?, gender=?, "
                + "phone=?, course=?, address=? WHERE student_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, genderBox.getSelectedItem().toString());
            ps.setString(3, phoneField.getText().trim());
            ps.setString(4, courseField.getText().trim());
            ps.setString(5, addressField.getText().trim());
            ps.setInt(6, selectedId);

            if (ps.executeUpdate() > 0) {

                JOptionPane.showMessageDialog(
                    this, "Student Updated Successfully!"
                );

                clearFields();
                loadStudents();
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // DELETE STUDENT
    private void deleteStudent() {

        if (selectedId == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select a student first."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this student?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM students WHERE student_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, selectedId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Student Deleted Successfully!"
            );

            clearFields();
            loadStudents();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not delete student. Check whether this student "
                + "has a fee record or room allocation.\n" + e.getMessage()
            );
        }
    }

    // CLEAR FORM
    private void clearFields() {

        nameField.setText("");
        phoneField.setText("");
        courseField.setText("");
        addressField.setText("");
        genderBox.setSelectedIndex(0);

        selectedId = -1;
        table.clearSelection();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new StudentManagement();
        });
    }
}