package model.item;

import model.base.Entity;
import shared.enums.ItemType;

/**
 * Abstract class Item – class cha của các loại sản phẩm đấu giá.
 */
public abstract class Item extends Entity {

    private String name;
    private String description;
    private double startingPrice;
    private String sellerId;
    private final ItemType itemType;

    protected Item(String name, String description, double startingPrice,
                   String sellerId, ItemType itemType) {
        super();
        this.name          = name;
        this.description   = description;
        this.startingPrice = startingPrice;
        this.sellerId      = sellerId;
        this.itemType      = itemType;
    }

    protected Item(String id, String name, String description, double startingPrice,
                   String sellerId, ItemType itemType) {
        super(id);
        this.name          = name;
        this.description   = description;
        this.startingPrice = startingPrice;
        this.sellerId      = sellerId;
        this.itemType      = itemType;
    }

    // ── Getters / Setters ──────────────────────────────────────
    public String   getName()             { return name; }
    public String   getDescription()      { return description; }
    public double   getStartingPrice()    { return startingPrice; }
    public String   getSellerId()         { return sellerId; }
    public ItemType getItemType()         { return itemType; }

    public void setName(String name)                   { this.name = name; touch(); }
    public void setDescription(String description)     { this.description = description; touch(); }
    public void setStartingPrice(double startingPrice) { this.startingPrice = startingPrice; touch(); }

    @Override
    public String printInfo() {
        return String.format("[%s] id=%s name=%s startingPrice=%.2f sellerId=%s",
                itemType, getId(), name, startingPrice, sellerId);
    }
}
