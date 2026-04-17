import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;

/**
 * Login — Voter Login Screen
 *
 * Authentication uses Voter ID + Password (NOT name).
 * After login:
 *  - If has_voted = 1  → inform user they already voted, exit.
 *  - If has_voted = 0  → open VotingClient (client.java) to cast vote.
 */
public class Login extends JFrame implements ActionListener {

    private JLabel         idLabel, passLabel;
    private JTextField     voterIdField;
    private JPasswordField passField;
    private JButton        loginBtn, registerBtn, exitBtn;

    private Connection con;
    private Statement  stmt;

    public Login() {
        super("Online Voting System — Login");
        getConnection();
        buildUI();
        setSize(460, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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

        // Title bar
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(0, 102, 0));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        JLabel title = new JLabel("ONLINE VOTING SYSTEM", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        titlePanel.add(title);
        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // Form
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 12, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(25, 50, 10, 50));

        idLabel = new JLabel("Voter ID:");
        idLabel.setFont(new Font("Arial", Font.BOLD, 14));
        voterIdField = new JTextField(20);
        voterIdField.setFont(new Font("Arial", Font.PLAIN, 14));

        passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passField = new JPasswordField(20);
        passField.setFont(new Font("Arial", Font.PLAIN, 14));

        // Allow Enter key on password field to trigger login
        passField.addActionListener(this);
        passField.setActionCommand("LOGIN_ENTER");

        formPanel.add(idLabel);    formPanel.add(voterIdField);
        formPanel.add(passLabel);  formPanel.add(passField);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        loginBtn    = new JButton("Login");
        registerBtn = new JButton("Register");
        exitBtn     = new JButton("Exit");

        for (JButton b : new JButton[]{loginBtn, registerBtn, exitBtn}) {
            b.setFont(new Font("Arial", Font.BOLD, 13));
            b.addActionListener(this);
            btnPanel.add(b);
        }
        loginBtn.setBackground(new Color(0, 122, 0));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setOpaque(true);

        mainPanel.add(btnPanel, BorderLayout.SOUTH);
        getContentPane().add(mainPanel);
    }

    // ── Action handling ────────────────────────────────────────────────────────
    public void actionPerformed(ActionEvent ae) {

        if (ae.getSource() == exitBtn) {
            System.exit(0);
        }

        if (ae.getSource() == registerBtn) {
            dispose();
            new Register();
            return;
        }

        // Login button OR Enter key on password field
        if (ae.getSource() == loginBtn || "LOGIN_ENTER".equals(ae.getActionCommand())) {

            String voterId  = voterIdField.getText().trim();
            String password = new String(passField.getPassword()).trim();

            if (voterId.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Please enter your Voter ID and Password.",
                    "Login", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // ── Silent admin check (no visual indication to voters) ─────────
            if (isAdminLogin(voterId, password)) {
                dispose();
                SwingUtilities.invokeLater(() -> new AdminPanel());
                return;
            }

            try {
                String sql =
                    "SELECT voter_id, full_name, email, has_voted FROM Voter "
                    + "WHERE voter_id='" + voterId + "' AND password='" + password + "'";
                ResultSet rs = stmt.executeQuery(sql);

                if (!rs.next()) {
                    JOptionPane.showMessageDialog(this,
                        "Invalid Voter ID or Password.\nPlease try again.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
                    passField.setText("");
                    voterIdField.requestFocus();
                    return;
                }

                int    hasVoted  = rs.getInt("has_voted");
                String fullName  = rs.getString("full_name");
                String email     = rs.getString("email");

                // ── Already voted check ─────────────────────────────────────
                if (hasVoted == 1) {
                    JOptionPane.showMessageDialog(this,
                        "You have already cast your vote.\n\n"
                        + "Only ONE vote per voter is allowed.\n"
                        + "Thank you for participating in the election!",
                        "Vote Already Registered", JOptionPane.INFORMATION_MESSAGE);
                    System.exit(0);
                    return;
                }

                // ── Proceed to voting ───────────────────────────────────────
                dispose();
                new client(voterId, fullName, email);

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                    "Database error:\n" + e.getMessage(),
                    "DB Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Silently checks if the given credentials belong to an admin.
     * Returns true if admin, false otherwise (including on DB errors).
     * This method deliberately produces NO output or dialog on failure.
     */
    private boolean isAdminLogin(String id, String pass) {
        try {
            ResultSet rs = stmt.executeQuery(
                "SELECT admin_id FROM Admin "
                + "WHERE admin_id='" + id + "' AND password='" + pass + "'");
            return rs.next();
        } catch (SQLException e) {
            return false;   // Admin table missing or error → treat as non-admin
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login());
    }
}
