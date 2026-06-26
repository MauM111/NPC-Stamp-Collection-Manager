package service;
import data.CSVHandler;
import model.User;
import java.util.List;
public class UserManager {
    private final CSVHandler csv;
    public UserManager(){this.csv=CSVHandler.getInstance();}
    public boolean register(String username,String password){return register(username,password,false);}
    public boolean register(String username,String password,boolean isAdmin){
        if(username==null||username.trim().isEmpty())return false;
        if(password==null||password.length()<4)return false;
        List<User> users=csv.loadUsers();
        for(User u:users)if(u.getUsername().equalsIgnoreCase(username.trim()))return false;
        int newId=users.isEmpty()?1:users.get(users.size()-1).getId()+1;
        users.add(new User(newId,username.trim(),password,isAdmin));
        csv.saveUsers(users);return true;
    }
    public User login(String username,String password){User f=findUser(username);return(f!=null&&f.validatePassword(password))?f:null;}
    public User findUser(String username){for(User u:csv.loadUsers())if(u.getUsername().equalsIgnoreCase(username))return u;return null;}
    public List<User> getAllUsers(){return csv.loadUsers();}
}
