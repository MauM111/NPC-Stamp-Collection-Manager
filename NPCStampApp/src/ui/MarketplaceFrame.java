package ui;
import data.CSVHandler;
import model.*;
import service.StampManager;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class MarketplaceFrame extends JFrame {

    private final User currentUser;
    private final StampManager stampManager;
    private final JFrame parent;
    private DefaultTableModel buyNowModel, auctionModel;
    private JTable buyNowTable, auctionTable;

    public MarketplaceFrame(User user, StampManager sm, JFrame parent) {
        this.currentUser = user; this.stampManager = sm; this.parent = parent;
        setTitle("NPC - Marketplace");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(980, 640); setMinimumSize(new Dimension(750, 500));
        setLocationRelativeTo(null); setResizable(true);
        initComponents();
    }

    private void initComponents() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Color.WHITE);

        // Header
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(new Color(70, 25, 110));
        hdr.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JPanel hl = new JPanel(); hl.setLayout(new BoxLayout(hl, BoxLayout.Y_AXIS)); hl.setOpaque(false);
        JLabel t = new JLabel("Marketplace"); t.setFont(new Font("Segoe UI", Font.BOLD, 18)); t.setForeground(Color.WHITE);
        JLabel s = new JLabel("Buy Now  |  Auctions  |  List your own stamps"); s.setFont(new Font("Segoe UI", Font.PLAIN, 12)); s.setForeground(new Color(210, 180, 255));
        hl.add(t); hl.add(s);
        JLabel bal = new JLabel("Balance: £" + String.format("%.2f", currentUser.getBalance()));
        bal.setFont(new Font("Segoe UI", Font.BOLD, 14)); bal.setForeground(new Color(120, 255, 160));
        hdr.add(hl, BorderLayout.WEST); hdr.add(bal, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("  Buy Now  ", buildBuyNowTab());
        tabs.addTab("  Auctions  ", buildAuctionTab());
        tabs.addTab("  My Listings  ", buildMyListingsTab());

        JPanel bot = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 7));
        bot.setBackground(new Color(240, 242, 248));
        JButton back = btn("Back to Main Menu", new Color(80, 90, 120));
        back.addActionListener(e -> { parent.setVisible(true); dispose(); });
        bot.add(back);

        main.add(hdr, BorderLayout.NORTH);
        main.add(tabs, BorderLayout.CENTER);
        main.add(bot, BorderLayout.SOUTH);
        add(main);
        refreshAll();
    }

    // ===== BUY NOW TAB =====
    private JPanel buildBuyNowTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        String[] cols = {"ID", "Stamp Name", "Category", "Condition", "Seller", "Price", "Notes"};
        buyNowModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        buyNowTable = niceTable(buyNowModel, new Color(25, 90, 175));
        int[] bw = {35, 190, 110, 90, 80, 75, 150};
        for (int i = 0; i < bw.length; i++) buyNowTable.getColumnModel().getColumn(i).setPreferredWidth(bw[i]);

        JPanel info = infoPanel("Fixed price listings. Select a row and click BUY NOW to purchase instantly.");

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnRow.setBackground(new Color(245, 247, 252));
        JButton buyBtn = btn("BUY NOW", new Color(25, 90, 175));
        btnRow.add(buyBtn);
        buyBtn.addActionListener(e -> {
            int row = buyNowTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a listing first.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
            buyNow((int) buyNowModel.getValueAt(row, 0));
        });

        p.add(info, BorderLayout.NORTH);
        p.add(new JScrollPane(buyNowTable), BorderLayout.CENTER);
        p.add(btnRow, BorderLayout.SOUTH);
        return p;
    }

    // ===== AUCTIONS TAB =====
    private JPanel buildAuctionTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        String[] cols = {"ID", "Stamp Name", "Category", "Cond.", "Seller", "Start", "Top Bid", "Bidder", "Ends"};
        auctionModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        auctionTable = niceTable(auctionModel, new Color(100, 40, 130));
        int[] aw = {30, 175, 105, 75, 75, 70, 80, 80, 110};
        for (int i = 0; i < aw.length; i++) auctionTable.getColumnModel().getColumn(i).setPreferredWidth(aw[i]);

        JPanel info = infoPanel("Live auctions. Select a row and click PLACE BID to bid. Highest bid wins!");

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnRow.setBackground(new Color(245, 247, 252));
        JButton bidBtn = btn("PLACE BID", new Color(100, 40, 130));
        btnRow.add(bidBtn);
        bidBtn.addActionListener(e -> {
            int row = auctionTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select an auction first.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
            placeBid((int) auctionModel.getValueAt(row, 0));
        });

        p.add(info, BorderLayout.NORTH);
        p.add(new JScrollPane(auctionTable), BorderLayout.CENTER);
        p.add(btnRow, BorderLayout.SOUTH);
        return p;
    }

    // ===== MY LISTINGS TAB =====
    private JPanel buildMyListingsTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        String[] cols = {"ID", "Stamp Name", "Type", "Price / Start", "Top Bid", "Ends"};
        DefaultTableModel myModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable myTable = niceTable(myModel, new Color(140, 60, 10));
        int[] mw = {40, 230, 90, 110, 140, 130};
        for (int i = 0; i < mw.length; i++) myTable.getColumnModel().getColumn(i).setPreferredWidth(mw[i]);

        // Load my listings
        for (MarketListing m : CSVHandler.getInstance().loadMarket()) {
            if (m.getSellerId() == currentUser.getId()) {
                String tb = m.isAuction() && m.getCurrentBid() > 0 ? String.format("£%.2f (%s)", m.getCurrentBid(), m.getHighBidderName()) : "—";
                myModel.addRow(new Object[]{m.getId(), m.getStampName(), m.isAuction() ? "Auction" : "Buy Now", String.format("£%.2f", m.getAskPrice()), tb, m.isAuction() ? m.getEndTime() : "—"});
            }
        }

        JPanel info = infoPanel("Your active listings. Select a row to remove it.");

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnRow.setBackground(new Color(245, 247, 252));
        JButton listBtn = btn("+ List for Sale (Buy Now)", new Color(25, 90, 175));
        JButton auctBtn = btn("+ Start Auction", new Color(100, 40, 130));
        JButton removeBtn = btn("Remove Selected", new Color(160, 40, 40));
        btnRow.add(listBtn); btnRow.add(auctBtn); btnRow.add(removeBtn);

        listBtn.addActionListener(e -> { showListDialog(false, myModel); });
        auctBtn.addActionListener(e -> { showListDialog(true, myModel); });
        removeBtn.addActionListener(e -> {
            int row = myTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a listing to remove.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
            int id = (int) myModel.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "Remove this listing?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                CSVHandler.getInstance().removeListing(id);
                myModel.removeRow(row);
                refreshAll();
            }
        });

        p.add(info, BorderLayout.NORTH);
        p.add(new JScrollPane(myTable), BorderLayout.CENTER);
        p.add(btnRow, BorderLayout.SOUTH);
        return p;
    }

    // ===== ACTIONS =====
    private void buyNow(int id) {
        MarketListing m = CSVHandler.getInstance().loadMarket().stream().filter(x -> x.getId() == id).findFirst().orElse(null);
        if (m == null) return;
        if (m.getSellerId() == currentUser.getId()) { JOptionPane.showMessageDialog(this, "You cannot buy your own listing.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        if (currentUser.getBalance() < m.getAskPrice()) { JOptionPane.showMessageDialog(this, String.format("Insufficient balance!\nYou have £%.2f but this costs £%.2f", currentUser.getBalance(), m.getAskPrice()), "Insufficient Balance", JOptionPane.WARNING_MESSAGE); return; }
        if (JOptionPane.showConfirmDialog(this, String.format("Buy '%s' from %s for £%.2f?\nBalance after: £%.2f", m.getStampName(), m.getSellerName(), m.getAskPrice(), currentUser.getBalance() - m.getAskPrice()), "Confirm Purchase", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            currentUser.deduct(m.getAskPrice());
            CSVHandler.getInstance().updateUserBalance(currentUser.getId(), currentUser.getBalance());
            List<User> users = CSVHandler.getInstance().loadUsers();
            for (User u : users) { if (u.getId() == m.getSellerId()) { u.addBalance(m.getAskPrice()); CSVHandler.getInstance().updateUserBalance(u.getId(), u.getBalance()); break; } }
            stampManager.addOwnedStamp(new OwnedStamp(0, currentUser.getId(), m.getStampName(), m.getCategory(), m.getCondition(), "Bought from " + m.getSellerName()));
            CSVHandler.getInstance().removeListing(id);
            JOptionPane.showMessageDialog(this, String.format("Purchased! New balance: £%.2f", currentUser.getBalance()), "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshAll();
        }
    }

    private void placeBid(int id) {
        List<MarketListing> all = CSVHandler.getInstance().loadMarket();
        MarketListing m = all.stream().filter(x -> x.getId() == id).findFirst().orElse(null);
        if (m == null) return;
        if (m.getSellerId() == currentUser.getId()) { JOptionPane.showMessageDialog(this, "You cannot bid on your own auction.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        if (m.getHighBidderId() == currentUser.getId()) { JOptionPane.showMessageDialog(this, "You are already the highest bidder!", "Info", JOptionPane.INFORMATION_MESSAGE); return; }
        double minBid = m.getCurrentBid() > 0 ? m.getCurrentBid() + 0.50 : m.getAskPrice();
        String input = JOptionPane.showInputDialog(this, String.format("Auction: %s\nSeller: %s\nCurrent top bid: %s\nMinimum bid: £%.2f\nYour balance: £%.2f\n\nEnter your bid (£):", m.getStampName(), m.getSellerName(), m.getCurrentBid() > 0 ? String.format("£%.2f by %s", m.getCurrentBid(), m.getHighBidderName()) : "none", minBid, currentUser.getBalance()), "Place Bid", JOptionPane.PLAIN_MESSAGE);
        if (input == null) return;
        try {
            double bid = Double.parseDouble(input.replace("£", "").trim());
            if (bid < minBid) { JOptionPane.showMessageDialog(this, "Bid must be at least £" + String.format("%.2f", minBid), "Too Low", JOptionPane.WARNING_MESSAGE); return; }
            if (bid > currentUser.getBalance()) { JOptionPane.showMessageDialog(this, String.format("Insufficient balance! You have £%.2f", currentUser.getBalance()), "Error", JOptionPane.WARNING_MESSAGE); return; }
            m.setCurrentBid(bid); m.setHighBidderId(currentUser.getId()); m.setHighBidderName(currentUser.getUsername());
            CSVHandler.getInstance().updateListing(m);
            JOptionPane.showMessageDialog(this, String.format("Bid of £%.2f placed!\nYou are now the highest bidder on %s.", bid, m.getStampName()), "Bid Placed!", JOptionPane.INFORMATION_MESSAGE);
            refreshAll();
        } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Please enter a valid amount.", "Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void showListDialog(boolean isAuction, DefaultTableModel myModel) {
        List<OwnedStamp> myStamps = stampManager.getOwnedStampsByUser(currentUser.getId());
        if (myStamps.isEmpty()) { JOptionPane.showMessageDialog(this, "You have no stamps in your collection to list.\nFirst buy stamps from the Stamp Catalogue.", "No Stamps", JOptionPane.INFORMATION_MESSAGE); return; }
        JComboBox<String> sb = new JComboBox<>();
        for (OwnedStamp o : myStamps) sb.addItem(o.getStampName() + " [" + o.getCategory() + "] - " + o.getCondition());
        JTextField pf = new JTextField(isAuction ? "5.00" : ""); JTextField nf = new JTextField();
        JComboBox<String> db = new JComboBox<>(new String[]{"1 hour", "6 hours", "24 hours", "3 days", "7 days"});
        JPanel panel = new JPanel(new GridBagLayout()); GridBagConstraints g = new GridBagConstraints(); g.insets = new Insets(6, 8, 6, 8); g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx=0; g.gridy=0; panel.add(new JLabel("Stamp:"), g); g.gridx=1; sb.setPreferredSize(new Dimension(250, 28)); panel.add(sb, g);
        g.gridx=0; g.gridy=1; panel.add(new JLabel(isAuction ? "Starting bid (£):" : "Selling price (£):"), g); g.gridx=1; pf.setPreferredSize(new Dimension(250, 28)); panel.add(pf, g);
        if (isAuction) { g.gridx=0; g.gridy=2; panel.add(new JLabel("Duration:"), g); g.gridx=1; db.setPreferredSize(new Dimension(250, 28)); panel.add(db, g); g.gridx=0; g.gridy=3; panel.add(new JLabel("Notes:"), g); g.gridx=1; nf.setPreferredSize(new Dimension(250, 28)); panel.add(nf, g); }
        else { g.gridx=0; g.gridy=2; panel.add(new JLabel("Notes:"), g); g.gridx=1; nf.setPreferredSize(new Dimension(250, 28)); panel.add(nf, g); }
        if (JOptionPane.showConfirmDialog(this, panel, isAuction ? "Start Auction" : "List for Sale (Buy Now)", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                double price = Double.parseDouble(pf.getText().replace("£", "").trim());
                if (price <= 0) { JOptionPane.showMessageDialog(this, "Price must be > 0", "Error", JOptionPane.ERROR_MESSAGE); return; }
                OwnedStamp chosen = myStamps.get(sb.getSelectedIndex());
                String endTime = "";
                if (isAuction) { Calendar cal = Calendar.getInstance(); String dur = (String) db.getSelectedItem(); if (dur.contains("hour")) cal.add(Calendar.HOUR, Integer.parseInt(dur.split(" ")[0])); else cal.add(Calendar.DAY_OF_MONTH, Integer.parseInt(dur.split(" ")[0])); endTime = new SimpleDateFormat("HH:mm dd/MM/yyyy").format(cal.getTime()); }
                MarketListing listing = new MarketListing(0, currentUser.getId(), currentUser.getUsername(), chosen.getStampName(), chosen.getCategory(), chosen.getCondition(), price, nf.getText().trim(), isAuction, 0, 0, "", endTime);
                CSVHandler.getInstance().addListing(listing);
                JOptionPane.showMessageDialog(this, chosen.getStampName() + (isAuction ? " auction started!" : " listed for £" + String.format("%.2f", price) + "!"), "Listed!", JOptionPane.INFORMATION_MESSAGE);
                // refresh my listings table
                myModel.setRowCount(0);
                for (MarketListing ml : CSVHandler.getInstance().loadMarket()) { if (ml.getSellerId() == currentUser.getId()) { String tb = ml.isAuction() && ml.getCurrentBid() > 0 ? String.format("£%.2f (%s)", ml.getCurrentBid(), ml.getHighBidderName()) : "—"; myModel.addRow(new Object[]{ml.getId(), ml.getStampName(), ml.isAuction() ? "Auction" : "Buy Now", String.format("£%.2f", ml.getAskPrice()), tb, ml.isAuction() ? ml.getEndTime() : "—"}); } }
                refreshAll();
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Please enter a valid price.", "Error", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private void refreshAll() {
        buyNowModel.setRowCount(0); auctionModel.setRowCount(0);
        for (MarketListing m : CSVHandler.getInstance().loadMarket()) {
            if (m.isAuction()) { String tb = m.getCurrentBid() > 0 ? String.format("£%.2f", m.getCurrentBid()) : "No bids"; String bd = m.getCurrentBid() > 0 ? m.getHighBidderName() : "—"; auctionModel.addRow(new Object[]{m.getId(), m.getStampName(), m.getCategory(), m.getCondition(), m.getSellerName(), String.format("£%.2f", m.getAskPrice()), tb, bd, m.getEndTime()}); }
            else { buyNowModel.addRow(new Object[]{m.getId(), m.getStampName(), m.getCategory(), m.getCondition(), m.getSellerName(), String.format("£%.2f", m.getAskPrice()), m.getNotes()}); }
        }
    }

    // ===== HELPERS =====
    private JTable niceTable(DefaultTableModel m, Color hdr) {
        JTable t = new JTable(m) {
            public boolean isCellEditable(int r, int c) { return false; }
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) { c.setBackground(Color.WHITE); c.setForeground(Color.BLACK); }
                else { c.setBackground(getSelectionBackground()); c.setForeground(Color.WHITE); }
                return c;
            }
        };
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13)); t.setRowHeight(28);
        t.setGridColor(new Color(210, 215, 230)); t.setShowHorizontalLines(true); t.setShowVerticalLines(false);
        t.setSelectionBackground(hdr); t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(hdr); t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13)); t.getTableHeader().setPreferredSize(new Dimension(0, 30));
        t.setBackground(Color.WHITE); t.setForeground(Color.BLACK); t.setIntercellSpacing(new Dimension(8, 0));
        return t;
    }

    private JPanel infoPanel(String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 7));
        p.setBackground(new Color(240, 242, 250));
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 210, 235)));
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI", Font.PLAIN, 12)); l.setForeground(new Color(40, 50, 100));
        p.add(l); return p;
    }

    private JButton btn(String text, Color color) {
        JButton b = new JButton(text); b.setBackground(color); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12)); b.setFocusPainted(false); b.setBorderPainted(false); b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.setPreferredSize(new Dimension(195, 32));
        return b;
    }
}
