package entity;

public abstract class Entity {
    private String id; // ID chung cho toàn bộ hệ thống

    public Entity(String id) {
        this.id = id;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
}