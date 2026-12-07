
import java.util.List;
import java.util.Scanner;

// Консольный интерфейс
public class ConsoleMenu {

    private Scanner scanner = new Scanner(System.in);
    private AuthService authService;
    private ProductService productService;
    private OrderService orderService;

    public ConsoleMenu(AuthService authService,
                       ProductService productService,
                       OrderService orderService) {
        this.authService = authService;
        this.productService = productService;
        this.orderService = orderService;
    }

    public void start() {
        boolean running = true;

        while (running) {
            System.out.println("\n=== ONLINE STORE ===");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("0. Exit");

            try {
                int choice = readInt("Choose: ");

                if (choice == 1) {
                    register();
                } else if (choice == 2) {
                    User user = login();

                    if (user instanceof Customer) {
                        customerMenu((Customer) user);
                    } else if (user instanceof Admin) {
                        adminMenu((Admin) user);
                    }

                } else if (choice == 0) {
                    running = false;
                } else {
                    throw new AppException("Unknown menu item.");
                }

            } catch (AppException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        System.out.println("Goodbye!");
    }

    private void register() throws AppException {
        String login = readText("Login: ");
        String password = readText("Password: ");
        String fullName = readText("Full name: ");
        String phone = readText("Phone: ");
        String address = readText("Delivery address: ");

        authService.register(login, password, fullName, phone, address);

        System.out.println("Registration successful. You can login now.");
    }

    private User login() throws AppException {
        String login = readText("Login: ");
        String password = readText("Password: ");

        User user = authService.login(login, password);

        System.out.println("Welcome, " + user.getFullName()
                + "! Role: " + user.getRole());

        return user;
    }

    // CUSTOMER MENU
    private void customerMenu(Customer customer) {
        boolean active = true;

        while (active) {
            System.out.println("\n--- Customer menu ---");
            System.out.println("1. Show products");
            System.out.println("2. Add product to cart");
            System.out.println("3. Show cart");
            System.out.println("4. Remove product from cart");
            System.out.println("5. Place order");
            System.out.println("6. Pay for order");
            System.out.println("7. Cancel order");
            System.out.println("8. My orders");
            System.out.println("9. My payments");
            System.out.println("10. Logout");

            try {
                int choice = readInt("Choose: ");

                switch (choice) {
                    case 1:
                        productService.loadProducts();
                        printProducts(productService.getAllProducts());
                        break;

                    case 2:
                        addToCart(customer);
                        break;

                    case 3:
                        printCart(customer.getCart());
                        break;

                    case 4:
                        int productId = readInt("Product id: ");
                        customer.getCart().removeProduct(productId);
                        System.out.println("Product removed from cart.");
                        break;

                    case 5:
                        Order order = orderService.placeOrder(customer);
                        System.out.println("Order created:\n" + order);
                        System.out.println("Please pay for it using menu item 6.");
                        break;

                    case 6:
                        payOrder(customer);
                        break;

                    case 7:
                        int cancelId = readInt("Order id: ");
                        orderService.cancelOrder(customer, cancelId);
                        System.out.println("Order cancelled.");
                        break;

                    case 8:
                        printOrders(customer.getOrders());
                        break;

                    case 9:
                        printPayments(orderService.getCustomerPayments(customer));
                        break;

                    case 10:
                        active = false;
                        break;

                    default:
                        throw new AppException("Unknown menu item.");
                }

            } catch (AppException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ADMIN MENU
    private void adminMenu(Admin admin) {
        boolean active = true;

        while (active) {
            System.out.println("\n--- Admin menu ---");
            System.out.println("1. Show products");
            System.out.println("2. Add product");
            System.out.println("3. Update product");
            System.out.println("4. Delete product");
            System.out.println("5. Show all orders");
            System.out.println("6. Ship order");
            System.out.println("7. Logout");

            try {
                int choice = readInt("Choose: ");

                switch (choice) {
                    case 1:
                        productService.loadProducts();
                        printProducts(productService.getAllProducts());
                        break;

                    case 2:
                        addProduct();
                        break;

                    case 3:
                        updateProduct();
                        break;

                    case 4:
                        deleteProduct();
                        break;

                    case 5:
                        printOrders(orderService.getAllOrders());
                        break;

                    case 6:
                        int orderId = readInt("Order id: ");
                        orderService.shipOrder(orderId);
                        System.out.println("Order shipped.");
                        break;

                    case 7:
                        active = false;
                        break;

                    default:
                        throw new AppException("Unknown menu item.");
                }

            } catch (AppException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ADD PRODUCT
    private void addProduct() throws AppException {
        int type = readInt("Category (1 - Electronics, 2 - Clothing): ");
        String name = readText("Name: ");
        int price = readInt("Price: ");
        int stock = readInt("Quantity in stock: ");

        if (name.isEmpty() || price < 1 || stock < 0) {
            throw new AppException("Wrong product data.");
        }

        int id = productService.generateId();

        if (type == 1) {
            productService.addProduct(
                    new Electronics(id, name, price, stock)
            );
        } else if (type == 2) {
            productService.addProduct(
                    new Clothing(id, name, price, stock)
            );
        } else {
            throw new AppException("Unknown category.");
        }

        System.out.println("Product added.");
    }

    // UPDATE PRODUCT
    private void updateProduct() throws AppException {
        productService.loadProducts();
        printProducts(productService.getAllProducts());

        int id = readInt("Product id: ");
        int price = readInt("New price: ");
        int stock = readInt("New quantity: ");

        if (price < 1 || stock < 0) {
            throw new AppException("Wrong product data.");
        }

        productService.updateProduct(id, price, stock);

        System.out.println("Product updated successfully!");
    }

    // DELETE PRODUCT
    private void deleteProduct() throws AppException {
        productService.loadProducts();
        printProducts(productService.getAllProducts());

        int id = readInt("Product id: ");

        productService.deleteProduct(id);

        System.out.println("Product deleted successfully!");
    }

    private void addToCart(Customer customer) throws AppException {
        productService.loadProducts();
        printProducts(productService.getAllProducts());

        int productId = readInt("Product id: ");
        int quantity = readInt("Quantity: ");

        Product product = productService.findById(productId);
        customer.getCart().addProduct(product, quantity);

        System.out.println("Added to cart.");
    }

    private void payOrder(Customer customer) throws AppException {
        int orderId = readInt("Order id: ");
        int methodChoice = readInt(
                "Payment method (1 - card, 2 - cash on delivery): "
        );

        String method;

        if (methodChoice == 1) {
            method = "CARD";
        } else if (methodChoice == 2) {
            method = "CASH";
        } else {
            throw new AppException("Unknown payment method.");
        }

        Payment payment = orderService.payOrder(customer, orderId, method);
        System.out.println("Paid successfully: " + payment);
    }

    private void printProducts(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No products to show.");
            return;
        }

        for (Product product : products) {
            System.out.println(product);
        }
    }

    private void printCart(Cart cart) {
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }

        for (CartItem item : cart.getItems()) {
            System.out.println("#" + item.getProduct().getId() + " " + item);
        }

        System.out.println("Total: " + cart.getTotal() + " KZT");
    }

    private void printOrders(List<Order> orders) {
        if (orders.isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }

        for (Order order : orders) {
            System.out.println(order);
        }
    }

    private void printPayments(List<Payment> payments) {
        if (payments.isEmpty()) {
            System.out.println("No payments yet.");
            return;
        }

        for (Payment payment : payments) {
            System.out.println(payment);
        }
    }

    private String readText(String text) {
        System.out.print(text);
        return scanner.nextLine().trim();
    }

    private int readInt(String text) throws AppException {
        String line = readText(text);

        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            throw new AppException("Please enter a number.");
        }
    }
}
