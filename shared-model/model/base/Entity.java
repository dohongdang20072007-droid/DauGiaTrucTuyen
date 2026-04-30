package model.base;

public abstract class Entity implements Identifiable {
    protected int id;

    @Override
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}