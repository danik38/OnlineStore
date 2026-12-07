
import java.util.List;


// Фоновая задача для проверки остатков товаров
public class InventoryCheckTask implements Runnable {

    private final ProductService productService;

    public InventoryCheckTask(ProductService productService) {
        this.productService = productService;
    }

    @Override
    public void run() {
        System.out.println("\n[Background] Checking product stock...");

        List<Product> products = productService.getAllProducts();

        int lowStockCount = 0;

        for (Product product : products) {
            if (product.getStock() < 5) {
                lowStockCount++;

                System.out.println(
                        "[Background] Low stock: "
                                + product.getName()
                                + " | Remaining: "
                                + product.getStock()
                );
            }
        }

        System.out.println(
                "[Background] Check completed. Low stock products: "
                        + lowStockCount
        );
    }
}
