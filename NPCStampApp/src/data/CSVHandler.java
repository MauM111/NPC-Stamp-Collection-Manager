package data;

import model.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CSVHandler implements DataStore {

    private static CSVHandler instance;
    private static final String DATA_DIR      = "datafiles/";
    private static final String USERS_FILE    = DATA_DIR + "users.csv";
    private static final String STAMPS_FILE   = DATA_DIR + "stamps.csv";
    private static final String OWNED_FILE    = DATA_DIR + "owned.csv";
    private static final String WISHLIST_FILE = DATA_DIR + "wishlist.csv";
    private static final String MARKET_FILE   = DATA_DIR + "market.csv";

    private CSVHandler() {}

    public static CSVHandler getInstance() {
        if (instance == null) instance = new CSVHandler();
        return instance;
    }

    public void initialise() {
        new File(DATA_DIR).mkdirs();
        for (String f : new String[]{USERS_FILE,STAMPS_FILE,OWNED_FILE,WISHLIST_FILE,MARKET_FILE})
            createIfMissing(f);
        seedDefaultData();
    }

    private void createIfMissing(String path) {
        File f = new File(path);
        if (!f.exists()) try { f.createNewFile(); } catch (IOException e) {}
    }

    private void seedDefaultData() {
        if (loadUsers().isEmpty()) {
            List<User> u = new ArrayList<>();
            u.add(new User(1,"admin","admin123",true,0));
            u.add(new User(2,"alice","alice123",false,500.00));
            u.add(new User(3,"bob","bob123",false,350.00));
            u.add(new User(4,"carol","carol123",false,200.00));
            u.add(new User(5,"david","david123",false,150.00));
            saveUsers(u);
        }
        if (loadStamps().isEmpty()) {
            List<Stamp> s = new ArrayList<>();
            // DEFINITIVE (15)
            s.add(new DefinitiveStamp(1,"Penny Black","United Kingdom",1840,3500.00,"World's first adhesive postage stamp"));
            s.add(new DefinitiveStamp(2,"Machin Series","United Kingdom",1967,1.50,"Long-running iconic definitive series"));
            s.add(new DefinitiveStamp(3,"Rowland Hill","United Kingdom",1879,45.00,"Creator of the modern postal system"));
            s.add(new DefinitiveStamp(4,"King Edward VII 1d","United Kingdom",1902,28.00,"First stamp of the Edwardian era"));
            s.add(new DefinitiveStamp(5,"Queen Victoria 1d Lilac","United Kingdom",1881,18.00,"Victorian surface-printed definitive"));
            s.add(new DefinitiveStamp(6,"George VI Definitive","United Kingdom",1937,8.00,"Wartime definitive series"));
            s.add(new DefinitiveStamp(7,"Wilding Definitive 2d","United Kingdom",1952,6.00,"Dorothy Wilding portrait series"));
            s.add(new DefinitiveStamp(8,"Castles High Value","United Kingdom",1955,120.00,"High value castle definitives"));
            s.add(new DefinitiveStamp(9,"Machin 1st Class","United Kingdom",1993,1.20,"Self-adhesive Machin definitive"));
            s.add(new DefinitiveStamp(10,"US Liberty Bell","USA",1926,15.00,"Classic American definitive issue"));
            s.add(new DefinitiveStamp(11,"French Marianne","France",1945,8.00,"Post-war Marianne definitive"));
            s.add(new DefinitiveStamp(12,"German Eagle","Germany",1923,220.00,"Weimar Republic inflation-era stamp"));
            s.add(new DefinitiveStamp(13,"Australian Kangaroo","Australia",1913,95.00,"First Australian Commonwealth stamp"));
            s.add(new DefinitiveStamp(14,"Canadian Beaver","Canada",1859,850.00,"World-famous Three Pence Beaver"));
            s.add(new DefinitiveStamp(15,"Cape of Good Hope Triangle","South Africa",1853,1200.00,"Famous triangular Cape stamp"));
            // COMMEMORATIVE (15)
            s.add(new CommemorativeStamp(16,"Moon Landing","USA",1969,12.00,"Apollo 11 commemorative stamp"));
            s.add(new CommemorativeStamp(17,"Queen's Jubilee","United Kingdom",2022,5.00,"Platinum Jubilee celebration"));
            s.add(new CommemorativeStamp(18,"Olympics 1948","United Kingdom",1948,22.00,"London Summer Olympics"));
            s.add(new CommemorativeStamp(19,"Concorde First Flight","United Kingdom",1969,30.00,"Supersonic passenger flight"));
            s.add(new CommemorativeStamp(20,"Churchill Memorial","United Kingdom",1965,18.00,"Sir Winston Churchill"));
            s.add(new CommemorativeStamp(21,"Shakespeare 400th","United Kingdom",1964,9.00,"400th anniversary of Shakespeare"));
            s.add(new CommemorativeStamp(22,"World Cup 1966","United Kingdom",1966,35.00,"England World Cup victory"));
            s.add(new CommemorativeStamp(23,"D-Day 50th Anniversary","United Kingdom",1994,4.00,"50th anniversary of D-Day"));
            s.add(new CommemorativeStamp(24,"Festival of Britain","United Kingdom",1951,19.00,"Post-war Festival of Britain"));
            s.add(new CommemorativeStamp(25,"Berlin Wall Fall","Germany",1989,6.00,"Fall of the Berlin Wall"));
            s.add(new CommemorativeStamp(26,"First Man on Moon","USA",1969,8.00,"NASA Apollo program"));
            s.add(new CommemorativeStamp(27,"Coronation 1953","United Kingdom",1953,40.00,"Queen Elizabeth II Coronation"));
            s.add(new CommemorativeStamp(28,"Royal Wedding 1981","United Kingdom",1981,3.50,"Charles and Diana wedding"));
            s.add(new CommemorativeStamp(29,"Millennium Dome","United Kingdom",1999,2.50,"Year 2000 celebration"));
            s.add(new CommemorativeStamp(30,"Olympic Games 2012","United Kingdom",2012,3.00,"London 2012 Olympics"));
            // USED (10)
            s.add(new UsedStamp(31,"Victorian 1d Red","United Kingdom",1841,8.50,"Classic Victorian used stamp"));
            s.add(new UsedStamp(32,"King George V 1d","United Kingdom",1912,4.00,"Used George V era stamp"));
            s.add(new UsedStamp(33,"Penny Red Plate 77","United Kingdom",1857,22.00,"Plated penny red used"));
            s.add(new UsedStamp(34,"Edward VIII 1d","United Kingdom",1936,55.00,"Rare short reign used stamp"));
            s.add(new UsedStamp(35,"George V Seahorse 2/6","United Kingdom",1913,120.00,"High value Seahorse used"));
            s.add(new UsedStamp(36,"Victorian 2d Blue","United Kingdom",1840,180.00,"Two Penny Blue used copy"));
            s.add(new UsedStamp(37,"Edwardian 4d Orange","United Kingdom",1909,14.00,"Used Edwardian issue"));
            s.add(new UsedStamp(38,"George VI 1/- Bistre","United Kingdom",1939,9.00,"Used wartime definitive"));
            s.add(new UsedStamp(39,"US Civil War Issue","USA",1863,45.00,"Used during American Civil War"));
            s.add(new UsedStamp(40,"French Napoleon III","France",1853,38.00,"Used Second Empire stamp"));
            // MINT (10)
            s.add(new MintStamp(41,"Elizabethan Definitive 4d","United Kingdom",1952,25.00,"First Elizabethan era mint"));
            s.add(new MintStamp(42,"Churchill Memorial Mint","United Kingdom",1965,22.00,"Mint condition Churchill"));
            s.add(new MintStamp(43,"Wilding Definitive Mint","United Kingdom",1952,6.00,"Mint Wilding portrait"));
            s.add(new MintStamp(44,"Castles Definitive Mint","United Kingdom",1955,145.00,"Mint high value castle"));
            s.add(new MintStamp(45,"Coronation Omnibus","United Kingdom",1953,48.00,"Mint coronation set"));
            s.add(new MintStamp(46,"Festival of Britain Mint","United Kingdom",1951,24.00,"Mint festival issue"));
            s.add(new MintStamp(47,"George V Silver Jubilee","United Kingdom",1935,12.00,"Mint Silver Jubilee stamp"));
            s.add(new MintStamp(48,"VE Day 50th Mint","United Kingdom",1995,3.50,"Mint VE Day anniversary"));
            s.add(new MintStamp(49,"Machin High Value £5","United Kingdom",1988,32.00,"Mint high value Machin"));
            s.add(new MintStamp(50,"Penny Black Replica Mint","United Kingdom",1990,5.00,"150th anniversary mint replica"));
            saveStamps(s);
        }
        if (loadMarket().isEmpty()) {
            List<MarketListing> market = new ArrayList<>();
            // Seed some Buy Now listings (seller = alice, id=2)
            market.add(new MarketListing(1,2,"alice","Machin Series","Definitive","Near Mint",2.50,"Classic series",false,0,0,"",""));
            market.add(new MarketListing(2,2,"alice","Moon Landing","Commemorative","Fine",18.00,"Apollo 11 - great condition",false,0,0,"",""));
            market.add(new MarketListing(3,3,"bob","Victorian 1d Red","Used","Good",6.00,"Victorian era classic",false,0,0,"",""));
            market.add(new MarketListing(4,3,"bob","King George V 1d","Used","Fine",5.50,"Lovely used example",false,0,0,"",""));
            market.add(new MarketListing(5,4,"carol","Festival of Britain","Commemorative","Very Good",14.00,"Post-war classic",false,0,0,"",""));
            // Seed some Auction listings
            market.add(new MarketListing(6,2,"alice","Olympics 1948","Commemorative","Fine",15.00,"London Olympics commemorative",true,0,0,"","23:59 30/06/2026"));
            market.add(new MarketListing(7,3,"bob","Wilding Definitive Mint","Mint","Near Mint",8.00,"Mint condition Wilding",true,0,0,"","18:00 28/06/2026"));
            market.add(new MarketListing(8,4,"carol","George V Silver Jubilee","Mint","Fine",10.00,"Silver Jubilee 1935",true,0,0,"","12:00 27/06/2026"));
            market.add(new MarketListing(9,5,"david","Penny Red Plate 77","Used","Good",18.00,"Plated penny red",true,0,0,"","20:00 29/06/2026"));
            market.add(new MarketListing(10,3,"bob","World Cup 1966","Commemorative","Very Good",28.00,"England World Cup - rare",true,0,0,"","15:00 01/07/2026"));
            saveMarket(market);
        }
    }

    @Override
    public List<User> loadUsers() {
        List<User> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim(); if (line.isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length >= 4) {
                    boolean isAdmin = "true".equals(p[3].trim());
                    double bal = p.length >= 5 ? Double.parseDouble(p[4].trim()) : (isAdmin ? 0 : 100);
                    list.add(new User(Integer.parseInt(p[0].trim()),p[1].trim(),p[2].trim(),isAdmin,bal));
                }
            }
        } catch (IOException e) {}
        return list;
    }

    @Override
    public void saveUsers(List<User> users) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(USERS_FILE, false))) {
            for (User u : users) pw.println(u.toCSV());
        } catch (IOException e) {}
    }

    public void updateUserBalance(int userId, double newBalance) {
        List<User> users = loadUsers();
        for (User u : users) { if (u.getId()==userId) { u.setBalance(newBalance); break; } }
        saveUsers(users);
    }

    @Override
    public List<Stamp> loadStamps() {
        List<Stamp> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(STAMPS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim(); if (line.isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length >= 8) {
                    int id=Integer.parseInt(p[0].trim()); String name=p[1].trim().replace(";",","),country=p[2].trim();
                    int year=Integer.parseInt(p[3].trim()); double val=Double.parseDouble(p[4].trim());
                    String desc=p[5].trim().replace(";",","),type=p[7].trim();
                    switch(type){
                        case "Commemorative": list.add(new CommemorativeStamp(id,name,country,year,val,desc)); break;
                        case "Used":          list.add(new UsedStamp(id,name,country,year,val,desc)); break;
                        case "Mint":          list.add(new MintStamp(id,name,country,year,val,desc)); break;
                        default:              list.add(new DefinitiveStamp(id,name,country,year,val,desc));
                    }
                }
            }
        } catch (IOException e) {}
        return list;
    }

    @Override
    public void saveStamps(List<Stamp> stamps) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(STAMPS_FILE, false))) {
            for (Stamp s : stamps) pw.println(s.toCSV());
        } catch (IOException e) {}
    }

    @Override
    public List<OwnedStamp> loadOwnedStamps() {
        List<OwnedStamp> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(OWNED_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim(); if (line.isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length >= 6)
                    list.add(new OwnedStamp(Integer.parseInt(p[0].trim()),Integer.parseInt(p[1].trim()),
                        p[2].trim().replace(";",","),p[3].trim(),p[4].trim(),p[5].trim().replace(";",",")));
            }
        } catch (IOException e) {}
        return list;
    }

    @Override
    public void saveOwnedStamps(List<OwnedStamp> items) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(OWNED_FILE, false))) {
            for (OwnedStamp o : items) pw.println(o.toCSV());
        } catch (IOException e) {}
    }

    @Override
    public List<WishlistItem> loadWishlist() {
        List<WishlistItem> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(WISHLIST_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim(); if (line.isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length >= 6)
                    list.add(new WishlistItem(Integer.parseInt(p[0].trim()),Integer.parseInt(p[1].trim()),
                        p[2].trim().replace(";",","),p[3].trim(),p[4].trim(),p[5].trim().replace(";",",")));
            }
        } catch (IOException e) {}
        return list;
    }

    @Override
    public void saveWishlist(List<WishlistItem> items) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(WISHLIST_FILE, false))) {
            for (WishlistItem w : items) pw.println(w.toCSV());
        } catch (IOException e) {}
    }

    public List<MarketListing> loadMarket() {
        List<MarketListing> list = new ArrayList<>();
        createIfMissing(MARKET_FILE);
        try (BufferedReader br = new BufferedReader(new FileReader(MARKET_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim(); if (line.isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length >= 8) {
                    boolean isAuction = p.length>=9 && "true".equals(p[8].trim());
                    double currentBid = p.length>=10 ? Double.parseDouble(p[9].trim()) : 0;
                    int highBidderId  = p.length>=11 ? Integer.parseInt(p[10].trim()) : 0;
                    String highBidder = p.length>=12 ? p[11].trim().replace(";",",") : "";
                    String endTime    = p.length>=13 ? p[12].trim().replace(";",",") : "";
                    list.add(new MarketListing(Integer.parseInt(p[0].trim()),Integer.parseInt(p[1].trim()),
                        p[2].trim(),p[3].trim().replace(";",","),p[4].trim(),p[5].trim(),
                        Double.parseDouble(p[6].trim()),p[7].trim().replace(";",","),
                        isAuction,currentBid,highBidderId,highBidder,endTime));
                }
            }
        } catch (IOException e) {}
        return list;
    }

    public void saveMarket(List<MarketListing> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(MARKET_FILE, false))) {
            for (MarketListing m : list) pw.println(m.toCSV());
        } catch (IOException e) {}
    }

    public void addListing(MarketListing item) {
        List<MarketListing> list = loadMarket();
        int newId = list.isEmpty() ? 1 : list.get(list.size()-1).getId()+1;
        item.setId(newId); list.add(item); saveMarket(list);
    }

    public void updateListing(MarketListing updated) {
        List<MarketListing> list = loadMarket();
        for (int i=0;i<list.size();i++) if (list.get(i).getId()==updated.getId()) { list.set(i,updated); break; }
        saveMarket(list);
    }

    public void removeListing(int id) {
        List<MarketListing> list = loadMarket();
        list.removeIf(m -> m.getId()==id); saveMarket(list);
    }
}
