// Абстрактный класс товара (основная сущность)
public abstract class Product {
    private int id;
    private String name;
    private double price;
    private int stock;

    
    public Product(int id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void decreaseStock(int quantity) throws AppException {
        if (quantity > stock) {
            throw new AppException("Not enough '" + name + "' in stock. Available: " + stock);
        }
        stock -= quantity;
    }

    public void increaseStock(int quantity) {
        stock += quantity;
    }

    // Абстрактные методы: итоговая цена зависит от категории товара
    public abstract double getFinalPrice();

    public abstract String getCategory();

    @Override
    public String toString() {
        return "#" + id + " [" + getCategory() + "] " + name + " - " + getFinalPrice()
                + " KZT - in stock: " + stock;
    }
}
