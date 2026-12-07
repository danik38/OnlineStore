
public class ProductFactory {

    
    public static Product createProduct(
            int id,
            String name,
            String category,
            double price,
            int stock
    ) {
        if (category.equalsIgnoreCase("Electronics")) {
            return new Electronics(id, name, price, stock);
        }

        if (category.equalsIgnoreCase("Clothing")) {
            return new Clothing(id, name, price, stock);
        }

        throw new IllegalArgumentException(
                "Unknown product category: " + category
        );
    }
}
