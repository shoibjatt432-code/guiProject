import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class RoomAllocation extends JFrame {

    JTextField studentIdField, roomIdField, dateField;
    JTable table;
    DefaultTableModel model;

    int selectedAllocationId = -1;

    public RoomAllocation() {

        setTitle("Room Allocation System");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel title = new JLabel("ROOM ALLOCATION SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setHorizontalAlignment(JLabel.CENTER);

        // Allocation Form
        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBorder(
            BorderFactory.createTitledBorder("Allocation Details")
        );

        studentIdField = new JTextField();
        roomIdField = new JTextField();
        dateField = new JTextField(LocalDate.now().toString());

        form.add(new JLabel("Student ID:"));
        form.add(studentIdField);

        form.add(new JLabel("Room ID:"));
        form.add(roomIdField);

        form.add(new JLabel("Allocation Date (YYYY-MM-DD):"));
        form.add(dateField);

        // Buttons
        JButton allocateButton = new JButton("Allocate Room");
        JButton vacateButton = new JButton("Vacate Room");
        JButton clearButton = new JButton("Clear");

        JPanel buttons = new JPanel();
        buttons.add(allocateButton);
        buttons.add(vacateButton);
        buttons.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(buttons, BorderLayout.SOUTH);

        // Allocation Table
        model = new DefaultTableModel(
            new String[]{
                "Allocation ID",
                "Student ID",
                "Student Name",
                "Room ID",
                "Room Number",
                "Allocation Date"
            }, 0
        );

        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);

        allocateButton.addActionListener(e -> allocateRoom());
        vacateButton.addActionListener(e -> vacateRoom());
        clearButton.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedAllocation();
            }
        });

        loadAllocations();

        setVisible(true);
    }

    // ALLOCATE ROOM
    private void allocateRoom() {

        String studentText = studentIdField.getText().trim();
        String roomText = roomIdField.getText().trim();
        String dateText = dateField.getText().trim();

        int studentId;
        int roomId;
        Date allocationDate;

        try {
            studentId = Integer.parseInt(studentText);
            roomId = Integer.parseInt(roomText);
            allocationDate = Date.valueOf(dateText);

            if (studentId <= 0 || roomId <= 0) {
                JOptionPane.showMessageDialog(
                    this, "Enter valid Student ID and Room ID."
                );
                return;
            }

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                this, "Enter valid IDs and date (YYYY-MM-DD)."
            );
            return;
        }

        String roomSql =
            "SELECT capacity FROM rooms WHERE room_id=?";

        String countSql =
            "SELECT COUNT(*) FROM allocations WHERE room_id=?";

        String insertSql =
            "INSERT INTO allocations "
            + "(student_id, room_id, allocation_date) "
            + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            // Check room exists and get capacity
            int capacity;

            try (PreparedStatement ps =
                    con.prepareStatement(roomSql)) {

                ps.setInt(1, roomId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        JOptionPane.showMessageDialog(
                            this, "Room ID does not exist."
                        );
                        return;
                    }

                    capacity = rs.getInt("capacity");
                }
            }

            // Check current room occupancy
            int occupied;

            try (PreparedStatement ps =
                    con.prepareStatement(countSql)) {

                ps.setInt(1, roomId);

                try (ResultSet rs = ps.executeQuery()) {

                    rs.next();
                    occupied = rs.getInt(1);
                }
            }

            if (occupied >= capacity) {
                JOptionPane.showMessageDialog(
                    this, "Room is already full!"
                );
                return;
            }

            // Save allocation
            try (PreparedStatement ps =
                    con.prepareStatement(insertSql)) {

                ps.setInt(1, studentId);
                ps.setInt(2, roomId);
                ps.setDate(3, allocationDate);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(
                    this, "Room Allocated Successfully!"
                );
            }

            clearFields();
            loadAllocations();

        } catch (SQLIntegrityConstraintViolationException e) {

            JOptionPane.showMessageDialog(
                this,
                "Student already has an allocation, "
                + "or the Student ID is invalid."
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this, "Database Error: " + e.getMessage()
            );
        }
    }

    // VIEW ALLOCATIONS
    private void loadAllocations() {

        model.setRowCount(0);

        String sql =
            "SELECT a.allocation_id, a.student_id, s.name, "
            + "a.room_id, r.room_number, a.allocation_date "
            + "FROM allocations a "
            + "JOIN students s ON a.student_id=s.student_id "
            + "JOIN rooms r ON a.room_id=r.room_id "
            + "ORDER BY a.allocation_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("allocation_id"),
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getInt("room_id"),
                    rs.getString("room_number"),
                    rs.getDate("allocation_date")
                });
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this, e.getMessage()
            );
        }
    }

    // SELECT ALLOCATION
    private void loadSelectedAllocation() {

        int row = table.getSelectedRow();

        if (row == -1) return;

        selectedAllocationId = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        studentIdField.setText(
            model.getValueAt(row, 1).toString()
        );

        roomIdField.setText(
            model.getValueAt(row, 3).toString()
        );

        dateField.setText(
            model.getValueAt(row, 5).toString()
        );
    }

    // VACATE ROOM
    private void vacateRoom() {

        if (selectedAllocationId == -1) {

            JOptionPane.showMessageDialog(
                this, "Please select an allocation first."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to vacate this room?",
            "Confirm Vacate",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql =
            "DELETE FROM allocations WHERE allocation_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, selectedAllocationId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Room Vacated Successfully!"
            );

            clearFields();
            loadAllocations();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this, e.getMessage()
            );
        }
    }

    // CLEAR FORM
    private void clearFields() {

        studentIdField.setText("");
        roomIdField.setText("");
        dateField.setText(LocalDate.now().toString());

        selectedAllocationId = -1;
        table.clearSelection();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new RoomAllocation();
        });
    }
}