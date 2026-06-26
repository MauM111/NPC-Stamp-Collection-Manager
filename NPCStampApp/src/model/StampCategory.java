package model;
public class StampCategory {
    private String name,description;
    public StampCategory(String name,String description){this.name=name;this.description=description;}
    public String getName(){return name;} public String getDescription(){return description;}
    @Override public String toString(){return name;}
}
