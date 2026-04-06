package model_item;

public class Art extends Items {
    private String artist;

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }

    public Art(String id, String name, double price, String artist) {
        super(id, name, price); // Gọi Constructor của lớp cha (Items)
        this.artist=artist;}

    @Override
    public void printInfo() {
        printBaseInfo();
        System.out.println("Art by artist: " + artist);

    }
}

