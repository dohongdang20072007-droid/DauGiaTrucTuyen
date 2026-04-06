package com.yourteam.auction.model.item;

import java.time.LocalDateTime;

/**
 * Abstract class đại diện cho sản phẩm đấu giá
 * Không tạo trực tiếp mà phải thông qua class con (Electronics, Art,...)
 */
public abstract class Item extends Entity {

    protected String name;
    protected String description;

    protected double startingPrice;   // giá khởi điểm
    protected double currentPrice;    // giá hiện tại cao nhất

    protected LocalDateTime startTime;
    protected LocalDateTime endTime;

    public Item(String id, String name, String description,
                double startingPrice,
                LocalDateTime startTime,
                LocalDateTime endTime) {

        super(id);

        // validate dữ liệu
        if (startingPrice <= 0) {
            throw new IllegalArgumentException("Starting price must > 0");
        }

        this.name = name;
        this.description = description;
        this.startingPrice = startingPrice;
        this.currentPrice = startingPrice;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    /**
     * Cập nhật giá đấu
     */
    public void updatePrice(double newPrice) {
        if (newPrice <= currentPrice) {
            throw new IllegalArgumentException("Bid must be higher than current price");
        }
        this.currentPrice = newPrice;
    }

    /**
     * Kiểm tra còn trong thời gian đấu giá không
     */
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(startTime) && now.isBefore(endTime);
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public String getName() {
        return name;
    }

    // polymorphism
    public abstract void printInfo();
}