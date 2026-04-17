import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.sql.*;

/**
 * AdminPanel — Hidden Administration Dashboard
 *
 * Launched silently from Login.java when admin credentials are entered.
 * No reference to this class appears on the voter login screen.
 *
 * Features:
 *  - Tab 1: Add / View Voting Panels
 *  - Tab 2: Add / View Candidates (linked to a panel)
 *  - Logout returns to Login screen
 */
public class AdminPanel extends JFrame implements ActionListener {

    private Connection con;

    // ── Tab 1 — Voting Panels ──────────────────────────────────────────────────
    private JTextField        panelNameField, panelDscField;
    private JButton           addPanelBtn, updatePanelBtn, refreshPanelBtn, deletePanelBtn;
    private JTable            panelTable;
    private DefaultTableModel panelModel;

    // ── Tab 2 — Candidates ────────────────────────────────────────────────────
    private JTextField        candNameField, candDscField;
    private JComboBox<String> panelCombo;
    private JButton           addCandBtn, updateCandBtn, refreshCandBtn, deleteCandBtn;
    private JTable            candTable;
    private DefaultTableModel candModel;

    // ── Header ────────────────────────────────────────────────────────────────
    private JButton logoutBtn;

    // ─────────────────────────────────────────────────────────────────────────
    public AdminPanel() {
        super("Online Voting System — Administration");
        getConnection();
        buildUI();
        setSize(860, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setVisible(true);
        refresh();
    }

    // ── Database ──────────────────────────────────────────────────────────────
    private void getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                      "jdbc:mysql://localhost:3306/voting", "root", "root");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Database connection failed:\n" + e.getMessage(),
                "DB Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private Statement newStmt() throws SQLException {
        return con.createStatement();
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());

        // Header
        root.add(buildHeader(), BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 13));
        tabs.addTab("  Voting Panels  ", buildPanelTab());
        tabs.addTab("  Candidates  ",    buildCandidateTab());
        root.add(tabs, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(new Color(235, 235, 235));
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        JLabel fl = new JLabel("Admin session is active. All changes are saved directly to the database.");
        fl.setFont(new Font("Arial", Font.ITALIC, 11));
        fl.setForeground(Color.DARK_GRAY);
        footer.add(fl);
        root.add(footer, BorderLayout.SOUTH);

        getContentPane().add(root);
    }

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(new Color(18, 55, 100));
        h.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        JPanel left = new JPanel(new GridLayout(2, 1));
        left.setOpaque(false);
        JLabel title = new JLabel("ADMIN CONTROL PANEL");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Online Voting System — Restricted Access");
        sub.setFont(new Font("Arial", Font.PLAIN, 12));
        sub.setForeground(new Color(160, 200, 255));
        left.add(title);
        left.add(sub);
        h.add(left, BorderLayout.WEST);

        logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 12));
        logoutBtn.setBackground(new Color(190, 40, 40));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setOpaque(true);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(this);
        h.add(logoutBtn, BorderLayout.EAST);

        return h;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TAB 1 — VOTING PANELS
    // ─────────────────────────────────────────────────────────────────────────
    private JPanel buildPanelTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 12));
        tab.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        tab.setBackground(new Color(248, 250, 255));

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(titledBorder("Add New Voting Panel"));

        GridBagConstraints g = gbc();

        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        form.add(boldLabel("Panel Name :"), g);
        g.gridx = 1; g.weightx = 1.0;
        panelNameField = textField();
        form.add(panelNameField, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0;
        form.add(boldLabel("Description :"), g);
        g.gridx = 1; g.weightx = 1.0;
        panelDscField = textField();
        form.add(panelDscField, g);

        g.gridx = 1; g.gridy = 2;
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setBackground(Color.WHITE);
        addPanelBtn     = actionBtn("Add Panel",       new Color(20, 100, 180));
        updatePanelBtn  = actionBtn("Update Selected", new Color(20, 160, 100));
        refreshPanelBtn = actionBtn("Refresh",         new Color(80, 80, 80));
        deletePanelBtn  = actionBtn("Delete Selected", new Color(180, 40, 40));
        addPanelBtn.addActionListener(this);
        updatePanelBtn.addActionListener(this);
        refreshPanelBtn.addActionListener(this);
        deletePanelBtn.addActionListener(this);
        row.add(addPanelBtn);
        row.add(updatePanelBtn);
        row.add(refreshPanelBtn);
        row.add(deletePanelBtn);
        form.add(row, g);

        tab.add(form, BorderLayout.NORTH);

        // Table
        panelModel = new DefaultTableModel(new String[]{"ID", "Panel Name", "Description"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        panelTable = styledTable(panelModel, new int[]{50, 220, 400});
        panelTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = panelTable.getSelectedRow();
                if(r >= 0) {
                    panelNameField.setText(panelModel.getValueAt(r, 1).toString());
                    panelDscField.setText(panelModel.getValueAt(r, 2).toString());
                }
            }
        });
        tab.add(new JScrollPane(panelTable), BorderLayout.CENTER);

        return tab;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TAB 2 — CANDIDATES
    // ─────────────────────────────────────────────────────────────────────────
    private JPanel buildCandidateTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 12));
        tab.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        tab.setBackground(new Color(248, 250, 255));

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(titledBorder("Add New Candidate"));

        GridBagConstraints g = gbc();

        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        form.add(boldLabel("Candidate Name :"), g);
        g.gridx = 1; g.weightx = 1.0;
        candNameField = textField();
        form.add(candNameField, g);

        g.gridx = 0; g.gridy = 1; g.weightx = 0;
        form.add(boldLabel("Description / Party :"), g);
        g.gridx = 1; g.weightx = 1.0;
        candDscField = textField();
        form.add(candDscField, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0;
        form.add(boldLabel("Assign to Panel :"), g);
        g.gridx = 1; g.weightx = 1.0;
        panelCombo = new JComboBox<>();
        panelCombo.setFont(new Font("Arial", Font.PLAIN, 13));
        form.add(panelCombo, g);

        g.gridx = 1; g.gridy = 3;
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setBackground(Color.WHITE);
        addCandBtn     = actionBtn("Add Candidate",   new Color(20, 100, 180));
        updateCandBtn  = actionBtn("Update Selected", new Color(20, 160, 100));
        refreshCandBtn = actionBtn("Refresh",         new Color(80, 80, 80));
        deleteCandBtn  = actionBtn("Delete Selected", new Color(180, 40, 40));
        addCandBtn.addActionListener(this);
        updateCandBtn.addActionListener(this);
        refreshCandBtn.addActionListener(this);
        deleteCandBtn.addActionListener(this);
        row.add(addCandBtn);
        row.add(updateCandBtn);
        row.add(refreshCandBtn);
        row.add(deleteCandBtn);
        form.add(row, g);

        tab.add(form, BorderLayout.NORTH);

        // Table
        candModel = new DefaultTableModel(
                new String[]{"ID", "Candidate Name", "Description / Party", "Voting Panel"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        candTable = styledTable(candModel, new int[]{50, 180, 260, 220});
        candTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = candTable.getSelectedRow();
                if(r >= 0) {
                    candNameField.setText(candModel.getValueAt(r, 1).toString());
                    candDscField.setText(candModel.getValueAt(r, 2).toString());
                    Object panel = candModel.getValueAt(r, 3);
                    if (panel != null) panelCombo.setSelectedItem(panel.toString());
                }
            }
        });
        tab.add(new JScrollPane(candTable), BorderLayout.CENTER);

        return tab;
    }

    // ── Actions ───────────────────────────────────────────────────────────────
    public void actionPerformed(ActionEvent ae) {
        Object src = ae.getSource();

        if (src == logoutBtn)      { doLogout();        return; }
        if (src == addPanelBtn)    { addPanel();         return; }
        if (src == updatePanelBtn) { updatePanel();      return; }
        if (src == refreshPanelBtn){ loadPanels();  loadCombo(); return; }
        if (src == deletePanelBtn) { deletePanel();      return; }
        if (src == addCandBtn)     { addCandidate();     return; }
        if (src == updateCandBtn)  { updateCandidate();  return; }
        if (src == refreshCandBtn) { loadCandidates();   return; }
        if (src == deleteCandBtn)  { deleteCandidate();  return; }
    }

    private void doLogout() {
        int r = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new Login());
        }
    }

    // ── Add Panel ─────────────────────────────────────────────────────────────
    private void addPanel() {
        String name = panelNameField.getText().trim();
        String dsc  = panelDscField.getText().trim();
        if (name.isEmpty()) {
            warn("Panel Name cannot be empty."); return;
        }
        try {
            Statement s = newStmt();
            ResultSet rs = s.executeQuery(
                "SELECT panel_Name FROM votingPanel WHERE panel_Name='" + name + "'");
            if (rs.next()) { warn("A panel with this name already exists."); return; }

            s.executeUpdate(
                "INSERT INTO votingPanel (panel_Name, panel_Dsc) VALUES ('"
                + name + "','" + dsc + "')");
            info("Voting Panel '" + name + "' added successfully.");
            panelNameField.setText("");
            panelDscField.setText("");
            loadPanels();
            loadCombo();
        } catch (SQLException e) { err("Add panel failed: " + e.getMessage()); }
    }

    // ── Update Panel ──────────────────────────────────────────────────────────
    private void updatePanel() {
        int row = panelTable.getSelectedRow();
        if (row < 0) { warn("Please select a panel to update."); return; }
        String oldName = (String) panelModel.getValueAt(row, 1);
        String name = panelNameField.getText().trim();
        String dsc  = panelDscField.getText().trim();
        if (name.isEmpty()) { warn("Panel Name cannot be empty."); return; }

        try {
            Statement s = newStmt();
            if (!oldName.equals(name)) {
                ResultSet rs = s.executeQuery(
                    "SELECT panel_Name FROM votingPanel WHERE panel_Name='" + name + "'");
                if (rs.next()) { warn("A panel with this name already exists."); return; }
            }

            s.executeUpdate("UPDATE votingPanel SET panel_Name='" + name + "', panel_Dsc='" + dsc + "' WHERE panel_Name='" + oldName + "'");
            if (!oldName.equals(name)) {
                s.executeUpdate("UPDATE Result SET panel_Name='" + name + "' WHERE panel_Name='" + oldName + "'");
            }
            
            info("Voting Panel updated successfully.");
            loadPanels();
            loadCombo();
        } catch (SQLException e) { err("Update panel failed: " + e.getMessage()); }
    }

    // ── Delete Panel ──────────────────────────────────────────────────────────
    private void deletePanel() {
        int row = panelTable.getSelectedRow();
        if (row < 0) { warn("Please select a panel to delete."); return; }
        String name = (String) panelModel.getValueAt(row, 1);
        int r = JOptionPane.showConfirmDialog(this,
            "Delete panel '" + name + "'?\nAll results linked to this panel will also be removed.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            Statement s = newStmt();
            s.executeUpdate("DELETE FROM Result      WHERE panel_Name='" + name + "'");
            s.executeUpdate("DELETE FROM votingPanel WHERE panel_Name='" + name + "'");
            info("Panel '" + name + "' deleted.");
            loadPanels();
            loadCombo();
            loadCandidates();
        } catch (SQLException e) { err("Delete failed: " + e.getMessage()); }
    }

    // ── Add Candidate ─────────────────────────────────────────────────────────
    private void addCandidate() {
        String name  = candNameField.getText().trim();
        String dsc   = candDscField.getText().trim();
        String panel = (String) panelCombo.getSelectedItem();

        if (name.isEmpty()) { warn("Candidate Name cannot be empty."); return; }
        if (panel == null)  { warn("Please add a Voting Panel first."); return; }

        try {
            Statement s = newStmt();
            ResultSet rs = s.executeQuery(
                "SELECT candidate_Name FROM Candidate WHERE candidate_Name='" + name + "'");
            if (rs.next()) { warn("A candidate with this name already exists."); return; }

            s.executeUpdate(
                "INSERT INTO Candidate (candidate_Name, candidate_Dsc) VALUES ('"
                + name + "','" + dsc + "')");
            s.executeUpdate(
                "INSERT INTO Result (candidate_Name, panel_Name, vote_count) VALUES ('"
                + name + "','" + panel + "', 0)");

            info("Candidate '" + name + "' added to panel '" + panel + "'.");
            candNameField.setText("");
            candDscField.setText("");
            loadCandidates();
        } catch (SQLException e) { err("Add candidate failed: " + e.getMessage()); }
    }

    // ── Update Candidate ──────────────────────────────────────────────────────
    private void updateCandidate() {
        int row = candTable.getSelectedRow();
        if (row < 0) { warn("Please select a candidate to update."); return; }
        String oldName = (String) candModel.getValueAt(row, 1);
        String name  = candNameField.getText().trim();
        String dsc   = candDscField.getText().trim();
        String panel = (String) panelCombo.getSelectedItem();

        if (name.isEmpty()) { warn("Candidate Name cannot be empty."); return; }
        if (panel == null)  { warn("Please add a Voting Panel first."); return; }

        try {
            Statement s = newStmt();
            if (!oldName.equals(name)) {
                ResultSet rs = s.executeQuery(
                    "SELECT candidate_Name FROM Candidate WHERE candidate_Name='" + name + "'");
                if (rs.next()) { warn("A candidate with this name already exists."); return; }
            }

            s.executeUpdate("UPDATE Candidate SET candidate_Name='" + name + "', candidate_Dsc='" + dsc + "' WHERE candidate_Name='" + oldName + "'");
            s.executeUpdate("UPDATE Result SET candidate_Name='" + name + "', panel_Name='" + panel + "' WHERE candidate_Name='" + oldName + "'");

            info("Candidate updated successfully.");
            loadCandidates();
        } catch (SQLException e) { err("Update candidate failed: " + e.getMessage()); }
    }

    // ── Delete Candidate ──────────────────────────────────────────────────────
    private void deleteCandidate() {
        int row = candTable.getSelectedRow();
        if (row < 0) { warn("Please select a candidate to delete."); return; }
        String name = (String) candModel.getValueAt(row, 1);
        int r = JOptionPane.showConfirmDialog(this,
            "Delete candidate '" + name + "'?\nTheir votes in the Result table will also be removed.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            Statement s = newStmt();
            s.executeUpdate("DELETE FROM Result    WHERE candidate_Name='" + name + "'");
            s.executeUpdate("DELETE FROM Candidate WHERE candidate_Name='" + name + "'");
            info("Candidate '" + name + "' deleted.");
            loadCandidates();
        } catch (SQLException e) { err("Delete failed: " + e.getMessage()); }
    }

    // ── Load Data ─────────────────────────────────────────────────────────────
    private void refresh() {
        loadPanels();
        loadCombo();
        loadCandidates();
    }

    private void loadPanels() {
        panelModel.setRowCount(0);
        try {
            ResultSet rs = newStmt().executeQuery(
                "SELECT voting_panel_id, panel_Name, panel_Dsc FROM votingPanel ORDER BY voting_panel_id");
            while (rs.next())
                panelModel.addRow(new Object[]{ rs.getInt(1), rs.getString(2), rs.getString(3) });
        } catch (SQLException e) { err("Load panels: " + e.getMessage()); }
    }

    private void loadCombo() {
        panelCombo.removeAllItems();
        try {
            ResultSet rs = newStmt().executeQuery(
                "SELECT panel_Name FROM votingPanel ORDER BY voting_panel_id");
            while (rs.next()) panelCombo.addItem(rs.getString(1));
        } catch (SQLException e) { err("Load combo: " + e.getMessage()); }
    }

    private void loadCandidates() {
        candModel.setRowCount(0);
        try {
            ResultSet rs = newStmt().executeQuery(
                "SELECT c.candidate_id, c.candidate_Name, c.candidate_Dsc, r.panel_Name " +
                "FROM Candidate c " +
                "LEFT JOIN Result r ON c.candidate_Name = r.candidate_Name " +
                "ORDER BY c.candidate_id");
            while (rs.next())
                candModel.addRow(new Object[]{
                    rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)
                });
        } catch (SQLException e) { err("Load candidates: " + e.getMessage()); }
    }

    // ── UI Helpers ────────────────────────────────────────────────────────────
    private JLabel boldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        return l;
    }

    private JTextField textField() {
        JTextField f = new JTextField(22);
        f.setFont(new Font("Arial", Font.PLAIN, 13));
        return f;
    }

    private JButton actionBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JTable styledTable(DefaultTableModel model, int[] colWidths) {
        JTable t = new JTable(model);
        t.setFont(new Font("Arial", Font.PLAIN, 13));
        t.setRowHeight(30);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setGridColor(new Color(220, 225, 235));
        t.setShowGrid(true);
        t.setSelectionBackground(new Color(180, 215, 255));
        JTableHeader th = t.getTableHeader();
        th.setFont(new Font("Arial", Font.BOLD, 13));
        th.setBackground(new Color(18, 55, 100));
        th.setForeground(Color.WHITE);
        th.setReorderingAllowed(false);
        if (colWidths != null) {
            for (int i = 0; i < colWidths.length && i < t.getColumnCount(); i++) {
                t.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
            }
        }
        return t;
    }

    private Border titledBorder(String title) {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(18, 55, 100), 2),
                " " + title + " ",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 13),
                new Color(18, 55, 100)),
            BorderFactory.createEmptyBorder(6, 10, 10, 10));
    }

    private GridBagConstraints gbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets  = new Insets(7, 10, 7, 10);
        g.anchor  = GridBagConstraints.WEST;
        g.fill    = GridBagConstraints.HORIZONTAL;
        return g;
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }
    private void err(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
