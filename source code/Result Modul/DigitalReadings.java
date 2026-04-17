import java.awt.*;
import java.util.Map;
import java.util.LinkedHashMap;
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.sql.*;

/**
 * DigitalReadings — Tabular view of live election results.
 * Vote data loaded from the Result table in MySQL (not hardcoded).
 */
public class DigitalReadings extends JFrame {

    public DigitalReadings() {
        ResultAccessUtil.checkAndBlock(null);
        buildWindow();
    }

    protected void buildWindow() {
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { dispose(); }
        });
        setTitle("Digital Readings — Live Results");
        setSize(800, 600);

        getContentPane().add(new DigitalPanel());
        setVisible(true);
    }

    public static void main(String[] args) {
        new DigitalReadings();
    }
}

// ──────────────────────────────────────────────────────────────────────────────
class DigitalPanel extends JPanel {

    private Map<String, Integer> voteData;
    private int totalVotes = 0;

    DigitalPanel() {
        voteData = new LinkedHashMap<>();
        loadFromDatabase();
        setBackground(Color.WHITE);
    }

    /** Load live vote counts from Result table. */
    protected void loadFromDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/voting", "root", "root");
            Statement stmt = con.createStatement();
            ResultSet rs   = stmt.executeQuery(
                "SELECT candidate_Name, vote_count FROM Result ORDER BY vote_count DESC");
            while (rs.next()) {
                int votes = rs.getInt("vote_count");
                voteData.put(rs.getString("candidate_Name"), votes);
                totalVotes += votes;
            }
            con.close();
        } catch (Exception e) {
            System.out.println("DigitalReadings DB Error: " + e.getMessage());
            voteData.put("No Data", 0);
        }
    }

    // ── Drawing ────────────────────────────────────────────────────────────────
    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Title
        g2.setColor(new Color(0, 102, 0));
        g2.setFont(new Font("Arial", Font.BOLD, 22));
        g2.drawString("DIGITAL READINGS — LIVE RESULTS", 130, 70);

        // Separator line
        g2.setColor(Color.LIGHT_GRAY);
        g2.fillRect(40, 80, 720, 2);

        // Column headers
        g2.setColor(new Color(50, 50, 50));
        g2.setFont(new Font("Arial", Font.BOLD, 15));
        g2.drawString("RANK", 60,  125);
        g2.drawString("PARTY / CANDIDATE", 160, 125);
        g2.drawString("VOTES", 430, 125);
        g2.drawString("PERCENTAGE", 540, 125);
        g2.drawString("STATUS", 670, 125);

        g2.setColor(Color.LIGHT_GRAY);
        g2.fillRect(40, 132, 720, 1);

        // Rows
        int rowY    = 165;
        int rank    = 1;
        boolean winnerDone = false;

        for (Map.Entry<String, Integer> entry : voteData.entrySet()) {
            String party = entry.getKey();
            int    votes = entry.getValue();
            double pct   = totalVotes > 0 ? (votes * 100.0 / totalVotes) : 0;

            // Alternate row background
            if (rank % 2 == 0) {
                g2.setColor(new Color(245, 250, 245));
                g2.fillRect(40, rowY - 20, 720, 30);
            }

            // Highlight winner (rank 1)
            if (rank == 1 && !winnerDone) {
                g2.setColor(new Color(255, 255, 200));
                g2.fillRect(40, rowY - 20, 720, 30);
                winnerDone = true;
            }

            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.PLAIN, 14));
            g2.drawString(String.valueOf(rank),     60,  rowY);
            g2.drawString(party,                    160, rowY);
            g2.drawString(String.valueOf(votes),    430, rowY);
            g2.drawString(String.format("%.1f%%", pct), 540, rowY);

            // Status
            if (rank == 1) {
                g2.setColor(new Color(0, 140, 0));
                g2.setFont(new Font("Arial", Font.BOLD, 14));
                g2.drawString("WINNER", 670, rowY);
            } else {
                g2.setColor(Color.DARK_GRAY);
                g2.setFont(new Font("Arial", Font.PLAIN, 13));
                g2.drawString("—", 670, rowY);
            }

            rowY += 35;
            rank++;
        }

        // Footer
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(new Font("Arial", Font.ITALIC, 13));
        g2.drawString("Total Votes Cast: " + totalVotes, 60, rowY + 20);
        g2.drawString("Results declared at 8:00 PM — Election Day", 60, rowY + 40);
    }
}