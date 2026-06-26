package model;
public class CommemorativeStamp extends Stamp {
    public CommemorativeStamp(int id,String name,String country,int year,double value,String description){super(id,name,country,year,value,description,"Commemorative");}
    @Override public String getStampType(){return "Commemorative";}
    @Override public double calculateEstimatedValue(){int age=2025-getYear();return getValue()*(1+age*0.03);}
}
