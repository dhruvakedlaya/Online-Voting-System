import java.awt.*;
import java.util.Map;
import java.util.TreeMap;
import java.awt.event.*;
import javax.swing.*;
import java.util.*;
import java.sql.*;

/**
 * Bargraph — Bar chart of live election results.
 * Vote data loaded from the Result table in MySQL (not hardcoded).
 */
class Bargraph extends JFrame {

    BuildBarGraph bargraph;

    public Bargraph() {
        ResultAccessUtil.checkAndBlock(null);
        buildWindow();
    }

    protected void buildWindow() {
        Container con = getContentPane();
        bargraph = new BuildBarGraph();
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { dispose(); }
        });
        con.add(bargraph);
        setTitle("BAR-CHART — Live Results");
        setSize(800, 600);
        setVisible(true);
    }

    public static void main(String[] args) {
        new Bargraph();
    }
}

// ──────────────────────────────────────────────────────────────────────────────
class BuildBarGraph extends JPanel {

    private Map<String, Integer> voteData;

    BuildBarGraph() {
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
            System.out.println("Bargraph DB Error: " + e.getMessage());
            voteData.put("No Data", 0);
        }
    }

    // ── Drawing ────────────────────────────────────────────────────────────────
    private static final Color[] COLORS = {
        new Color(31, 119, 180),   // blue
        new Color(255, 127, 14),   // orange
        new Color(44, 160, 44),    // green
        new Color(214, 39, 40),    // red
        new Color(148, 103, 189),  // purple
        new Color(140, 86, 75),    // brown
        new Color(227, 119, 194)   // pink
    };

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int total = 0;
        for (int v : voteData.values()) total += v;
        int maxVotes = voteData.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        if (maxVotes == 0) maxVotes = 1;

        // Chart area bounds
        int chartLeft = 60, chartBottom = 490, chartTop = 100, chartRight = 750;
        int chartHeight = chartBottom - chartTop;
        int barCount    = voteData.size();
        int barWidth    = Math.min(80, (chartRight - chartLeft) / Math.max(barCount, 1) - 20);

        // Title
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.drawString("BAR-CHART — LIVE RESULTS", 230, 60);

        // Axes
        g2.setColor(Color.DARK_GRAY);
        g2.drawLine(chartLeft, chartTop, chartLeft, chartBottom);
        g2.drawLine(chartLeft, chartBottom, chartRight, chartBottom);

        // Y-axis label
        g2.setFont(new Font("Arial", Font.PLAIN, 11));
        g2.drawString("Votes", 5, (chartTop + chartBottom) / 2);

        int x = chartLeft + 30;
        int colorIdx = 0;

        for (Map.Entry<String, Integer> entry : voteData.entrySet()) {
            String party = entry.getKey();
            int    votes = entry.getValue();

            int barHeight = (int) ((votes * (double) chartHeight) / maxVotes);
            int barY      = chartBottom - barHeight;

            // Bar fill
            Color c = COLORS[colorIdx % COLORS.length];
            g2.setColor(c);
            g2.fillRect(x, barY, barWidth, barHeight);

            // Bar border
            g2.setColor(c.darker());
            g2.drawRect(x, barY, barWidth, barHeight);

            // Vote count above bar
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            g2.drawString(String.valueOf(votes), x + barWidth / 2 - 10, barY - 5);

            // Party name below bar
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString(party, x + barWidth / 2 - g2.getFontMetrics().stringWidth(party) / 2,
                          chartBottom + 18);

            x += barWidth + 20;
            colorIdx++;
        }

        // Total votes
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(new Font("Arial", Font.ITALIC, 12));
        g2.drawString("Total Votes Cast: " + total, chartLeft, chartBottom + 40);
    }
}