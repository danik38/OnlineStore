// Одежда: действует сезонная скидка 10%

public class Clothing extends Product {

    public Clothing(int id, String name, double price, int stock) {
        super(id, name, price, stock);
    }

    @Override
    public double getFinalPrice() {
        return Math.round(getPrice() * 0.9 * 100) / 100.0;
    }

    @Override
    public String getCategory() {
        return "Clothing";
    }
}
