package model;
public class UsedStamp extends Stamp {
    public UsedStamp(int id,String name,String country,int year,double value,String description){super(id,name,country,year,value,description,"Used");}
    @Override public String getStampType(){return "Used";}
    @Override public double calculateEstimatedValue(){int age=2025-getYear();return getValue()*(1+age*0.005);}
}
