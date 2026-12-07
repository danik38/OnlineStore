// Электроника: к цене добавляется 5% за расширенную гарантию

public class Electronics extends Product {

    public Electronics(int id, String name, double price, int stock) {
        super(id, name, price, stock);
    }

    @Override
    public double getFinalPrice() {
        return Math.round(getPrice() * 1.05 * 100) / 100.0;
    }

    @Override
    public String getCategory() {
        return "Electronics";
    }
}
