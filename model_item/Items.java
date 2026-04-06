package model_item;
public abstract class Items {
    protected String name;
    protected String id;
    protected double startingPrice;

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getStartingPrice() {
        return startingPrice;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setStartingPrice(double startingPrice) {
        if (startingPrice < 0) {
            throw new IllegalArgumentException("The starting price must not be negative!");
        }
        this.startingPrice = startingPrice;    }

    public Items(String id, String name, double startingPrice) {
        this.id = id;
        this.name = name;
        this.startingPrice = startingPrice;}

    public void printBaseInfo() {
        System.out.println("Id: " + id);
        System.out.println("Name: " + name);
        System.out.println("StartingPrice: " + startingPrice);
    }

    public abstract void printInfo();
}

