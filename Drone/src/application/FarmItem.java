package application;

public interface FarmItem {
	void add(FarmItem item);
	void remove(FarmItem item);
	double getPrice();
	void setPrice(double price);
	String getName();
	void setName(String name);
	
	double getX();
	void setX(double x);
	
	double getY();
	void setY(double y);
	
	double getLength();
	void setLength(double length);
	
	double getWidth();
	void setWidth(double width);
	
	double getHeighty();
	void setHeight(double height);
	
}
