package ui;
import model.*;
import service.StampManager;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
public class OwnershipFrame extends JFrame {
    private final User currentUser;private final StampManager stampManager;private final JFrame parent;
    private JTable table;private DefaultTableModel tableModel;
    private static final String[] CATS={"Definitive","Commemorative","Used","Mint"};
    private static final String[] CONDS={"Mint","Near Mint","Fine","Very Good","Good","Fair","Poor"};
    public OwnershipFrame(User user,StampManager sm,JFrame parent){
        this.currentUser=user;this.stampManager=sm;this.parent=parent;
        setTitle("NPC - My Collection ("+user.getUsername()+")");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(820,560);setMinimumSize(new Dimension(620,420));setLocationRelativeTo(null);setResizable(true);
        initComponents();
    }
    private void initComponents(){
        JPanel main=new JPanel(new BorderLayout());main.setBackground(new Color(245,247,252));
        JPanel hdr=new JPanel();hdr.setLayout(new BoxLayout(hdr,BoxLayout.Y_AXIS));
        hdr.setBackground(new Color(20,110,60));hdr.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        JLabel t=new JLabel("My Stamp Collection");t.setFont(new Font("Segoe UI",Font.BOLD,17));t.setForeground(Color.WHITE);
        JLabel s=new JLabel("Your personal collection — add, edit, or remove stamps");s.setFont(new Font("Segoe UI",Font.PLAIN,12));s.setForeground(new Color(180,240,210));
        hdr.add(t);hdr.add(s);
        String[] cols={"ID","Stamp Name","Category","Condition","Notes"};
        tableModel=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        table=niceTable(tableModel,new Color(20,110,60));
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        JPanel bot=new JPanel(new BorderLayout());bot.setBackground(new Color(240,242,248));bot.setBorder(BorderFactory.createEmptyBorder(8,10,8,10));
        JButton back=btn("Back",new Color(80,90,120));JButton add=btn("+ Add Stamp",new Color(20,120,70));
        JButton edit=btn("Edit",new Color(25,90,175));JButton del=btn("Delete",new Color(160,40,40));
        JPanel l=row(back);JPanel r=row(add,edit,del);
        bot.add(l,BorderLayout.WEST);bot.add(r,BorderLayout.EAST);
        main.add(hdr,BorderLayout.NORTH);main.add(new JScrollPane(table),BorderLayout.CENTER);main.add(bot,BorderLayout.SOUTH);
        add(main);refreshTable();
        back.addActionListener(e->{parent.setVisible(true);dispose();});
        add.addActionListener(e->showAddDialog());edit.addActionListener(e->showEditDialog());del.addActionListener(e->deleteSelected());
    }
    private void refreshTable(){tableModel.setRowCount(0);for(OwnedStamp o:stampManager.getOwnedStampsByUser(currentUser.getId()))tableModel.addRow(new Object[]{o.getId(),o.getStampName(),o.getCategory(),o.getCondition(),o.getNotes()});}
    private void showAddDialog(){
        JTextField nf=new JTextField();JComboBox<String> cb=new JComboBox<>(CATS);JComboBox<String> cob=new JComboBox<>(CONDS);JTextField no=new JTextField();
        JPanel p=form(new String[]{"Stamp Name:","Category:","Condition:","Notes:"},new JComponent[]{nf,cb,cob,no});
        if(JOptionPane.showConfirmDialog(this,p,"Add Stamp",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){
            String n=nf.getText().trim();if(n.isEmpty()){JOptionPane.showMessageDialog(this,"Name required.","Error",JOptionPane.ERROR_MESSAGE);return;}
            stampManager.addOwnedStamp(new OwnedStamp(0,currentUser.getId(),n,(String)cb.getSelectedItem(),(String)cob.getSelectedItem(),no.getText().trim()));refreshTable();
        }
    }
    private void showEditDialog(){
        int row=table.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Select a stamp to edit.","No Selection",JOptionPane.WARNING_MESSAGE);return;}
        int id=(int)tableModel.getValueAt(row,0);
        OwnedStamp stamp=stampManager.getOwnedStampsByUser(currentUser.getId()).stream().filter(o->o.getId()==id).findFirst().orElse(null);if(stamp==null)return;
        JTextField nf=new JTextField(stamp.getStampName());JComboBox<String> cb=new JComboBox<>(CATS);cb.setSelectedItem(stamp.getCategory());
        JComboBox<String> cob=new JComboBox<>(CONDS);cob.setSelectedItem(stamp.getCondition());JTextField no=new JTextField(stamp.getNotes());
        JPanel p=form(new String[]{"Stamp Name:","Category:","Condition:","Notes:"},new JComponent[]{nf,cb,cob,no});
        if(JOptionPane.showConfirmDialog(this,p,"Edit Stamp",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION){
            String n=nf.getText().trim();if(n.isEmpty()){JOptionPane.showMessageDialog(this,"Name required.","Error",JOptionPane.ERROR_MESSAGE);return;}
            stamp.setStampName(n);stamp.setCategory((String)cb.getSelectedItem());stamp.setCondition((String)cob.getSelectedItem());stamp.setNotes(no.getText().trim());
            stampManager.updateOwnedStamp(stamp);refreshTable();
        }
    }
    private void deleteSelected(){
        int row=table.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Select a stamp to delete.","No Selection",JOptionPane.WARNING_MESSAGE);return;}
        if(JOptionPane.showConfirmDialog(this,"Delete this stamp?","Confirm",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION){stampManager.deleteOwnedStamp((int)tableModel.getValueAt(row,0));refreshTable();}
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
        t.setBackground(Color.WHITE);t.setForeground(Color.BLACK);
        t.setIntercellSpacing(new Dimension(8,0));
        return t;
    }
    private JButton btn(String text,Color color){JButton b=new JButton(text);b.setBackground(color);b.setForeground(Color.WHITE);b.setFont(new Font("Segoe UI",Font.BOLD,12));b.setFocusPainted(false);b.setBorderPainted(false);b.setOpaque(true);b.setPreferredSize(new Dimension(120,32));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}
    private JPanel row(JButton... btns){JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));p.setBackground(new Color(240,242,248));for(JButton b:btns)p.add(b);return p;}
}
