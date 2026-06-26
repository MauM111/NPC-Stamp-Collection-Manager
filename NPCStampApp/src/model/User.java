package model;
public class User {
    private int id; private String username; private String password; private boolean admin; private double balance;
    public User(int id,String username,String password,boolean admin){this.id=id;this.username=username;this.password=password;this.admin=admin;this.balance=admin?0.0:100.0;}
    public User(int id,String username,String password,boolean admin,double balance){this.id=id;this.username=username;this.password=password;this.admin=admin;this.balance=balance;}
    public boolean validatePassword(String input){return this.password.equals(input);}
    public int getId(){return id;} public String getUsername(){return username;} public String getPassword(){return password;} public boolean isAdmin(){return admin;} public double getBalance(){return balance;}
    public void setId(int id){this.id=id;} public void setUsername(String u){this.username=u;} public void setPassword(String p){this.password=p;} public void setAdmin(boolean a){this.admin=a;} public void setBalance(double b){this.balance=b;}
    public void addBalance(double amount){this.balance+=amount;}
    public boolean deduct(double amount){if(this.balance<amount)return false;this.balance-=amount;return true;}
    public String toCSV(){return id+","+username+","+password+","+admin+","+String.format("%.2f",balance);}
    @Override public String toString(){return username;}
}
