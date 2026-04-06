package com.yourteam.auction.model.item;

import java.time.LocalDateTime;

/**
 * Sản phẩm nghệ thuật
 */
public class Art extends Item {

    private String artist;

    public Art(String id, String name, String description,
               double startingPrice,
               LocalDateTime startTime,
               LocalDateTime endTime,
               String artist) {

        super(id, name, description, startingPrice, startTime, endTime);
        this.artist = artist;
    }

    @Override
    public void printInfo() {
        System.out.println("Art: " + name +
                " | Artist: " + artist +
                " | Current Price: " + currentPrice);
    }
}