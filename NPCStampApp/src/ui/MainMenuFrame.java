package ui;
import data.CSVHandler;
import model.*;
import service.StampManager;
import service.UserManager;
import javax.swing.*;
import java.awt.*;
import java.util.List;
public class MainMenuFrame extends JFrame {
    private final User currentUser;
    private final StampManager stampManager;
    public MainMenuFrame(User user,StampManager stampManager){
        this.currentUser=user;this.stampManager=stampManager;
        setTitle("NPC - Main Menu");setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720,540);setMinimumSize(new Dimension(560,440));setLocationRelativeTo(null);setResizable(true);
        initComponents();
    }
    private void initComponents(){
        JPanel main=new JPanel(new BorderLayout());main.setBackground(new Color(245,247,252));
        // Header
        JPanel header=new JPanel(new BorderLayout());header.setBackground(new Color(25,55,110));header.setBorder(BorderFactory.createEmptyBorder(14,20,14,20));
        JLabel title=new JLabel("Newcastle Philatelist Club");title.setFont(new Font("Segoe UI",Font.BOLD,21));title.setForeground(Color.WHITE);
        JPanel right=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));right.setOpaque(false);
        if(currentUser.isAdmin()){JLabel b=new JLabel("  ADMIN  ");b.setFont(new Font("Segoe UI",Font.BOLD,10));b.setForeground(new Color(100,60,0));b.setBackground(new Color(255,210,80));b.setOpaque(true);b.setBorder(BorderFactory.createEmptyBorder(3,6,3,6));right.add(b);}
        JLabel wl=new JLabel("Welcome, "+currentUser.getUsername());wl.setFont(new Font("Segoe UI",Font.PLAIN,13));wl.setForeground(new Color(180,210,255));right.add(wl);
        header.add(title,BorderLayout.WEST);header.add(right,BorderLayout.EAST);
        // Stats
        List<OwnedStamp> owned=stampManager.getOwnedStampsByUser(currentUser.getId());
        List<WishlistItem> wish=stampManager.getWishlistByUser(currentUser.getId());
        double tv=owned.stream().mapToDouble(o->stampManager.getAllStamps().stream().filter(s->s.getName().equals(o.getStampName())).mapToDouble(Stamp::calculateEstimatedValue).findFirst().orElse(0)).sum();
        JPanel stats=new JPanel(new GridLayout(1,currentUser.isAdmin()?3:4,10,0));
        stats.setBackground(new Color(245,247,252));stats.setBorder(BorderFactory.createEmptyBorder(16,24,10,24));
        stats.add(sc("Stamps owned",String.valueOf(owned.size()),"in your collection",new Color(25,55,110)));
        stats.add(sc("Est. value",String.format("£%.0f",tv),"of your collection",new Color(20,110,60)));
        stats.add(sc("Wishlist",String.valueOf(wish.size()),"stamps to acquire",new Color(130,65,10)));
        if(!currentUser.isAdmin())stats.add(sc("Balance",String.format("£%.2f",currentUser.getBalance()),"virtual funds",new Color(80,30,130)));
        // Nav
        JPanel nav=new JPanel(new GridLayout(2,3,12,12));nav.setBackground(new Color(245,247,252));nav.setBorder(BorderFactory.createEmptyBorder(4,24,16,24));
        nav.add(nb("Stamp Catalogue","Browse & buy stamps",new Color(25,90,175),"catalogue"));
        nav.add(nb("My Collection","View & manage owned stamps",new Color(20,120,70),"collection"));
        nav.add(nb("My Wishlist","Stamps you want to acquire",new Color(150,75,15),"wishlist"));
        nav.add(nb("Marketplace","Buy Now & Auctions",new Color(100,40,130),"market"));
        if(currentUser.isAdmin())nav.add(nb("Admin Panel","Manage users & catalogue",new Color(160,80,10),"admin"));
        else nav.add(nb("Top Up Balance",String.format("Balance: £%.2f",currentUser.getBalance()),new Color(60,120,60),"topup"));
        nav.add(nb("Logout","Return to login screen",new Color(140,40,40),"logout"));
        // Footer
        JPanel footer=new JPanel(new FlowLayout(FlowLayout.CENTER));footer.setBackground(new Color(220,225,235));footer.setBorder(BorderFactory.createEmptyBorder(4,0,4,0));
        JLabel fl=new JLabel("NPC Stamp Collection Manager v2.0  |  CMP212 Assessment 2");fl.setFont(new Font("Segoe UI",Font.PLAIN,10));fl.setForeground(new Color(100,110,130));footer.add(fl);
        JPanel center=new JPanel(new BorderLayout());center.setBackground(new Color(245,247,252));center.add(stats,BorderLayout.NORTH);center.add(nav,BorderLayout.CENTER);
        main.add(header,BorderLayout.NORTH);main.add(center,BorderLayout.CENTER);main.add(footer,BorderLayout.SOUTH);add(main);
    }
    private JPanel sc(String label,String value,String sub,Color accent){
        JPanel card=new JPanel();card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,3,0,0,accent),BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210,215,230)),BorderFactory.createEmptyBorder(10,14,10,14))));
        JLabel lbl=new JLabel(label);lbl.setFont(new Font("Segoe UI",Font.PLAIN,11));lbl.setForeground(new Color(90,100,130));
        JLabel val=new JLabel(value);val.setFont(new Font("Segoe UI",Font.BOLD,20));val.setForeground(accent);
        JLabel s=new JLabel(sub);s.setFont(new Font("Segoe UI",Font.PLAIN,10));s.setForeground(new Color(130,140,160));
        card.add(lbl);card.add(val);card.add(s);return card;
    }
    private JButton nb(String text,String sub,Color color,String action){
        JButton btn=new JButton("<html><center><b style='font-size:13px'>"+text+"</b><br><span style='font-size:10px'>"+sub+"</span></center></html>");
        btn.setBackground(color);btn.setForeground(Color.WHITE);btn.setFocusPainted(false);btn.setBorderPainted(false);btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));btn.addActionListener(e->handleNav(action));return btn;
    }
    private void handleNav(String action){
        switch(action){
            case "catalogue":  new ManageStampsFrame(currentUser,stampManager,this).setVisible(true);setVisible(false);break;
            case "collection": new OwnershipFrame(currentUser,stampManager,this).setVisible(true);setVisible(false);break;
            case "wishlist":   new WishlistFrame(currentUser,stampManager,this).setVisible(true);setVisible(false);break;
            case "market":     new MarketplaceFrame(currentUser,stampManager,this).setVisible(true);setVisible(false);break;
            case "admin":      new AdminFrame(currentUser,stampManager,new UserManager(),this).setVisible(true);setVisible(false);break;
            case "topup":      showTopUp();break;
            case "logout":     dispose();new LoginFrame(new UserManager()).setVisible(true);break;
        }
    }
    private void showTopUp(){
        String[] amounts={"£10","£25","£50","£100","£200","£500"};
        String chosen=(String)JOptionPane.showInputDialog(this,String.format("Current balance: £%.2f\n\nSelect amount to add:",currentUser.getBalance()),"Top Up Balance",JOptionPane.PLAIN_MESSAGE,null,amounts,"£50");
        if(chosen!=null){
            double amount=Double.parseDouble(chosen.replace("£",""));
            currentUser.addBalance(amount);
            CSVHandler.getInstance().updateUserBalance(currentUser.getId(),currentUser.getBalance());
            JOptionPane.showMessageDialog(this,String.format("£%.0f added! New balance: £%.2f",amount,currentUser.getBalance()),"Top Up Successful",JOptionPane.INFORMATION_MESSAGE);
            dispose();new MainMenuFrame(currentUser,stampManager).setVisible(true);
        }
    }
}
