package ui;
import service.UserManager;
import model.User;
import javax.swing.*;
import java.awt.*;
import java.util.List;
public class LoginFrame extends JFrame {
    private final UserManager userManager;
    private JTextField usernameField;
    private JPasswordField passwordField;
    public LoginFrame(UserManager userManager){
        this.userManager=userManager;
        setTitle("NPC Stamp Collector - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460,390);setLocationRelativeTo(null);setResizable(false);
        initComponents();
    }
    private void initComponents(){
        JPanel main=new JPanel(new BorderLayout());main.setBackground(Color.WHITE);
        JPanel header=new JPanel();header.setLayout(new BoxLayout(header,BoxLayout.Y_AXIS));
        header.setBackground(new Color(25,55,110));header.setBorder(BorderFactory.createEmptyBorder(20,20,16,20));
        JLabel title=new JLabel("Newcastle Philatelist Club");title.setFont(new Font("Segoe UI",Font.BOLD,19));title.setForeground(Color.WHITE);title.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub=new JLabel("Stamp Collection Manager");sub.setFont(new Font("Segoe UI",Font.PLAIN,12));sub.setForeground(new Color(160,200,255));sub.setAlignmentX(CENTER_ALIGNMENT);
        header.add(title);header.add(Box.createVerticalStrut(4));header.add(sub);
        JPanel form=new JPanel(new GridBagLayout());form.setBackground(Color.WHITE);form.setBorder(BorderFactory.createEmptyBorder(20,40,10,40));
        GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(7,6,7,6);g.fill=GridBagConstraints.HORIZONTAL;
        usernameField=new JTextField(16);passwordField=new JPasswordField(16);styleField(usernameField);styleField(passwordField);
        JLabel ul=bLabel("Username:");JLabel pl=bLabel("Password:");
        g.gridx=0;g.gridy=0;form.add(ul,g);g.gridx=1;form.add(usernameField,g);
        g.gridx=0;g.gridy=1;form.add(pl,g);g.gridx=1;form.add(passwordField,g);
        JPanel btns=new JPanel(new FlowLayout(FlowLayout.CENTER,10,0));btns.setBackground(Color.WHITE);
        JButton lb=makeBtn("Login",new Color(25,90,175));JButton rb=makeBtn("Register",new Color(20,120,70));
        btns.add(lb);btns.add(rb);g.gridx=0;g.gridy=2;g.gridwidth=2;form.add(btns,g);
        JPanel quick=new JPanel();quick.setLayout(new BoxLayout(quick,BoxLayout.Y_AXIS));
        quick.setBackground(new Color(245,247,252));quick.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,new Color(220,225,235)),BorderFactory.createEmptyBorder(10,16,12,16)));
        JLabel ql=new JLabel("Quick login:");ql.setFont(new Font("Segoe UI",Font.BOLD,11));ql.setForeground(new Color(80,90,120));ql.setAlignmentX(LEFT_ALIGNMENT);
        quick.add(ql);quick.add(Box.createVerticalStrut(7));
        JPanel qbtns=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));qbtns.setBackground(new Color(245,247,252));
        List<User> users=userManager.getAllUsers();
        for(User u:users){
            JButton qb=new JButton(u.getUsername()+(u.isAdmin()?" (Admin)":""));
            qb.setFont(new Font("Segoe UI",Font.PLAIN,11));
            qb.setBackground(u.isAdmin()?new Color(255,240,210):new Color(230,240,255));
            qb.setForeground(u.isAdmin()?new Color(100,60,10):new Color(20,60,130));
            qb.setBorderPainted(false);qb.setFocusPainted(false);qb.setOpaque(true);
            qb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            qb.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
            final String un=u.getUsername(),pw=u.getPassword();
            qb.addActionListener(e->{usernameField.setText(un);passwordField.setText(pw);handleLogin();});
            qbtns.add(qb);
        }
        qbtns.setAlignmentX(LEFT_ALIGNMENT);quick.add(qbtns);
        main.add(header,BorderLayout.NORTH);main.add(form,BorderLayout.CENTER);main.add(quick,BorderLayout.SOUTH);add(main);
        lb.addActionListener(e->handleLogin());rb.addActionListener(e->handleRegister());passwordField.addActionListener(e->handleLogin());
    }
    private void handleLogin(){
        String u=usernameField.getText().trim(),p=new String(passwordField.getPassword());
        if(u.isEmpty()||p.isEmpty()){JOptionPane.showMessageDialog(this,"Please enter username and password.","Error",JOptionPane.ERROR_MESSAGE);return;}
        User user=userManager.login(u,p);
        if(user!=null){dispose();new MainMenuFrame(user,new service.StampManager()).setVisible(true);}
        else{JOptionPane.showMessageDialog(this,"Invalid username or password.","Login Failed",JOptionPane.ERROR_MESSAGE);passwordField.setText("");}
    }
    private void handleRegister(){
        String u=usernameField.getText().trim(),p=new String(passwordField.getPassword());
        if(u.isEmpty()||p.isEmpty()){JOptionPane.showMessageDialog(this,"Please enter a username and password.","Error",JOptionPane.ERROR_MESSAGE);return;}
        if(userManager.register(u,p))JOptionPane.showMessageDialog(this,"Account created! You can now log in.","Success",JOptionPane.INFORMATION_MESSAGE);
        else JOptionPane.showMessageDialog(this,"Username already exists or password too short (min 4 chars).","Error",JOptionPane.ERROR_MESSAGE);
    }
    private JLabel bLabel(String t){JLabel l=new JLabel(t);l.setFont(new Font("Segoe UI",Font.BOLD,13));return l;}
    private void styleField(JTextField f){f.setFont(new Font("Segoe UI",Font.PLAIN,13));f.setForeground(new Color(25,30,50));f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(190,200,220)),BorderFactory.createEmptyBorder(5,8,5,8)));}
    private JButton makeBtn(String t,Color c){JButton b=new JButton(t);b.setBackground(c);b.setForeground(Color.WHITE);b.setFont(new Font("Segoe UI",Font.BOLD,13));b.setFocusPainted(false);b.setBorderPainted(false);b.setOpaque(true);b.setPreferredSize(new Dimension(110,36));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}
}
