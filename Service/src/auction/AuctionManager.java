package auction;
import java.util.ArrayList;
import java.util.List;

public class AuctionManager {
    private static AuctionManager instance;
    private List<Auction> auctions;

    private AuctionManager() {
        auctions = new ArrayList<>();
    }

    public static synchronized AuctionManager getInstance() {
        if (instance == null) {
            instance = new AuctionManager();
        }
        return instance;
    }

    public void addAuction(Auction a) {
        auctions.add(a);
    }

    public Auction findAuction(String id) {
        for (Auction a : auctions) {
            if (a.getAuctionId().equals(id)) { // sửa tên method cho đúng
                return a;
            }
        }
        return null; // để ngoài vòng lặp
    }
}