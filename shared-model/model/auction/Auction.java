package model.auction;

import model.base.Entity;
import model.item.Item;
import shared.enums.AuctionStatus;

import java.time.LocalDateTime;

public class Auction extends Entity {
    private Item item;
    private double currentPrice;
    private int currentWinnerId;
    private AuctionStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    // Getter + Setter
}