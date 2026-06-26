package model;
public class OwnedStamp extends StampItem {
    private String condition;
    public OwnedStamp(int id,int userId,String stampName,String category,String condition,String notes){super(id,userId,stampName,category,notes);this.condition=condition;}
    public String getCondition(){return condition;} public void setCondition(String c){this.condition=c;}
    @Override public String getExtraDetail(){return "Condition: "+condition;}
    @Override public String toCSV(){return getId()+","+getUserId()+","+getStampName().replace(",",";")+","+getCategory()+","+condition+","+getNotes().replace(",",";");}
}
