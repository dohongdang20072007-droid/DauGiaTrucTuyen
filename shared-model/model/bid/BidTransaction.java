package model.bid;

import model.base.Entity;

import java.time.LocalDateTime;

public class BidTransaction extends Entity {
    private int auctionId;
    private int bidderId;
    private double amount;
    private LocalDateTime time;

    // Getter + Setter
}