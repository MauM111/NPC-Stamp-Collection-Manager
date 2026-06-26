package model;
public class MintStamp extends Stamp {
    public MintStamp(int id,String name,String country,int year,double value,String description){super(id,name,country,year,value,description,"Mint");}
    @Override public String getStampType(){return "Mint";}
    @Override public double calculateEstimatedValue(){int age=2025-getYear();return getValue()*(1+age*0.05);}
}
