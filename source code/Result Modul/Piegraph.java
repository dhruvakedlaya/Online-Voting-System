import java.awt.*;
import java.util.Map;
import java.util.LinkedHashMap;
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.sql.*;

/**
 * Piegraph — Pie chart of live election results.
 * Vote data loaded from the Result table in MySQL (not hardcoded).
 */
class Piegraph extends JFrame {

    PiegraphBuild pie1;

    public Piegraph() {
        ResultAccessUtil.checkAndBlock(null);
        buildWindow();
    }

    protected void buildWindow() {
        Container con = getContentPane();
        pie1 = new PiegraphBuild();
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { dispose(); }
        });
        con.add(pie1);
        setTitle("PIE-CHART — Live Results");
        setSize(800, 600);
        setVisible(true);
    }

    public static void main(String[] args) {
        new Piegraph();
    }
}

// ──────────────────────────────────────────────────────────────────────────────
class PiegraphBuild extends JPanel {

    private Map<String, Integer> voteData;

    PiegraphBuild() {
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
                "SELECT candidate_Name, vote_count FROM Result ORDER BY candidate_Name");
            while (rs.next()) {
                voteData.put(rs.getString("candidate_Name"), rs.getInt("vote_count"));
            }
            con.close();
        } catch (Exception e) {
            System.out.println("Piegraph DB Error: " + e.getMessage());
            voteData.put("No Data", 1);
        }
    }

    // ── Colors ─────────────────────────────────────────────────────────────────
    private static final Color[] COLORS = {
        new Color(31, 119, 180),
        new Color(255, 127, 14),
        new Color(44, 160, 44),
        new Color(214, 39, 40),
        new Color(148, 103, 189),
        new Color(140, 86, 75),
        new Color(227, 119, 194)
    };

    // ── Drawing ────────────────────────────────────────────────────────────────
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Total votes
        int total = 0;
        for (int v : voteData.values()) total += v;
        if (total == 0) total = 1; // avoid division by zero

        // Title
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.drawString("PIE-CHART — LIVE RESULTS", 250, 55);

        // Draw pie
        int pieX = 250, pieY = 80, pieW = 250, pieH = 250;
        int startAngle = 90;
        int colorIdx   = 0;

        for (Map.Entry<String, Integer> entry : voteData.entrySet()) {
            int votes   = entry.getValue();
            int arcAngle = (int) Math.round((votes * 360.0) / total);

            Color c = COLORS[colorIdx % COLORS.length];
            g2.setColor(c);
            g2.fillArc(pieX, pieY, pieW, pieH, startAngle, arcAngle);
            g2.setColor(Color.WHITE);
            g2.drawArc(pieX, pieY, pieW, pieH, startAngle, arcAngle);

            startAngle += arcAngle;
            colorIdx++;
        }

        // Legend
        int legendX = 60, legendY = 370;
        colorIdx = 0;
        g2.setFont(new Font("Arial", Font.PLAIN, 13));

        for (Map.Entry<String, Integer> entry : voteData.entrySet()) {
            String party = entry.getKey();
            int    votes = entry.getValue();
            double pct   = (votes * 100.0) / total;

            Color c = COLORS[colorIdx % COLORS.length];
            g2.setColor(c);
            g2.fillRect(legendX, legendY - 12, 18, 18);
            g2.setColor(Color.BLACK);
            g2.drawRect(legendX, legendY - 12, 18, 18);
            g2.drawString(String.format("%-12s  %d votes  (%.1f%%)", party, votes, pct),
                          legendX + 25, legendY);
            legendY += 28;
            colorIdx++;
        }

        // Total
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(new Font("Arial", Font.ITALIC, 12));
        g2.drawString("Total Votes Cast: " + total, 60, legendY + 10);
    }
}
