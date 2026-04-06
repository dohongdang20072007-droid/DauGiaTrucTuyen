package model_item;

public class Electronics extends Items {
    private String brand;

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public Electronics(String id, String name, double price, String brand) {
        super(id, name, price);
        this.brand = brand;}

    @Override
    public void printInfo(){
        printBaseInfo();
        System.out.println("Brand: "+brand);
    }
}
