import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Заказ - основная операция системы
public class Order {
    public static final String NEW = "NEW";             // создан, ждёт оплаты
    public static final String PAID = "PAID";           // оплачен
    public static final String SHIPPED = "SHIPPED";     // отправлен
    public static final String CANCELLED = "CANCELLED"; // отменён

    private int id;
    private Customer customer; // ассоциация с покупателем
    private List<CartItem> items = new ArrayList<>();
    private double totalCost;
    private LocalDate date;
    private String status;
    private Payment payment;

    public Order(int id, Customer customer, List<CartItem> cartItems, double totalCost) {
        this.id = id;
        this.customer = customer;
        // копируем позиции корзины, чтобы очистка корзины не меняла заказ
        for (CartItem item : cartItems) {
            items.add(new CartItem(item.getProduct(), item.getQuantity()));
        }
        this.totalCost = totalCost;
        this.date = LocalDate.now();
        this.status = NEW;
    }

    public int getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder();
        text.append("Order #").append(id).append(" | ").append(date)
                .append(" | ").append(totalCost).append(" KZT | ").append(status);
        for (CartItem item : items) {
            text.append("\n    - ").append(item);
        }
        return text.toString();
    }
}
