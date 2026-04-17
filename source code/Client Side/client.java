import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;

/**
 * client — Voting UI
 *
 * Launched by Login.java after successful authentication.
 * Loads candidates LIVE from the database (Candidate table).
 * Enforces one-vote-only:
 *   - On vote: updates Result table + sets Voter.has_voted = 1
 *   - Sends email confirmation via EmailUtil
 *   - Disables all Vote buttons immediately after one click
 *   - After OK dialog → exits
 *
 * If user logs in again later, Login.java blocks them before this screen.
 */
class client extends JFrame implements ActionListener {

    private String voterId, voterName, voterEmail;

    private Connection con;
    private Statement  stmt;

    private ArrayList<JButton> voteButtons    = new ArrayList<>();
    private ArrayList<String>  candidateNames = new ArrayList<>();
    private boolean            voted          = false;   // extra in-session guard

    // ── Constructor ────────────────────────────────────────────────────────────
    public client(String voterId, String voterName, String voterEmail) {
        super("Online Voting System — Cast Your Vote");
        this.voterId    = voterId;
        this.voterName  = voterName;
        this.voterEmail = voterEmail;

        getConnection();
        buildUI();

        setSize(720, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                int r = JOptionPane.showConfirmDialog(null,
                    "Are you sure you want to exit without voting?",
                    "Exit", JOptionPane.YES_NO_OPTION);
                if (r == JOptionPane.YES_OPTION) System.exit(0);
            }
        });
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
                "Database connection failed: " + e.getMessage(),
                "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── UI construction ────────────────────────────────────────────────────────
    private void buildUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // ── Header ─────────────────────────────────────────────────────────
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 0));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel lTitle = new JLabel("CAST YOUR VOTE", JLabel.LEFT);
        lTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lTitle.setForeground(Color.WHITE);

        JLabel lVoter = new JLabel(voterName + "  |  ID: " + voterId, JLabel.RIGHT);
        lVoter.setFont(new Font("Arial", Font.PLAIN, 13));
        lVoter.setForeground(new Color(200, 255, 200));

        headerPanel.add(lTitle, BorderLayout.WEST);
        headerPanel.add(lVoter, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // ── Candidates Panel ───────────────────────────────────────────────
        JPanel candidatesPanel = new JPanel();
        candidatesPanel.setLayout(new BoxLayout(candidatesPanel, BoxLayout.Y_AXIS));
        candidatesPanel.setBackground(Color.WHITE);
        candidatesPanel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel instruction = new JLabel(
            "Select your candidate and click VOTE. Your vote is FINAL and cannot be changed.");
        instruction.setFont(new Font("Arial", Font.ITALIC, 13));
        instruction.setForeground(new Color(180, 0, 0));
        instruction.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        candidatesPanel.add(instruction);

        // Load candidates from Candidate table
        try {
            ResultSet rs = stmt.executeQuery(
                "SELECT candidate_Name, candidate_Dsc FROM Candidate ORDER BY candidate_Name");

            while (rs.next()) {
                String name = rs.getString("candidate_Name");
                String dsc  = rs.getString("candidate_Dsc");
                candidateNames.add(name);

                // ── Row panel for this candidate ────────────────────────────
                JPanel row = new JPanel(new BorderLayout(10, 0));
                row.setBackground(Color.WHITE);
                row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    BorderFactory.createEmptyBorder(12, 14, 12, 14)));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));

                JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 4));
                infoPanel.setBackground(Color.WHITE);
                JLabel nameLabel = new JLabel(name);
                nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
                JLabel dscLabel  = new JLabel(dsc);
                dscLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                dscLabel.setForeground(Color.DARK_GRAY);
                infoPanel.add(nameLabel);
                infoPanel.add(dscLabel);

                JButton voteBtn = new JButton("VOTE");
                voteBtn.setFont(new Font("Arial", Font.BOLD, 13));
                voteBtn.setBackground(new Color(0, 122, 0));
                voteBtn.setForeground(Color.WHITE);
                voteBtn.setOpaque(true);
                voteBtn.setPreferredSize(new Dimension(110, 38));
                voteBtn.addActionListener(this);
                voteButtons.add(voteBtn);

                row.add(infoPanel, BorderLayout.CENTER);
                row.add(voteBtn,   BorderLayout.EAST);

                candidatesPanel.add(row);
                candidatesPanel.add(Box.createVerticalStrut(8));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Failed to load candidates from database:\n" + e.getMessage(),
                "DB Error", JOptionPane.ERROR_MESSAGE);
        }

        JScrollPane scroll = new JScrollPane(candidatesPanel);
        scroll.setBorder(null);
        mainPanel.add(scroll, BorderLayout.CENTER);

        // ── Footer ─────────────────────────────────────────────────────────
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(new Color(245, 245, 245));
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        JLabel footerLabel = new JLabel(
            "Your vote is confidential and cannot be changed once submitted.");
        footerLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        footerLabel.setForeground(Color.GRAY);
        footerPanel.add(footerLabel);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        getContentPane().add(mainPanel);
    }

    // ── Action handling ────────────────────────────────────────────────────────
    public void actionPerformed(ActionEvent ae) {
        if (voted) return;   // extra safety: ignore clicks after a vote

        for (int i = 0; i < voteButtons.size(); i++) {
            if (ae.getSource() == voteButtons.get(i)) {

                final String chosenCandidate = candidateNames.get(i);

                // Confirm dialog
                int confirm = JOptionPane.showConfirmDialog(this,
                    "You are about to vote for:  " + chosenCandidate + "\n\n"
                    + "This action is FINAL and cannot be undone.\n"
                    + "Are you sure?",
                    "Confirm Your Vote",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

                if (confirm != JOptionPane.YES_OPTION) return;

                // ── Immediately disable ALL vote buttons ────────────────────
                voted = true;
                for (JButton btn : voteButtons) {
                    btn.setEnabled(false);
                    btn.setText("—");
                    btn.setBackground(Color.LIGHT_GRAY);
                }

                try {
                    // 1. Update Result table (increment vote count)
                    stmt.executeUpdate(
                        "UPDATE Result SET vote_count = vote_count + 1 "
                        + "WHERE candidate_Name = '" + chosenCandidate + "'");

                    // 2. Mark voter as has_voted = 1 (prevents second vote)
                    stmt.executeUpdate(
                        "UPDATE Voter SET has_voted = 1 "
                        + "WHERE voter_id = '" + voterId + "'");

                    // 3. Send confirmation email in background thread
                    new Thread(() ->
                        EmailUtil.sendVoteConfirmation(voterEmail, voterName, chosenCandidate)
                    ).start();

                    // 4. Show success message
                    JOptionPane.showMessageDialog(this,
                        "Your vote for  '"  + chosenCandidate + "'  has been registered!\n\n"
                        + "A confirmation email will be sent to:\n" + voterEmail + "\n\n"
                        + "Thank you for participating in the election.",
                        "Vote Successful",
                        JOptionPane.INFORMATION_MESSAGE);

                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this,
                        "Vote could not be saved:\n" + e.getMessage(),
                        "DB Error", JOptionPane.ERROR_MESSAGE);
                }

                System.exit(0);
                break;
            }
        }
    }

    // Allow running directly (launches Login instead)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login());
    }
}
