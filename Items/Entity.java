package com.yourteam.auction.model.item;

/**
 * Lớp cha chung cho tất cả object trong hệ thống
 * Chứa id duy nhất
 */
public abstract class Entity {
    protected String id;

    public Entity(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}