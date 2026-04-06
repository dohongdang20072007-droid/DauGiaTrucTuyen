package model_item;

public class ItemFactory {
    public static Items createItem(ItemType type,
                                   String id,
                                   String name,
                                   double price,
                                   String extra){
        if (id == null || name == null || price < 0) {
            throw new IllegalArgumentException("Invalid type");
        }
        return switch (type){
            case ELECTRONICS->new Electronics(id, name, price, extra);

            case ART ->new Art(id, name, price, extra);

            case VEHICLE->new Vehicle(id, name, price, extra);
            default -> throw new IllegalArgumentException("Product type not supported: " + type);




        };
    }
}
