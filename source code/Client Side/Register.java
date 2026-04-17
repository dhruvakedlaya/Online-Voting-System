import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;

/**
 * Register — Voter Registration Form
 * Collects voter details, validates, and inserts into the Voter table.
 * Uses Voter ID (unique) + Password for authentication (not name).
 */
public class Register extends JFrame implements ActionListener {

    private JTextField     nameField, voterIdField, emailField, phoneField, addressField, dobField;
    private JPasswordField passwordField;
    private JComboBox<String> nationalityCombo;
    private JButton        registerBtn, cancelBtn;

    private Connection con;
    private Statement  stmt;

    public Register() {
        super("Online Voting System — Voter Registration");
        getConnection();
        buildUI();
        setSize(560, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setVisible(true);
    }

    // ── DB connection ──────────────────────────────────────────────────────────
    private void getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con  = DriverManager.getConnection(
                       "jdbc:mysql://localhost:3306/voting", "root", "root");
            stmt = con.createStatement();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Database connection failed:\n" + e.getMessage(),
                "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── UI construction ────────────────────────────────────────────────────────
    private void buildUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(0, 102, 0));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel title = new JLabel("VOTER REGISTRATION", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        headerPanel.add(title);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form (8 rows × 2 cols)
        JPanel formPanel = new JPanel(new GridLayout(8, 2, 10, 12));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 35, 10, 35));

        formPanel.add(boldLabel("Full Name:"));
        nameField = textField(); formPanel.add(nameField);

        formPanel.add(boldLabel("Voter ID (unique):"));
        voterIdField = textField(); formPanel.add(voterIdField);

        formPanel.add(boldLabel("Password:"));
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 13));
        formPanel.add(passwordField);

        formPanel.add(boldLabel("Email Address:"));
        emailField = textField(); formPanel.add(emailField);

        formPanel.add(boldLabel("Phone No:"));
        phoneField = textField(); formPanel.add(phoneField);

        // Phone: digits only
        phoneField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                    getToolkit().beep(); e.consume();
                }
            }
        });

        formPanel.add(boldLabel("Address:"));
        addressField = textField(); formPanel.add(addressField);

        formPanel.add(boldLabel("Date of Birth (DD-Mon-YYYY):"));
        dobField = textField(); formPanel.add(dobField);

        formPanel.add(boldLabel("Nationality:"));
        nationalityCombo = new JComboBox<>(new String[]{
            "India", "USA", "England", "Pakistan", "Russia",
            "Japan", "China", "Brazil", "Germany"
        });
        nationalityCombo.setFont(new Font("Arial", Font.PLAIN, 13));
        formPanel.add(nationalityCombo);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        registerBtn = new JButton("Register");
        cancelBtn   = new JButton("Back to Login");
        registerBtn.setFont(new Font("Arial", Font.BOLD, 13));
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 13));
        registerBtn.setBackground(new Color(0, 122, 0));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setOpaque(true);
        registerBtn.addActionListener(this);
        cancelBtn.addActionListener(this);
        btnPanel.add(registerBtn);
        btnPanel.add(cancelBtn);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        getContentPane().add(mainPanel);
    }

    private JLabel boldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        return l;
    }

    private JTextField textField() {
        JTextField f = new JTextField(20);
        f.setFont(new Font("Arial", Font.PLAIN, 13));
        return f;
    }

    // ── Action handling ────────────────────────────────────────────────────────
    public void actionPerformed(ActionEvent ae) {

        if (ae.getSource() == cancelBtn) {
            dispose();
            new Login();
            return;
        }

        if (ae.getSource() == registerBtn) {
            String name        = nameField.getText().trim();
            String voterId     = voterIdField.getText().trim();
            String password    = new String(passwordField.getPassword()).trim();
            String email       = emailField.getText().trim();
            String phone       = phoneField.getText().trim();
            String address     = addressField.getText().trim();
            String dob         = dobField.getText().trim();
            String nationality = (String) nationalityCombo.getSelectedItem();

            // ── Validation ──────────────────────────────────────────────────
            if (name.isEmpty() || voterId.isEmpty() || password.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Full Name, Voter ID, Password, and Email are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (password.length() < 4) {
                JOptionPane.showMessageDialog(this,
                    "Password must be at least 4 characters.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                // ── Check Voter ID uniqueness ───────────────────────────────
                ResultSet rs = stmt.executeQuery(
                    "SELECT voter_id FROM Voter WHERE voter_id='" + voterId + "'");
                if (rs.next()) {
                    JOptionPane.showMessageDialog(this,
                        "Voter ID '" + voterId + "' is already registered.\n"
                        + "Please use a different Voter ID.",
                        "Voter ID Already Taken", JOptionPane.ERROR_MESSAGE);
                    voterIdField.setText("");
                    voterIdField.requestFocus();
                    return;
                }

                // ── Insert into Voter table ─────────────────────────────────
                String sql =
                    "INSERT INTO Voter "
                    + "(voter_id, password, full_name, email, phone, address, dob, nationality, has_voted) "
                    + "VALUES ('"
                    + voterId     + "', '"
                    + password    + "', '"
                    + name        + "', '"
                    + email       + "', '"
                    + phone       + "', '"
                    + address     + "', '"
                    + dob         + "', '"
                    + nationality + "', 0)";
                stmt.executeUpdate(sql);

                JOptionPane.showMessageDialog(this,
                    "Registration Successful!\n\n"
                    + "Voter ID : " + voterId + "\n"
                    + "Name     : " + name    + "\n\n"
                    + "Please login with your Voter ID and Password to cast your vote.",
                    "Registration Complete", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new Login();

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                    "Database error during registration:\n" + e.getMessage(),
                    "DB Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Register());
    }
}
