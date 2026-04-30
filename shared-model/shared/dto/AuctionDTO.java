package shared.dto;

import shared.enums.AuctionStatus;
import java.time.LocalDateTime;

public class AuctionDTO {
    private int id;
    private ItemDTO item;
    private double currentPrice;
    private int currentWinnerId;
    private AuctionStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    // Getter + Setter
}