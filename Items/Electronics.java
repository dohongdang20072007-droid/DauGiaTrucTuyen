package com.yourteam.auction.model.item;

import java.time.LocalDateTime;

/**
 * Sản phẩm điện tử
 */
public class Electronics extends Item {

    private String brand;

    public Electronics(String id, String name, String description,
                       double startingPrice,
                       LocalDateTime startTime,
                       LocalDateTime endTime,
                       String brand) {

        super(id, name, description, startingPrice, startTime, endTime);
        this.brand = brand;
    }

    @Override
    public void printInfo() {
        System.out.println("Electronics: " + name +
                " | Brand: " + brand +
                " | Current Price: " + currentPrice);
    }
}