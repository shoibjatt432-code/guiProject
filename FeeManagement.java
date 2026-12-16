import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;

public class FeeManagement extends JFrame {

    JTextField studentIdField, totalFeeField;
    JTextField paidAmountField, dueDateField;

    JTable table;
    DefaultTableModel model;

    int selectedId = -1;

    public FeeManagement() {

        setTitle("Fee Management System");
        setSize(950, 600);
        setLocationRelativeTo(null);
       setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel title = new JLabel("FEE MANAGEMENT SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setHorizontalAlignment(JLabel.CENTER);

        // Fee Form
        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(
            BorderFactory.createTitledBorder("Fee Details")
        );

        studentIdField = new JTextField();
        totalFeeField = new JTextField();
        paidAmountField = new JTextField();
        dueDateField = new JTextField();

        form.add(new JLabel("Student ID:"));
        form.add(studentIdField);

        form.add(new JLabel("Total Fee:"));
        form.add(totalFeeField);

        form.add(new JLabel("Paid Amount:"));
        form.add(paidAmountField);

        form.add(new JLabel("Due Date (YYYY-MM-DD):"));
        form.add(dueDateField);

        // Buttons
        JButton addButton = new JButton("Add Fee");
        JButton updateButton = new JButton("Update Fee");
        JButton deleteButton = new JButton("Delete Fee");
        JButton clearButton = new JButton("Clear");

        JPanel buttons = new JPanel();

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(buttons, BorderLayout.SOUTH);

        // Fee Table
        model = new DefaultTableModel(
            new String[]{
                "Fee ID", "Student ID", "Student Name",
                "Total Fee", "Paid Amount", "Due Amount", "Due Date"
            }, 0
        );

        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);

        // Button Actions
        addButton.addActionListener(e -> addFee());
        updateButton.addActionListener(e -> updateFee());
        deleteButton.addActionListener(e -> deleteFee());
        clearButton.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedFee();
            }
        });

        loadFees();

        setVisible(true);
    }

    // VALIDATE INPUT
    private boolean validateFields() {

        try {
            int studentId = Integer.parseInt(
                studentIdField.getText().trim()
            );

            BigDecimal total = new BigDecimal(
                totalFeeField.getText().trim()
            );

            BigDecimal paid = new BigDecimal(
                paidAmountField.getText().trim()
            );

            if (studentId <= 0 || total.signum() <= 0
                    || paid.signum() < 0
                    || paid.compareTo(total) > 0) {

                JOptionPane.showMessageDialog(
                    this, "Enter valid student ID and fee amounts."
                );
                return false;
            }

            Date.valueOf(dueDateField.getText().trim());

            return true;

        } catch ( IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                this,
                "Enter valid numbers and date (YYYY-MM-DD)."
            );
            return false;
        }
    }

    // ADD FEE
    private void addFee() {

        if (!validateFields()) return;

        String sql = "INSERT INTO fees "
            + "(student_id, total_fee, paid_amount, due_date) "
            + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(
                studentIdField.getText().trim()
            ));

            ps.setBigDecimal(2, new BigDecimal(
                totalFeeField.getText().trim()
            ));

            ps.setBigDecimal(3, new BigDecimal(
                paidAmountField.getText().trim()
            ));

            ps.setDate(4, Date.valueOf(
                dueDateField.getText().trim()
            ));

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Fee Added Successfully!"
            );

            clearFields();
            loadFees();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this, "Database Error: " + e.getMessage()
            );
        }
    }

    // VIEW FEES
    private void loadFees() {

        model.setRowCount(0);

        String sql =
            "SELECT f.fee_id, f.student_id, s.name, "
            + "f.total_fee, f.paid_amount, "
            + "(f.total_fee - f.paid_amount) AS due_amount, "
            + "f.due_date "
            + "FROM fees f "
            + "JOIN students s ON f.student_id = s.student_id "
            + "ORDER BY f.fee_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("fee_id"),
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getBigDecimal("total_fee"),
                    rs.getBigDecimal("paid_amount"),
                    rs.getBigDecimal("due_amount"),
                    rs.getDate("due_date")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this, e.getMessage()
            );
        }
    }

    // SELECT FEE
    private void loadSelectedFee() {

        int row = table.getSelectedRow();

        if (row == -1) return;

        selectedId = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        studentIdField.setText(
            model.getValueAt(row, 1).toString()
        );

        totalFeeField.setText(
            model.getValueAt(row, 3).toString()
        );

        paidAmountField.setText(
            model.getValueAt(row, 4).toString()
        );

        dueDateField.setText(
            model.getValueAt(row, 6).toString()
        );
    }

    // UPDATE FEE
    private void updateFee() {

        if (selectedId == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select a fee record first."
            );
            return;
        }

        if (!validateFields()) return;

        String sql = "UPDATE fees SET student_id=?, "
            + "total_fee=?, paid_amount=?, due_date=? "
            + "WHERE fee_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, Integer.parseInt(
                studentIdField.getText().trim()
            ));

            ps.setBigDecimal(2, new BigDecimal(
                totalFeeField.getText().trim()
            ));

            ps.setBigDecimal(3, new BigDecimal(
                paidAmountField.getText().trim()
            ));

            ps.setDate(4, Date.valueOf(
                dueDateField.getText().trim()
            ));

            ps.setInt(5, selectedId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Fee Updated Successfully!"
            );

            clearFields();
            loadFees();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this, e.getMessage()
            );
        }
    }

    // DELETE FEE
    private void deleteFee() {

        if (selectedId == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select a fee record first."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this fee?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM fees WHERE fee_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, selectedId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Fee Deleted Successfully!"
            );

            clearFields();
            loadFees();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this, e.getMessage()
            );
        }
    }

    // CLEAR FORM
    private void clearFields() {

        studentIdField.setText("");
        totalFeeField.setText("");
        paidAmountField.setText("");
        dueDateField.setText("");

        selectedId = -1;
        table.clearSelection();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new FeeManagement();
        });
    }
}