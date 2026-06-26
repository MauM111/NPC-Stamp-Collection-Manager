package model;
public abstract class StampItem {
    private int id; private int userId; private String stampName; private String category; private String notes;
    public StampItem(int id,int userId,String stampName,String category,String notes){this.id=id;this.userId=userId;this.stampName=stampName;this.category=category;this.notes=notes;}
    public abstract String getExtraDetail();
    public abstract String toCSV();
    public int getId(){return id;} public int getUserId(){return userId;} public String getStampName(){return stampName;} public String getCategory(){return category;} public String getNotes(){return notes;}
    public void setId(int id){this.id=id;} public void setStampName(String s){this.stampName=s;} public void setCategory(String c){this.category=c;} public void setNotes(String n){this.notes=n;}
    @Override public String toString(){return stampName+" ["+category+"] - "+getExtraDetail();}
}
