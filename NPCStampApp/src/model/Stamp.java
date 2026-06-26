package model;
public abstract class Stamp {
    private int id; private String name; private String country; private int year; private double value; private String description; private String categoryName;
    public Stamp(int id,String name,String country,int year,double value,String description,String categoryName){this.id=id;this.name=name;this.country=country;this.year=year;this.value=value;this.description=description;this.categoryName=categoryName;}
    public abstract String getStampType();
    public abstract double calculateEstimatedValue();
    public int getId(){return id;} public String getName(){return name;} public String getCountry(){return country;} public int getYear(){return year;} public double getValue(){return value;} public String getDescription(){return description;} public String getCategoryName(){return categoryName;}
    public void setId(int id){this.id=id;} public void setName(String n){this.name=n;} public void setCountry(String c){this.country=c;} public void setYear(int y){this.year=y;} public void setValue(double v){this.value=v;} public void setDescription(String d){this.description=d;} public void setCategoryName(String c){this.categoryName=c;}
    @Override public String toString(){return "["+getStampType()+"] "+name+" ("+country+", "+year+") - £"+String.format("%.2f",value);}
    public String toCSV(){return id+","+name.replace(",",";")+","+country+","+year+","+value+","+description.replace(",",";")+","+categoryName+","+getStampType();}
}
