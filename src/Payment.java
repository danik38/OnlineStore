import java.time.LocalDateTime;

// Оплата заказа
public class Payment {
    private int id;
    private int orderId;
    private double amount;
    private String method;
    private LocalDateTime paymentDate;

    public Payment(int id, int orderId, double amount, String method) {
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.method = method;
        this.paymentDate = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public int getOrderId() {
        return orderId;
    }

    public double getAmount() {
        return amount;
    }

    public String getMethod() {
        return method;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    @Override
    public String toString() {
        return "Payment #" + id + " | order #" + orderId + " | " + amount + " KZT | "
                + method + " | " + paymentDate.toString().substring(0, 16).replace("T", " ");
    }
}
