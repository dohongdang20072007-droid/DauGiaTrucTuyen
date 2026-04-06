package model_item;

public class Vehicle extends Items {
    private String model;

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Vehicle(String id, String name, double price, String model) {
        super(id, name, price); // Gọi Constructor của lớp cha (Items)
        this.model=model;}

    @Override
    public void printInfo() {
        printBaseInfo();
        System.out.println("Model: " + model);
    }
}
