package factory;

import model.item.Art;
import model.item.Electronics;
import model.item.Item;
import model.item.Vehicle;
import shared.enums.ItemType;

import java.util.Map;

/**
 * Factory Method – tạo Electronics / Art / Vehicle theo ItemType.
 */
public class ItemFactory {

    private ItemFactory() {}

    /**
     * Tạo Item từ thông tin cơ bản (không có id – item mới).
     *
     * @param extraProps map chứa thuộc tính riêng từng loại, có thể null.
     */
    public static Item create(String name, String description, double startingPrice,
                              String sellerId, ItemType type, Map<String, String> extraProps) {
        return switch (type) {
            case ELECTRONICS -> new Electronics(
                    name, description, startingPrice, sellerId,
                    get(extraProps, "brand", "Unknown"),
                    get(extraProps, "modelNumber", "N/A"),
                    parseInt(get(extraProps, "warrantyMonths", "12"))
            );
            case ART -> new Art(
                    name, description, startingPrice, sellerId,
                    get(extraProps, "artist", "Unknown"),
                    parseInt(get(extraProps, "yearCreated", "2000")),
                    get(extraProps, "medium", "Mixed media")
            );
            case VEHICLE -> new Vehicle(
                    name, description, startingPrice, sellerId,
                    get(extraProps, "make", "Unknown"),
                    get(extraProps, "model", "Unknown"),
                    parseInt(get(extraProps, "year", "2000")),
                    parseInt(get(extraProps, "mileage", "0"))
            );
        };
    }

    /**
     * Tạo Item từ dữ liệu database (có id sẵn).
     */
    public static Item create(String id, String name, String description,
                              double startingPrice, String sellerId,
                              ItemType type, Map<String, String> extraProps) {
        return switch (type) {
            case ELECTRONICS -> new Electronics(
                    id, name, description, startingPrice, sellerId,
                    get(extraProps, "brand", "Unknown"),
                    get(extraProps, "modelNumber", "N/A"),
                    parseInt(get(extraProps, "warrantyMonths", "12"))
            );
            case ART -> new Art(
                    id, name, description, startingPrice, sellerId,
                    get(extraProps, "artist", "Unknown"),
                    parseInt(get(extraProps, "yearCreated", "2000")),
                    get(extraProps, "medium", "Mixed media")
            );
            case VEHICLE -> new Vehicle(
                    id, name, description, startingPrice, sellerId,
                    get(extraProps, "make", "Unknown"),
                    get(extraProps, "model", "Unknown"),
                    parseInt(get(extraProps, "year", "2000")),
                    parseInt(get(extraProps, "mileage", "0"))
            );
        };
    }

    private static String get(Map<String, String> map, String key, String defaultVal) {
        if (map == null) return defaultVal;
        return map.getOrDefault(key, defaultVal);
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return 0; }
    }
}

