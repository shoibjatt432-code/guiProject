import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class RoomManagement extends JFrame {

    JTextField roomNumberField, capacityField;
    JComboBox<String> roomTypeBox;
    JTable table;
    DefaultTableModel model;

    int selectedId = -1;

    public RoomManagement() {

        setTitle("Room Management System");
        setSize(800, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel title = new JLabel("ROOM MANAGEMENT SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setHorizontalAlignment(JLabel.CENTER);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBorder(
            BorderFactory.createTitledBorder("Room Details")
        );

        roomNumberField = new JTextField();
        roomTypeBox = new JComboBox<>(
            new String[]{"Single", "Double", "Triple", "Dormitory"}
        );
        capacityField = new JTextField();

        form.add(new JLabel("Room Number:"));
        form.add(roomNumberField);

        form.add(new JLabel("Room Type:"));
        form.add(roomTypeBox);

        form.add(new JLabel("Capacity:"));
        form.add(capacityField);

        JButton addButton = new JButton("Add Room");
        JButton updateButton = new JButton("Update Room");
        JButton deleteButton = new JButton("Delete Room");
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

        model = new DefaultTableModel(
            new String[]{"ID", "Room Number", "Room Type", "Capacity"},
            0
        );

        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);

        addButton.addActionListener(e -> addRoom());
        updateButton.addActionListener(e -> updateRoom());
        deleteButton.addActionListener(e -> deleteRoom());
        clearButton.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRoom();
            }
        });

        loadRooms();

        setVisible(true);
    }

    // ADD ROOM
    private void addRoom() {

        String number = roomNumberField.getText().trim();
        String type = roomTypeBox.getSelectedItem().toString();
        String capacityText = capacityField.getText().trim();

        if (number.isEmpty() || capacityText.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Please enter room number and capacity."
            );
            return;
        }

        int capacity;

        try {
            capacity = Integer.parseInt(capacityText);

            if (capacity <= 0) {
                JOptionPane.showMessageDialog(
                    this, "Capacity must be greater than zero."
                );
                return;
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this, "Enter a valid capacity."
            );
            return;
        }

        String sql = "INSERT INTO rooms "
                + "(room_number, room_type, capacity) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, number);
            ps.setString(2, type);
            ps.setInt(3, capacity);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Room Added Successfully!"
            );

            clearFields();
            loadRooms();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // VIEW ROOMS
    private void loadRooms() {

        model.setRowCount(0);

        String sql = "SELECT * FROM rooms ORDER BY room_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("room_id"),
                    rs.getString("room_number"),
                    rs.getString("room_type"),
                    rs.getInt("capacity")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // SELECT ROOM
    private void loadSelectedRoom() {

        int row = table.getSelectedRow();

        if (row == -1) return;

        selectedId = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        roomNumberField.setText(
            model.getValueAt(row, 1).toString()
        );

        roomTypeBox.setSelectedItem(
            model.getValueAt(row, 2).toString()
        );

        capacityField.setText(
            model.getValueAt(row, 3).toString()
        );
    }

    // UPDATE ROOM
    private void updateRoom() {

        if (selectedId == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select a room first."
            );
            return;
        }

        String number = roomNumberField.getText().trim();
        String capacityText = capacityField.getText().trim();

        if (number.isEmpty() || capacityText.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Please fill all required fields."
            );
            return;
        }

        int capacity;

        try {
            capacity = Integer.parseInt(capacityText);

            if (capacity <= 0) {
                JOptionPane.showMessageDialog(
                    this, "Capacity must be greater than zero."
                );
                return;
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this, "Enter a valid capacity."
            );
            return;
        }

        String sql = "UPDATE rooms SET room_number=?, "
                + "room_type=?, capacity=? WHERE room_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, number);
            ps.setString(2, roomTypeBox.getSelectedItem().toString());
            ps.setInt(3, capacity);
            ps.setInt(4, selectedId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Room Updated Successfully!"
            );

            clearFields();
            loadRooms();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // DELETE ROOM
    private void deleteRoom() {

        if (selectedId == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select a room first."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this room?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM rooms WHERE room_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, selectedId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Room Deleted Successfully!"
            );

            clearFields();
            loadRooms();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Cannot delete this room if it has an allocation.\n"
                + e.getMessage()
            );
        }
    }

    // CLEAR FIELDS
    private void clearFields() {

        roomNumberField.setText("");
        capacityField.setText("");
        roomTypeBox.setSelectedIndex(0);

        selectedId = -1;
        table.clearSelection();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new RoomManagement();
        });
    }
}