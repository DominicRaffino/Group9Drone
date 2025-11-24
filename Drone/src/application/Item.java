package application;

public class Item implements FarmItem {

    private String name;
    private double price;
    private double x;
    private double y;
    private double length;
    private double width;
    private double height;
    private String type;
    
    public Item(String name, double price, double x, double y, double length, double width, double height, String type) {
        this.name = name;
        this.price = price;
        this.x = x;
        this.y = y;
        this.length = length;
        this.width = width;
        this.height = height;
        this.type = type;

    }
    
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return getName();
    }

    @Override
    public void add(FarmItem item) {
        // not used for Item
    }

    @Override
    public void remove(FarmItem item) {
        // not used for Item
    }

    @Override
    public double getPrice() {
        return price;
    }

    @Override
    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public double getX() {
        return x;
    }

    @Override
    public void setX(double x) {
        this.x = x;
    }

    @Override
    public double getY() {
        return y;
    }

    @Override
    public void setY(double y) {
        this.y = y;
    }

    @Override
    public double getLength() {
        return length;
    }

    @Override
    public void setLength(double length) {
        this.length = length;
    }

    @Override
    public double getWidth() {
        return width;
    }

    @Override
    public void setWidth(double width) {
        this.width = width;
    }

    @Override
    public double getHeighty() {
        return height;
    }

    @Override
    public void setHeight(double height) {
        this.height = height;
    }
}
