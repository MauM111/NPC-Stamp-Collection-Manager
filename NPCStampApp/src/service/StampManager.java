package service;
import data.CSVHandler;
import model.*;
import java.util.ArrayList;
import java.util.List;
public class StampManager {
    private final CSVHandler csv;
    public StampManager(){this.csv=CSVHandler.getInstance();}
    public List<Stamp> getAllStamps(){return csv.loadStamps();}
    public List<Stamp> getStampsByCategory(String category){
        List<Stamp> r=new ArrayList<>();
        for(Stamp s:csv.loadStamps())if(s.getCategoryName().equalsIgnoreCase(category))r.add(s);
        return r;
    }
    public List<OwnedStamp> getOwnedStampsByUser(int userId){
        List<OwnedStamp> r=new ArrayList<>();
        for(OwnedStamp o:csv.loadOwnedStamps())if(o.getUserId()==userId)r.add(o);
        return r;
    }
    public void addOwnedStamp(OwnedStamp stamp){
        List<OwnedStamp> list=csv.loadOwnedStamps();
        int newId=list.isEmpty()?1:list.get(list.size()-1).getId()+1;
        stamp.setId(newId);list.add(stamp);csv.saveOwnedStamps(list);
    }
    public void updateOwnedStamp(OwnedStamp updated){
        List<OwnedStamp> list=csv.loadOwnedStamps();
        for(int i=0;i<list.size();i++)if(list.get(i).getId()==updated.getId()){list.set(i,updated);break;}
        csv.saveOwnedStamps(list);
    }
    public void deleteOwnedStamp(int id){
        List<OwnedStamp> list=csv.loadOwnedStamps();list.removeIf(o->o.getId()==id);csv.saveOwnedStamps(list);
    }
    public List<WishlistItem> getWishlistByUser(int userId){
        List<WishlistItem> r=new ArrayList<>();
        for(WishlistItem w:csv.loadWishlist())if(w.getUserId()==userId)r.add(w);
        return r;
    }
    public void addWishlistItem(WishlistItem item){
        List<WishlistItem> list=csv.loadWishlist();
        int newId=list.isEmpty()?1:list.get(list.size()-1).getId()+1;
        item.setId(newId);list.add(item);csv.saveWishlist(list);
    }
    public void updateWishlistItem(WishlistItem updated){
        List<WishlistItem> list=csv.loadWishlist();
        for(int i=0;i<list.size();i++)if(list.get(i).getId()==updated.getId()){list.set(i,updated);break;}
        csv.saveWishlist(list);
    }
    public void deleteWishlistItem(int id){
        List<WishlistItem> list=csv.loadWishlist();list.removeIf(w->w.getId()==id);csv.saveWishlist(list);
    }
}
