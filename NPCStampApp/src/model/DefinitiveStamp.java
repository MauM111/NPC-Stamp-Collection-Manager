package model;
public class DefinitiveStamp extends Stamp {
    public DefinitiveStamp(int id,String name,String country,int year,double value,String description){super(id,name,country,year,value,description,"Definitive");}
    @Override public String getStampType(){return "Definitive";}
    @Override public double calculateEstimatedValue(){int age=2025-getYear();return getValue()*(1+age*0.01);}
}
