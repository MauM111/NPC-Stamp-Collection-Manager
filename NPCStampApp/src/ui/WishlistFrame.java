package ui;
import model.*;
import service.StampManager;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
public class WishlistFrame extends JFrame {
    private final User currentUser;private final StampManager stampManager;private final JFrame parent;
    private JTable table;private DefaultTableModel tableModel;
    private static final String[] CATS={"Definitive","Commemorative","Used","Mint"};
    private static final String[] PRIS={"High","Medium","Low"};
    public WishlistFrame(User user,StampManager sm,JFrame parent){
        this.currentUser=user;this.stampManager=sm;this.parent=parent;
        setTitle("NPC - My Wishlist ("+user.getUsername()+")");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(820,560);setMinimumSize(new Dimension(620,420));setLocationRelativeTo(null);setResizable(true);
        initComponents();
    }
    private void initComponents(){
        JPanel main=new JPanel(new BorderLayout());main.setBackground(new Color(245,247,252));
        JPanel hdr=new JPanel();hdr.setLayout(new BoxLayout(hdr,BoxLayout.Y_AXIS));
        hdr.setBackground(new Color(140,70,10));hdr.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        JLabel t=new JLabel("My Stamp Wishlist");t.setFont(new Font("Segoe UI",Font.BOLD,17));t.setForeground(Color.WHITE);
        JLabel s=new JLabel("Stamps you wish to own");s.setFont(new Font("Segoe UI",Font.PLAIN,12));s.setForeground(new Color(255,210,160));
        hdr.add(t);hdr.add(s);
        String[] cols={"ID","Stamp Name","Category","Priority","Notes"};
        tableModel=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        table=niceTable(tableModel,new Color(140,70,10));
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        // Priority color renderer
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object val,boolean sel,boolean foc,int row,int col){
                JLabel l=new JLabel(val!=null?val.toString():"");l.setOpaque(true);l.setFont(new Font("Segoe UI",Font.BOLD,13));l.setBorder(BorderFactory.createEmptyBorder(0,8,0,0));
                if(sel){l.setBackground(t.getSelectionBackground());l.setForeground(Color.WHITE);}
                else{l.setBackground(Color.WHITE);String v=val!=null?val.toString():"";
                    if("High".equals(v))l.setForeground(new Color(180,30,30));
                    else if("Medium".equals(v))l.setForeground(new Color(150,90,0));
                    else l.setForeground(new Color(20,120,60));}
                return l;
            }
        });
        JPanel bot=new JPanel(new BorderLayout());bot.setBackground(new Color(240,242,248));bot.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));
        JButton back=btn("Back",new Color(80,90,120));JButton add=btn("+ Add",new Color(140,70,10));
        JButton edit=btn("Edit",new Color(25,90,175));JButton del=btn("Remove",new Color(160,40,40));
        bot.add(row(back),BorderLayout.WEST);bot.add(row(add,edit,del),BorderLayout.EAST);
        main.add(hdr,BorderLayout.NORTH);main.add(new JScrollPane(table),BorderLayout.CENTER);main.add(bot,BorderLayout.SOUTH);
        add(main);refreshTable();
        back.addActionListener(e->{parent.setVisible(true);dispose();});
        add.addActionListener(e->showAddDialog());edit.addActionListener(e->showEditDialog());del.addActionListener(e->deleteSelected());
    }
    private void refreshTable(){tableModel.setRowCount(0);for(WishlistItem w:stampManager.getWishlistByUser(currentUser.getId()))tableModel.addRow(new Object[]{w.getId(),w.getStampName(),w.getCategory(),w.getPriority(),w.getNotes()});}
    private void showAddDialog(){
        JTextField nf=new JTextField();JComboBox<String> cb=new JComboBox<>(CATS);JComboBox<String> pb=new JComboBox<>(PRIS);JTextField no=new JTextField();
        JPanel p=form(new String[]{"Stamp Name:","Category:","Priority:","Notes:"},new JComponent[]{nf,cb,pb,no});
        if(JOptionPane.showConfirmDialog(this,p,"Add to Wishlist",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){
            String n=nf.getText().trim();if(n.isEmpty()){JOptionPane.showMessageDialog(this,"Name required.","Error",JOptionPane.ERROR_MESSAGE);return;}
            stampManager.addWishlistItem(new WishlistItem(0,currentUser.getId(),n,(String)cb.getSelectedItem(),(String)pb.getSelectedItem(),no.getText().trim()));refreshTable();
        }
    }
    private void showEditDialog(){
        int row=table.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Select an item.","No Selection",JOptionPane.WARNING_MESSAGE);return;}
        int id=(int)tableModel.getValueAt(row,0);
        WishlistItem item=stampManager.getWishlistByUser(currentUser.getId()).stream().filter(w->w.getId()==id).findFirst().orElse(null);if(item==null)return;
        JTextField nf=new JTextField(item.getStampName());JComboBox<String> cb=new JComboBox<>(CATS);cb.setSelectedItem(item.getCategory());JComboBox<String> pb=new JComboBox<>(PRIS);pb.setSelectedItem(item.getPriority());JTextField no=new JTextField(item.getNotes());
        JPanel p=form(new String[]{"Stamp Name:","Category:","Priority:","Notes:"},new JComponent[]{nf,cb,pb,no});
        if(JOptionPane.showConfirmDialog(this,p,"Edit Item",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){
            String n=nf.getText().trim();if(n.isEmpty()){JOptionPane.showMessageDialog(this,"Name required.","Error",JOptionPane.ERROR_MESSAGE);return;}
            item.setStampName(n);item.setCategory((String)cb.getSelectedItem());item.setPriority((String)pb.getSelectedItem());item.setNotes(no.getText().trim());
            stampManager.updateWishlistItem(item);refreshTable();
        }
    }
    private void deleteSelected(){
        int row=table.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Select an item.","No Selection",JOptionPane.WARNING_MESSAGE);return;}
        if(JOptionPane.showConfirmDialog(this,"Remove from wishlist?","Confirm",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION){stampManager.deleteWishlistItem((int)tableModel.getValueAt(row,0));refreshTable();}
    }
    private JPanel form(String[] labels,JComponent[] fields){
        JPanel p=new JPanel(new GridBagLayout());GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(6,6,6,6);g.fill=GridBagConstraints.HORIZONTAL;
        for(int i=0;i<labels.length;i++){g.gridx=0;g.gridy=i;p.add(new JLabel(labels[i]),g);g.gridx=1;fields[i].setPreferredSize(new Dimension(200,28));p.add(fields[i],g);}return p;
    }
    private JTable niceTable(DefaultTableModel m,Color hdr){
        JTable t=new JTable(m){
            public boolean isCellEditable(int r,int c){return false;}
            public Component prepareRenderer(TableCellRenderer r,int row,int col){
                Component c=super.prepareRenderer(r,row,col);
                if(!isRowSelected(row)){c.setBackground(Color.WHITE);c.setForeground(Color.BLACK);}
                else{c.setBackground(getSelectionBackground());c.setForeground(Color.WHITE);}
                return c;
            }
        };
        t.setFont(new Font("Segoe UI",Font.PLAIN,13));t.setRowHeight(28);
        t.setGridColor(new Color(210,215,230));t.setShowHorizontalLines(true);t.setShowVerticalLines(false);
        t.setSelectionBackground(hdr);t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(hdr);t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,13));t.getTableHeader().setPreferredSize(new Dimension(0,30));
        t.setBackground(Color.WHITE);t.setForeground(Color.BLACK);t.setIntercellSpacing(new Dimension(8,0));
        return t;
    }
    private JButton btn(String text,Color color){JButton b=new JButton(text);b.setBackground(color);b.setForeground(Color.WHITE);b.setFont(new Font("Segoe UI",Font.BOLD,12));b.setFocusPainted(false);b.setBorderPainted(false);b.setOpaque(true);b.setPreferredSize(new Dimension(120,32));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}
    private JPanel row(JButton... btns){JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));p.setBackground(new Color(240,242,248));for(JButton b:btns)p.add(b);return p;}
}
