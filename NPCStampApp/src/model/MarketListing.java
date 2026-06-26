package model;
public class MarketListing {
    private int id,sellerId,highBidderId;
    private String sellerName,stampName,category,condition,notes,highBidderName,endTime;
    private double askPrice,currentBid;
    private boolean isAuction;
    public MarketListing(int id,int sellerId,String sellerName,String stampName,String category,String condition,double askPrice,String notes,boolean isAuction,double currentBid,int highBidderId,String highBidderName,String endTime){
        this.id=id;this.sellerId=sellerId;this.sellerName=sellerName;this.stampName=stampName;this.category=category;this.condition=condition;this.askPrice=askPrice;this.notes=notes;this.isAuction=isAuction;this.currentBid=currentBid;this.highBidderId=highBidderId;this.highBidderName=highBidderName;this.endTime=endTime;}
    public MarketListing(int id,int sellerId,String sellerName,String stampName,String category,String condition,double askPrice,String notes){this(id,sellerId,sellerName,stampName,category,condition,askPrice,notes,false,0,0,"","");}
    public int getId(){return id;} public int getSellerId(){return sellerId;} public String getSellerName(){return sellerName;} public String getStampName(){return stampName;} public String getCategory(){return category;} public String getCondition(){return condition;} public double getAskPrice(){return askPrice;} public String getNotes(){return notes;} public boolean isAuction(){return isAuction;} public double getCurrentBid(){return currentBid;} public int getHighBidderId(){return highBidderId;} public String getHighBidderName(){return highBidderName;} public String getEndTime(){return endTime;}
    public void setId(int id){this.id=id;} public void setCurrentBid(double b){this.currentBid=b;} public void setHighBidderId(int id){this.highBidderId=id;} public void setHighBidderName(String n){this.highBidderName=n;}
    public String toCSV(){return id+","+sellerId+","+sellerName+","+stampName.replace(",",";")+","+category+","+condition+","+askPrice+","+notes.replace(",",";")+","+isAuction+","+currentBid+","+highBidderId+","+highBidderName.replace(",",";")+","+endTime.replace(",",";");}
}
