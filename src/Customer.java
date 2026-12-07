import java.util.ArrayList;
import java.util.List;

// Покупатель интернет-магазина (наследник User)
public class Customer extends User {
    private String phone;
    private String address;
    // Композиция: корзина создаётся вместе с покупателем и без него не существует
    private Cart cart = new Cart();
    // Ассоциация: покупатель связан со своими заказами
    private List<Order> orders = new ArrayList<>();

    public Customer(int id, String login, String password, String fullName, String phone, String address) {
        super(id, login, password, fullName);
        this.phone = phone;
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Cart getCart() {
        return cart;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void addOrder(Order order) {
        orders.add(order);
    }

    @Override
    public String getRole() {
        return "Customer";
    }
}
