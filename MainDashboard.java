import java.awt.*;
import javax.swing.*;

public class MainDashboard extends JFrame {

    public MainDashboard() {

        setTitle("Hostel Management System - Dashboard");
        setSize(800, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );

        mainPanel.setBackground(new Color(240, 245, 250));

        JLabel title = new JLabel("HOSTEL MANAGEMENT SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(25, 55, 90));
        title.setHorizontalAlignment(JLabel.CENTER);

        JLabel subtitle = new JLabel("MAIN DASHBOARD");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitle.setHorizontalAlignment(JLabel.CENTER);

        JPanel heading = new JPanel(new GridLayout(2, 1, 5, 5));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 25, 25));
        buttonPanel.setOpaque(false);

        JButton studentButton =
            createButton("STUDENT MANAGEMENT");

        JButton roomButton =
            createButton("ROOM MANAGEMENT");

        JButton feeButton =
            createButton("FEE MANAGEMENT");

        JButton allocationButton =
            createButton("ROOM ALLOCATION");

        buttonPanel.add(studentButton);
        buttonPanel.add(roomButton);
        buttonPanel.add(feeButton);
        buttonPanel.add(allocationButton);

        JLabel footer = new JLabel(
            "Hostel Management System | Java & MySQL"
        );
        footer.setHorizontalAlignment(JLabel.CENTER);
        footer.setFont(new Font("Arial", Font.PLAIN, 13));

        // Open Student Management
        studentButton.addActionListener(e -> {
            new StudentManagement().setVisible(true);
        });

        // Open Room Management
        roomButton.addActionListener(e -> {
            new RoomManagement().setVisible(true);
        });

        // Open Fee Management
        feeButton.addActionListener(e -> {
            new FeeManagement().setVisible(true);
        });

        // Open Room Allocation
        allocationButton.addActionListener(e -> {
            new RoomAllocation().setVisible(true);
        });

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        mainPanel.add(footer, BorderLayout.SOUTH);

        add(mainPanel);

        setVisible(true);
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(new Color(35, 85, 130));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new MainDashboard();
        });
    }
}
//javac -cp "../lib/mysql-connector-j-26.10.0.jar;." *.java
//java -cp "../lib/mysql-connector-j-26.10.0.jar;." MainDashboard
