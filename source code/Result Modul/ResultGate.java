import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.util.List;

/**
 * ResultGate — Single entry point for all election result views.
 *
 * - Enforces 8:00 PM declaration time via ResultAccessUtil.
 * - Provides buttons to view Bar Graph, Pie Chart, Digital Readings.
 * - "Send Winner Email" button: finds winner from DB, emails all voters.
 */
public class ResultGate extends JFrame implements ActionListener {

    private JButton btnBarGraph, btnPieGraph, btnDigitalReadings, btnSendWinnerEmail;
    private JLabel  titleLabel, timeLabel;

    private Connection con;
    private Statement  stmt;

    public ResultGate() {
        ResultAccessUtil.checkAndBlock(null);   // time-lock at 8 PM
        getConnection();
        setTitle("Election Result Declaration — 8:00 PM");
        setSize(460, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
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
            System.out.println("ResultGate DB Error: " + e.getMessage());
        }
    }

    // ── UI construction ────────────────────────────────────────────────────────
    private void buildUI() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(22, 35, 22, 35));

        titleLabel = new JLabel("ELECTION RESULTS", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(0, 102, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        timeLabel = new JLabel("Declared at 8:00 PM — Election Day", JLabel.CENTER);
        timeLabel.setFont(new Font("Arial", Font.ITALIC, 13));
        timeLabel.setForeground(Color.DARK_GRAY);
        timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel chooseLabel = new JLabel("Select a result view:", JLabel.CENTER);
        chooseLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        chooseLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnBarGraph          = createButton("Bar Graph");
        btnPieGraph          = createButton("Pie Chart");
        btnDigitalReadings   = createButton("Digital Readings");
        btnSendWinnerEmail   = createButton("Send Winner Email to All Voters");
        btnSendWinnerEmail.setBackground(new Color(0, 102, 153));
        btnSendWinnerEmail.setForeground(Color.WHITE);
        btnSendWinnerEmail.setOpaque(true);

        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(timeLabel);
        mainPanel.add(Box.createVerticalStrut(22));
        mainPanel.add(chooseLabel);
        mainPanel.add(Box.createVerticalStrut(14));
        mainPanel.add(btnBarGraph);
        mainPanel.add(Box.createVerticalStrut(8));
        mainPanel.add(btnPieGraph);
        mainPanel.add(Box.createVerticalStrut(8));
        mainPanel.add(btnDigitalReadings);
        mainPanel.add(Box.createVerticalStrut(18));
        mainPanel.add(btnSendWinnerEmail);

        getContentPane().add(mainPanel);
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.addActionListener(this);
        return btn;
    }

    // ── Action handling ────────────────────────────────────────────────────────
    @Override
    public void actionPerformed(ActionEvent ae) {
        if      (ae.getSource() == btnBarGraph)         new Bargraph();
        else if (ae.getSource() == btnPieGraph)         new Piegraph();
        else if (ae.getSource() == btnDigitalReadings)  new DigitalReadings();
        else if (ae.getSource() == btnSendWinnerEmail)  sendWinnerEmail();
    }

    // ── Winner email logic ─────────────────────────────────────────────────────
    private void sendWinnerEmail() {
        try {
            // Find winner (highest vote count)
            ResultSet rs1 = stmt.executeQuery(
                "SELECT candidate_Name, vote_count FROM Result "
                + "ORDER BY vote_count DESC LIMIT 1");
            if (!rs1.next()) {
                JOptionPane.showMessageDialog(this,
                    "No result data found in the database.",
                    "No Data", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String winnerName  = rs1.getString("candidate_Name");
            int    winnerVotes = rs1.getInt("vote_count");

            // Total votes
            ResultSet rs2 = stmt.executeQuery(
                "SELECT SUM(vote_count) AS total FROM Result");
            int totalVotes = rs2.next() ? rs2.getInt("total") : 0;

            // All voter emails
            List<String> emails = new ArrayList<>();
            ResultSet rs3 = stmt.executeQuery("SELECT email FROM Voter");
            while (rs3.next()) emails.add(rs3.getString("email"));

            if (emails.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No voter emails found in database.",
                    "No Voters", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Confirm before sending
            int confirm = JOptionPane.showConfirmDialog(this,
                "Winner  :  " + winnerName + "  (" + winnerVotes + " votes)\n"
                + "Total Votes Cast  :  " + totalVotes + "\n\n"
                + "Send result email to " + emails.size() + " voter(s)?",
                "Confirm Email Broadcast",
                JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            // Send in background thread so UI stays responsive
            final String wn = winnerName;
            final int wv    = winnerVotes;
            final int tv    = totalVotes;
            final List<String> fe = emails;
            new Thread(() -> {
                EmailUtil.sendWinnerAnnouncement(fe, wn, wv, tv);
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(null,
                        "Winner announcement sent to " + fe.size() + " voter(s)!",
                        "Emails Sent", JOptionPane.INFORMATION_MESSAGE));
            }).start();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Database error:\n" + e.getMessage(),
                "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ResultGate());
    }
}
