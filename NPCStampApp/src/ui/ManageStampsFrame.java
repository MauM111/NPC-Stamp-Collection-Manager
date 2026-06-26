package ui;

import data.CSVHandler;
import model.*;
import service.StampManager;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class ManageStampsFrame extends JFrame {

    private final User currentUser;
    private final StampManager stampManager;
    private final JFrame parent;
    private static final String[] CATS = {"Definitive", "Commemorative", "Used", "Mint"};

    public ManageStampsFrame(User user, StampManager stampManager, JFrame parent) {
        this.currentUser = user;
        this.stampManager = stampManager;
        this.parent = parent;
        setTitle("NPC - Stamp Catalogue");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(940, 620);
        setMinimumSize(new Dimension(700, 460));
        setLocationRelativeTo(null);
        setResizable(true);
        initComponents();
    }

    private void initComponents() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Color.WHITE);

        // Header
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(new Color(25, 55, 110));
        hdr.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JPanel hl = new JPanel(); hl.setLayout(new BoxLayout(hl, BoxLayout.Y_AXIS)); hl.setOpaque(false);
        JLabel t = new JLabel("Stamp Catalogue"); t.setFont(new Font("Segoe UI", Font.BOLD, 18)); t.setForeground(Color.WHITE);
        JLabel s = new JLabel(currentUser.isAdmin() ? "Admin view — only admins can add stamps" : "Browse and buy stamps — select a row and click BUY to purchase");
        s.setFont(new Font("Segoe UI", Font.PLAIN, 12)); s.setForeground(new Color(160, 200, 255));
        hl.add(t); hl.add(s);
        hdr.add(hl, BorderLayout.WEST);
        if (!currentUser.isAdmin()) {
            JLabel bal = new JLabel("Balance: £" + String.format("%.2f", currentUser.getBalance()));
            bal.setFont(new Font("Segoe UI", Font.BOLD, 14)); bal.setForeground(new Color(120, 255, 160));
            hdr.add(bal, BorderLayout.EAST);
        }

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setForeground(new Color(25, 30, 50));

        List<Stamp> all = stampManager.getAllStamps();
        List<OwnedStamp> myOwned = stampManager.getOwnedStampsByUser(currentUser.getId());

        for (String cat : CATS) {
            tabs.addTab("  " + cat + "  ", buildTab(all, myOwned, cat));
        }

        // Bottom
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 7));
        bot.setBackground(new Color(240, 242, 248));
        JButton back = makeBtn("Back to Main Menu", new Color(80, 90, 120));
        back.addActionListener(e -> { parent.setVisible(true); dispose(); });
        bot.add(back);

        main.add(hdr, BorderLayout.NORTH);
        main.add(tabs, BorderLayout.CENTER);
        main.add(bot, BorderLayout.SOUTH);
        add(main);
    }

    private JPanel buildTab(List<Stamp> all, List<OwnedStamp> myOwned, String category) {
        String[] cols = {"Name", "Country", "Year", "Face Value", "Est. Value", "Description", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        List<Stamp> filtered = new java.util.ArrayList<>();
        for (Stamp stamp : all) {
            if (!stamp.getCategoryName().equals(category)) continue;
            filtered.add(stamp);
            boolean owned = myOwned.stream().anyMatch(o -> o.getStampName().equals(stamp.getName()));
            String status = owned ? "Owned" : currentUser.isAdmin() ? "In catalogue" : String.format("Buy - £%.2f", stamp.getValue());
            model.addRow(new Object[]{
                stamp.getName(), stamp.getCountry(), stamp.getYear(),
                String.format("£%.2f", stamp.getValue()),
                String.format("£%.2f", stamp.calculateEstimatedValue()),
                stamp.getDescription(), status
            });
        }

        JTable table = niceTable(model, new Color(25, 55, 110));
        table.getColumnModel().getColumn(0).setPreferredWidth(175);
        table.getColumnModel().getColumn(1).setPreferredWidth(85);
        table.getColumnModel().getColumn(2).setPreferredWidth(45);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
        table.getColumnModel().getColumn(5).setPreferredWidth(210);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);

        // Info bar
        long ownedCount = myOwned.stream().filter(o -> filtered.stream().anyMatch(st -> st.getName().equals(o.getStampName()))).count();
        JPanel infoBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 7));
        infoBar.setBackground(new Color(235, 242, 255));
        infoBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(190, 210, 240)));
        JLabel info = new JLabel(filtered.size() + " stamps  |  You own: " + ownedCount + (currentUser.isAdmin() ? "" : "  |  Select a row and click BUY to purchase"));
        info.setFont(new Font("Segoe UI", Font.BOLD, 12)); info.setForeground(new Color(30, 60, 130));
        infoBar.add(info);

        // Buy button (non-admin only)
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnRow.setBackground(new Color(245, 247, 252));

        if (!currentUser.isAdmin()) {
            JButton buyBtn = makeBtn("BUY Selected Stamp", new Color(20, 130, 70));
            buyBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row < 0) { JOptionPane.showMessageDialog(this, "Select a stamp first.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
                String status = (String) model.getValueAt(row, 6);
                if ("Owned".equals(status)) { JOptionPane.showMessageDialog(this, "You already own this stamp.", "Already Owned", JOptionPane.INFORMATION_MESSAGE); return; }
                buyStamp(filtered.get(row), model, row);
            });
            btnRow.add(buyBtn);
        }

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.add(infoBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnRow, BorderLayout.SOUTH);
        return panel;
    }

    private void buyStamp(Stamp s, DefaultTableModel model, int row) {
        double price = s.getValue();
        if (currentUser.getBalance() < price) {
            JOptionPane.showMessageDialog(this, String.format("Insufficient balance!\nYou have £%.2f but this costs £%.2f\n\nUse Main Menu → Top Up Balance.", currentUser.getBalance(), price), "Insufficient Balance", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String[] conds = {"Mint", "Near Mint", "Fine", "Very Good", "Good", "Fair", "Poor"};
        JComboBox<String> condBox = new JComboBox<>(conds); condBox.setSelectedItem("Fine");
        JPanel panel = new JPanel(new GridBagLayout()); GridBagConstraints g = new GridBagConstraints(); g.insets = new Insets(6, 8, 6, 8); g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx=0; g.gridy=0; panel.add(new JLabel("Stamp:"), g); g.gridx=1; JLabel nl=new JLabel(s.getName()+" ("+s.getCountry()+", "+s.getYear()+")"); nl.setFont(nl.getFont().deriveFont(Font.BOLD)); panel.add(nl, g);
        g.gridx=0; g.gridy=1; panel.add(new JLabel("Price:"), g); g.gridx=1; JLabel pl=new JLabel(String.format("£%.2f", price)); pl.setForeground(new Color(25,90,175)); pl.setFont(pl.getFont().deriveFont(Font.BOLD)); panel.add(pl, g);
        g.gridx=0; g.gridy=2; panel.add(new JLabel("Balance after:"), g); g.gridx=1; panel.add(new JLabel(String.format("£%.2f → £%.2f", currentUser.getBalance(), currentUser.getBalance()-price)), g);
        g.gridx=0; g.gridy=3; panel.add(new JLabel("Condition:"), g); g.gridx=1; condBox.setPreferredSize(new Dimension(200,28)); panel.add(condBox, g);

        if (JOptionPane.showConfirmDialog(this, panel, "Purchase: " + s.getName(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            currentUser.deduct(price);
            CSVHandler.getInstance().updateUserBalance(currentUser.getId(), currentUser.getBalance());
            stampManager.addOwnedStamp(new OwnedStamp(0, currentUser.getId(), s.getName(), s.getCategoryName(), (String) condBox.getSelectedItem(), "Purchased from catalogue"));
            model.setValueAt("Owned", row, 6);
            JOptionPane.showMessageDialog(this, String.format("%s added to collection!\nNew balance: £%.2f", s.getName(), currentUser.getBalance()), "Purchased!", JOptionPane.INFORMATION_MESSAGE);
        }
    }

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
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13)); t.setRowHeight(28);
        t.setGridColor(new Color(210, 215, 230)); t.setShowHorizontalLines(true); t.setShowVerticalLines(false);
        t.setSelectionBackground(hdrColor); t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(hdrColor); t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13)); t.getTableHeader().setPreferredSize(new Dimension(0, 30));
        t.setBackground(Color.WHITE); t.setForeground(Color.BLACK); t.setIntercellSpacing(new Dimension(8, 0));
        return t;
    }

    private JButton makeBtn(String text, Color color) {
        JButton b = new JButton(text); b.setBackground(color); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12)); b.setFocusPainted(false); b.setBorderPainted(false); b.setOpaque(true);
        b.setPreferredSize(new Dimension(190, 32)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
