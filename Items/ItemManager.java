package com.yourteam.auction.manager;

import com.yourteam.auction.model.item.Item;
import java.util.HashMap;
import java.util.Map;

/**
 * Quản lý danh sách sản phẩm
 */
public class ItemManager {

    private Map<String, Item> items = new HashMap<>();

    /**
     * Thêm sản phẩm
     */
    public void addItem(Item item) {
        items.put(item.getId(), item);
    }

    /**
     * Xóa sản phẩm
     */
    public void removeItem(String id) {
        items.remove(id);
    }

    /**
     * Lấy sản phẩm
     */
    public Item getItem(String id) {
        return items.get(id);
    }

    //Hiển thị tất cả sản phẩm
    public void displayAll() {
        for (Item item : items.values()) {
            item.printInfo();
        }
    }
}