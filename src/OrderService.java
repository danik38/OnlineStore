
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderService {

    private final List<Order> orders = new ArrayList<>();
    private final ProductService productService;
    private int nextPaymentId = 1;

    public OrderService(ProductService productService) {
        this.productService = productService;
        loadAllOrders();
    }

    // Создание заказа и сохранение в MySQL
    public Order placeOrder(Customer customer) throws AppException {

        Cart cart = customer.getCart();

        if (cart.isEmpty()) {
            throw new AppException("Your cart is empty.");
        }

        for (CartItem item : cart.getItems()) {
            if (item.getQuantity() > item.getProduct().getStock()) {
                throw new AppException("Not enough '" +
                        item.getProduct().getName() + "' in stock.");
            }
        }

        String sql = "INSERT INTO orders " +
                "(customer_id, total_cost, order_date, status) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new AppException("Database connection failed.");
            }

            connection.setAutoCommit(false);

            try {
                int orderId;

                try (PreparedStatement statement =
                             connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                    statement.setInt(1, customer.getId());
                    statement.setDouble(2, cart.getTotal());
                    statement.setDate(3, Date.valueOf(java.time.LocalDate.now()));
                    statement.setString(4, Order.NEW);

                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Could not get order ID.");
                        }
                        orderId = keys.getInt(1);
                    }
                }

                String itemSql = "INSERT INTO order_items " +
                        "(order_id, product_id, product_name, quantity, price) " +
                        "VALUES (?, ?, ?, ?, ?)";

                try (PreparedStatement statement = connection.prepareStatement(itemSql)) {

                    for (CartItem item : cart.getItems()) {
                        statement.setInt(1, orderId);
                        statement.setInt(2, item.getProduct().getId());
                        statement.setString(3, item.getProduct().getName());
                        statement.setInt(4, item.getQuantity());
                        statement.setDouble(5, item.getProduct().getFinalPrice());
                        statement.addBatch();
                    }

                    statement.executeBatch();
                }

                connection.commit();

                for (CartItem item : cart.getItems()) {
                    item.getProduct().decreaseStock(item.getQuantity());
                }

                Order order = new Order(
                        orderId, customer, cart.getItems(), cart.getTotal()
                );

                orders.add(order);
                customer.addOrder(order);
                cart.clear();

                return order;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new AppException("Order saving error: " + e.getMessage());
        }
    }

    // Загрузка заказов конкретного клиента
    public void loadCustomerOrders(Customer customer) throws AppException {

        customer.getOrders().clear();

        String sql = "SELECT * FROM orders WHERE customer_id = ? ORDER BY id DESC";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new AppException("Database connection failed.");
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, customer.getId());

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {
                        Order order = buildOrder(connection, result, customer);

                        customer.addOrder(order);
                        addOrderIfMissing(order);
                    }
                }
            }

        } catch (SQLException e) {
            throw new AppException("Order loading error: " + e.getMessage());
        }
    }

    // Загрузка всех заказов для администратора
    private void loadAllOrders() {

        orders.clear();

        String sql = "SELECT o.*, c.login, c.password, c.full_name, " +
                "c.phone, c.address FROM orders o " +
                "JOIN customers c ON o.customer_id = c.id ORDER BY o.id DESC";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                System.out.println("Database connection failed while loading orders.");
                return;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Customer customer = new Customer(
                            result.getInt("customer_id"),
                            result.getString("login"),
                            result.getString("password"),
                            result.getString("full_name"),
                            result.getString("phone"),
                            result.getString("address")
                    );

                    Order order = buildOrder(connection, result, customer);

                    customer.addOrder(order);
                    orders.add(order);
                }
            }

        } catch (Exception e) {
            System.out.println("Could not load orders: " + e.getMessage());
        }
    }

    // Восстановление заказа и его товаров
    private Order buildOrder(Connection connection, ResultSet result,
                             Customer customer) throws SQLException, AppException {

        int orderId = result.getInt("id");

        List<CartItem> items = new ArrayList<>();

        String itemSql = "SELECT * FROM order_items WHERE order_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(itemSql)) {

            statement.setInt(1, orderId);

            try (ResultSet itemResult = statement.executeQuery()) {

                while (itemResult.next()) {

                    int productId = itemResult.getInt("product_id");
                    int quantity = itemResult.getInt("quantity");

                    Product product = productService.findById(productId);

                    items.add(new CartItem(product, quantity));
                }
            }
        }

        Order order = new Order(
                orderId,
                customer,
                items,
                result.getDouble("total_cost")
        );

        order.setStatus(result.getString("status"));

        loadPayment(connection, order);

        return order;
    }

    // Загрузка оплаты
    private void loadPayment(Connection connection, Order order) throws SQLException {

        String sql = "SELECT * FROM payments WHERE order_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, order.getId());

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    Payment payment = new Payment(
                            result.getInt("id"),
                            order.getId(),
                            result.getDouble("amount"),
                            result.getString("method")
                    );

                    order.setPayment(payment);
                    nextPaymentId = Math.max(nextPaymentId, payment.getId() + 1);
                }
            }
        }
    }

    // Оплата заказа
    public Payment payOrder(Customer customer, int orderId, String method)
            throws AppException {

        Order order = findCustomerOrder(customer, orderId);

        if (!order.getStatus().equals(Order.NEW)) {
            throw new AppException("Only orders with status NEW can be paid.");
        }

        String sql = "INSERT INTO payments (order_id, amount, method) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new AppException("Database connection failed.");
            }

            connection.setAutoCommit(false);

            try {
                int paymentId;

                try (PreparedStatement statement =
                             connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                    statement.setInt(1, orderId);
                    statement.setDouble(2, order.getTotalCost());
                    statement.setString(3, method);
                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        keys.next();
                        paymentId = keys.getInt(1);
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE orders SET status = ? WHERE id = ?")) {

                    statement.setString(1, Order.PAID);
                    statement.setInt(2, orderId);
                    statement.executeUpdate();
                }

                connection.commit();

                Payment payment = new Payment(
                        paymentId, orderId, order.getTotalCost(), method
                );

                order.setPayment(payment);
                order.setStatus(Order.PAID);

                return payment;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new AppException("Payment error: " + e.getMessage());
        }
    }

    // Отмена заказа
    public void cancelOrder(Customer customer, int orderId) throws AppException {

        Order order = findCustomerOrder(customer, orderId);

        if (!order.getStatus().equals(Order.NEW)) {
            throw new AppException("Only unpaid orders can be cancelled.");
        }

        updateStatus(orderId, Order.CANCELLED);
        order.setStatus(Order.CANCELLED);

        for (CartItem item : order.getItems()) {
            item.getProduct().increaseStock(item.getQuantity());
        }
    }

    // Отправка заказа
    public void shipOrder(int orderId) throws AppException {

        Order order = null;

        for (Order current : orders) {
            if (current.getId() == orderId) {
                order = current;
                break;
            }
        }

        if (order == null) {
            throw new AppException("Order with id " + orderId + " not found.");
        }

        if (!order.getStatus().equals(Order.PAID)) {
            throw new AppException("Only paid orders can be shipped.");
        }

        updateStatus(orderId, Order.SHIPPED);
        order.setStatus(Order.SHIPPED);
    }

    private void updateStatus(int orderId, String status) throws AppException {

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new AppException("Database connection failed.");
            }

            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE orders SET status = ? WHERE id = ?")) {

                statement.setString(1, status);
                statement.setInt(2, orderId);
                statement.executeUpdate();
            }

        } catch (SQLException e) {
            throw new AppException("Status update error: " + e.getMessage());
        }
    }

    // Получение всех заказов для админки
    public List<Order> getAllOrders() {
        loadAllOrders();
        return orders;
    }

    public List<Payment> getCustomerPayments(Customer customer) {

        List<Payment> payments = new ArrayList<>();

        for (Order order : customer.getOrders()) {
            if (order.getPayment() != null) {
                payments.add(order.getPayment());
            }
        }

        return payments;
    }

    private Order findCustomerOrder(Customer customer, int orderId)
            throws AppException {

        for (Order order : customer.getOrders()) {
            if (order.getId() == orderId) {
                return order;
            }
        }

        throw new AppException("You have no order with id " + orderId + ".");
    }

    private void addOrderIfMissing(Order order) {

        for (Order existing : orders) {
            if (existing.getId() == order.getId()) {
                return;
            }
        }

        orders.add(order);
    }
}
