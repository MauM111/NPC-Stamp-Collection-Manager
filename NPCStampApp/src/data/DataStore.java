package data;
import model.*;
import java.util.List;
public interface DataStore {
    List<User> loadUsers();
    void saveUsers(List<User> users);
    List<Stamp> loadStamps();
    void saveStamps(List<Stamp> stamps);
    List<OwnedStamp> loadOwnedStamps();
    void saveOwnedStamps(List<OwnedStamp> items);
    List<WishlistItem> loadWishlist();
    void saveWishlist(List<WishlistItem> items);
}
