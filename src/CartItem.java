// Позиция в корзине или заказе: товар и количество
public class CartItem {
    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getSum() {
        return product.getFinalPrice() * quantity; // полиморфизм: цена зависит от вида товара
    }

    @Override
    public String toString() {
        return product.getName() + " x" + quantity + " = " + getSum() + " KZT";
    }
}
