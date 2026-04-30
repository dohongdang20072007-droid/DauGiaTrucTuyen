package model.item;

import model.base.Entity;
import shared.enums.ItemType;

public abstract class Item extends Entity {
    protected String name;
    protected String description;
    protected ItemType type;

    // Getter + Setter
}