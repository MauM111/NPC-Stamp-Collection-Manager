package model;
public class WishlistItem extends StampItem {
    private String priority;
    public WishlistItem(int id,int userId,String stampName,String category,String priority,String notes){super(id,userId,stampName,category,notes);this.priority=priority;}
    public String getPriority(){return priority;} public void setPriority(String p){this.priority=p;}
    @Override public String getExtraDetail(){return "Priority: "+priority;}
    @Override public String toCSV(){return getId()+","+getUserId()+","+getStampName().replace(",",";")+","+getCategory()+","+priority+","+getNotes().replace(",",";");}
}
