package ui;

import data.CSVHandler;
import model.*;
import service.StampManager;
import service.UserManager;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class AdminFrame extends JFrame {

    private final User currentUser;
    private final StampManager stampManager;
    private final UserManager userManager;
    private final JFrame parent;

    public AdminFrame(User user, StampManager sm, UserManager um, JFrame parent) {
        this.currentUser = user;
        this.stampManager = sm;
        this.userManager = um;
        this.parent = parent;
        setTitle("NPC - Admin Panel");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(920, 640);
        setMinimumSize(new Dimension(720, 520));
        setLocationRelativeTo(null);
        setResizable(true);
        initComponents();
    }

    private void initComponents() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(new Color(245, 247, 252));

        // Header
        JPanel hdr = new JPanel();
        hdr.setLayout(new BoxLayout(hdr, BoxLayout.Y_AXIS));
        hdr.setBackground(new Color(140, 70, 10));
        hdr.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel t = new JLabel("Admin Panel");
        t.setFont(new Font("Segoe UI", Font.BOLD, 17));
        t.setForeground(Color.WHITE);
        JLabel s = new JLabel("Manage users, stamp catalogue, and marketplace");
        s.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        s.setForeground(new Color(255, 210, 160));
        hdr.add(t);
        hdr.add(s);

        // Stats row
        List<User> allUsers = userManager.getAllUsers();
        List<Stamp> allStamps = stampManager.getAllStamps();
        int totalOwned = allUsers.stream().mapToInt(u -> stampManager.getOwnedStampsByUser(u.getId()).size()).sum();
        double totalVal = allUsers.stream().mapToDouble(u ->
            stampManager.getOwnedStampsByUser(u.getId()).stream().mapToDouble(o ->
                allStamps.stream().filter(st -> st.getName().equals(o.getStampName()))
                    .mapToDouble(Stamp::calculateEstimatedValue).findFirst().orElse(0)).sum()).sum();

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 10, 0));
        statsRow.setBackground(new Color(245, 247, 252));
        statsRow.setBorder(BorderFactory.createEmptyBorder(14, 16, 10, 16));
        statsRow.add(statCard("Total users", String.valueOf(allUsers.size()), "registered members"));
        statsRow.add(statCard("Catalogue size", String.valueOf(allStamps.size()), "stamps available"));
        statsRow.add(statCard("Stamps owned", String.valueOf(totalOwned), "across all users"));
        statsRow.add(statCard("Total portfolio", String.format("£%.0f", totalVal), "estimated combined"));

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabs.setForeground(new Color(25, 30, 50));
        tabs.addTab("Users", buildUsersTab(allUsers, allStamps));
        tabs.addTab("Stamp Catalogue", buildStampsTab(allStamps));
        tabs.addTab("Marketplace", buildMarketTab());

        // Bottom
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bot.setBackground(new Color(240, 242, 248));
        bot.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        JButton back = makeBtn("Back to Main Menu", new Color(80, 90, 120));
        back.addActionListener(e -> { parent.setVisible(true); dispose(); });
        bot.add(back);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(new Color(245, 247, 252));
        center.add(statsRow, BorderLayout.NORTH);
        center.add(tabs, BorderLayout.CENTER);

        main.add(hdr, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);
        main.add(bot, BorderLayout.SOUTH);
        add(main);
    }

    private JPanel buildUsersTab(List<User> allUsers, List<Stamp> allStamps) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Username", "Role", "Stamps", "Est. Value", "Balance", "Wishlist"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (User u : allUsers) {
            List<OwnedStamp> owned = stampManager.getOwnedStampsByUser(u.getId());
            double val = owned.stream().mapToDouble(o ->
                allStamps.stream().filter(st -> st.getName().equals(o.getStampName()))
                    .mapToDouble(Stamp::calculateEstimatedValue).findFirst().orElse(0)).sum();
            model.addRow(new Object[]{
                u.getId(), u.getUsername(), u.isAdmin() ? "Admin" : "Member",
                owned.size(), String.format("£%.0f", val),
                String.format("£%.2f", u.getBalance()),
                stampManager.getWishlistByUser(u.getId()).size()
            });
        }
        JTable table = niceTable(model, new Color(140, 70, 10));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(Color.WHITE);
        btnRow.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        JButton addUser = makeBtn("+ Add User", new Color(25, 90, 175));
        JButton viewUser = makeBtn("View Collection", new Color(20, 120, 70));
        btnRow.add(addUser);
        btnRow.add(viewUser);

        addUser.addActionListener(e -> showAddUserDialog());
        viewUser.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user first.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
            User u = userManager.findUser((String) model.getValueAt(row, 1));
            if (u != null) showUserDetail(u);
        });

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(btnRow, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildStampsTab(List<Stamp> allStamps) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Name", "Country", "Year", "Category", "Face Value", "Est. Value"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Stamp s : allStamps) {
            model.addRow(new Object[]{
                s.getId(), s.getName(), s.getCountry(), s.getYear(), s.getCategoryName(),
                String.format("£%.2f", s.getValue()), String.format("£%.2f", s.calculateEstimatedValue())
            });
        }
        JTable table = niceTable(model, new Color(25, 55, 110));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(Color.WHITE);
        btnRow.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        JButton addStamp = makeBtn("+ Add Stamp to Catalogue", new Color(25, 90, 175));
        btnRow.add(addStamp);
        addStamp.addActionListener(e -> showAddStampDialog(model));

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(btnRow, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildMarketTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Stamp", "Category", "Seller", "Type", "Price", "Top Bid"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (MarketListing m : CSVHandler.getInstance().loadMarket()) {
            model.addRow(new Object[]{
                m.getId(), m.getStampName(), m.getCategory(), m.getSellerName(),
                m.isAuction() ? "Auction" : "Buy Now",
                String.format("£%.2f", m.getAskPrice()),
                m.isAuction() && m.getCurrentBid() > 0 ? String.format("£%.2f", m.getCurrentBid()) : "—"
            });
        }
        JTable table = niceTable(model, new Color(100, 40, 130));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(Color.WHITE);
        btnRow.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        JButton rm = makeBtn("Remove Listing", new Color(160, 40, 40));
        btnRow.add(rm);
        rm.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a listing first.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
            int id = (int) model.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "Remove this listing?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                CSVHandler.getInstance().removeListing(id);
                model.removeRow(row);
            }
        });

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(btnRow, BorderLayout.SOUTH);
        return p;
    }

    private void showAddUserDialog() {
        JTextField nf = new JTextField();
        JPasswordField pf = new JPasswordField();
        JCheckBox ab = new JCheckBox("Make admin");
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; panel.add(new JLabel("Username:"), g);
        g.gridx = 1; nf.setPreferredSize(new Dimension(180, 28)); panel.add(nf, g);
        g.gridx = 0; g.gridy = 1; panel.add(new JLabel("Password:"), g);
        g.gridx = 1; pf.setPreferredSize(new Dimension(180, 28)); panel.add(pf, g);
        g.gridx = 1; g.gridy = 2; panel.add(ab, g);

        if (JOptionPane.showConfirmDialog(this, panel, "Add new user", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String uname = nf.getText().trim();
            String pass = new String(pf.getPassword());
            if (uname.isEmpty() || pass.length() < 4) {
                JOptionPane.showMessageDialog(this, "Invalid username or password (min 4 chars).", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (userManager.register(uname, pass, ab.isSelected())) {
                JOptionPane.showMessageDialog(this, "User '" + uname + "' created.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Username already exists.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showAddStampDialog(DefaultTableModel model) {
        JTextField nf = new JTextField(), cf = new JTextField("UK");
        JTextField yf = new JTextField("1970"), vf = new JTextField("5.00"), df = new JTextField();
        JComboBox<String> catBox = new JComboBox<>(new String[]{"Definitive", "Commemorative", "Used", "Mint"});

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        String[] labels = {"Name:", "Country:", "Year:", "Face value (£):", "Category:", "Description:"};
        JComponent[] fields = {nf, cf, yf, vf, catBox, df};
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; panel.add(new JLabel(labels[i]), g);
            g.gridx = 1; fields[i].setPreferredSize(new Dimension(180, 28)); panel.add(fields[i], g);
        }

        if (JOptionPane.showConfirmDialog(this, panel, "Add stamp to catalogue", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                String name = nf.getText().trim();
                if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Name required.", "Error", JOptionPane.ERROR_MESSAGE); return; }
                String country = cf.getText().trim();
                int year = Integer.parseInt(yf.getText().trim());
                double val = Double.parseDouble(vf.getText().trim());
                String cat = (String) catBox.getSelectedItem();
                String desc = df.getText().trim();
                List<Stamp> stamps = stampManager.getAllStamps();
                int newId = stamps.isEmpty() ? 1 : stamps.stream().mapToInt(Stamp::getId).max().orElse(0) + 1;
                Stamp ns;
                switch (cat) {
                    case "Commemorative": ns = new CommemorativeStamp(newId, name, country, year, val, desc); break;
                    case "Used":          ns = new UsedStamp(newId, name, country, year, val, desc); break;
                    case "Mint":          ns = new MintStamp(newId, name, country, year, val, desc); break;
                    default:              ns = new DefinitiveStamp(newId, name, country, year, val, desc);
                }
                stamps.add(ns);
                CSVHandler.getInstance().saveStamps(stamps);
                model.addRow(new Object[]{newId, name, country, year, cat, String.format("£%.2f", val), String.format("£%.2f", ns.calculateEstimatedValue())});
                JOptionPane.showMessageDialog(this, "Stamp '" + name + "' added.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Check year and value fields.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showUserDetail(User u) {
        List<OwnedStamp> owned = stampManager.getOwnedStampsByUser(u.getId());
        StringBuilder sb = new StringBuilder();
        sb.append("User: ").append(u.getUsername()).append("\n");
        sb.append("Role: ").append(u.isAdmin() ? "Admin" : "Member").append("\n");
        sb.append("Balance: £").append(String.format("%.2f", u.getBalance())).append("\n\n");
        sb.append("Collection (").append(owned.size()).append(" stamps):\n");
        for (OwnedStamp o : owned) sb.append("  - ").append(o.getStampName()).append(" [").append(o.getCategory()).append("] ").append(o.getCondition()).append("\n");
        if (owned.isEmpty()) sb.append("  (empty)\n");
        sb.append("\nWishlist: ").append(stampManager.getWishlistByUser(u.getId()).size()).append(" items");
        JOptionPane.showMessageDialog(this, sb.toString(), "User: " + u.getUsername(), JOptionPane.INFORMATION_MESSAGE);
    }

    // ===== HELPERS =====

    private JTable niceTable(DefaultTableModel m, Color hdrColor) {
        JTable t = new JTable(m) {
            public boolean isCellEditable(int r, int c) { return false; }
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
                else {
                    c.setBackground(getSelectionBackground());
                    c.setForeground(Color.WHITE);
                }
                return c;
            }
        };
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(28);
        t.setGridColor(new Color(210, 215, 230));
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setSelectionBackground(hdrColor);
        t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(hdrColor);
        t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setPreferredSize(new Dimension(0, 30));
        t.setBackground(Color.WHITE);
        t.setForeground(Color.BLACK);
        t.setIntercellSpacing(new Dimension(8, 0));
        return t;
    }

    private JPanel statCard(String label, String value, String sub) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(255, 245, 230));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 190, 140)),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        JLabel lbl = new JLabel(label); lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11)); lbl.setForeground(new Color(100, 70, 20));
        JLabel val = new JLabel(value); val.setFont(new Font("Segoe UI", Font.BOLD, 20)); val.setForeground(new Color(140, 70, 10));
        JLabel s = new JLabel(sub); s.setFont(new Font("Segoe UI", Font.PLAIN, 10)); s.setForeground(new Color(150, 110, 50));
        card.add(lbl); card.add(val); card.add(s);
        return card;
    }

    private JButton makeBtn(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false); b.setBorderPainted(false); b.setOpaque(true);
        b.setPreferredSize(new Dimension(190, 32));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
