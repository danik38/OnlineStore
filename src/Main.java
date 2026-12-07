
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        AuthService authService = new AuthService();
        ProductService productService = new ProductService();

        productService.loadProducts();

        OrderService orderService = new OrderService(productService);

        authService.addAdmin("admin", "admin123", "Store Admin");

        Thread inventoryThread =
                new Thread(new InventoryCheckTask(productService));

        inventoryThread.start();

        if (args.length > 0 && args[0].equalsIgnoreCase("console")) {

            ConsoleMenu menu =
                    new ConsoleMenu(authService, productService, orderService);

            menu.start();

        } else {

            SwingUtilities.invokeLater(() -> {
                LoginGUI gui = new LoginGUI(
                        authService, productService, orderService
                );

                gui.setVisible(true);
            });
        }
    }
}
