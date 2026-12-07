import java.util.List;


public class TestProducts {

    public static void main(String[] args) {

        ProductRepository repository = new ProductRepository();

        List<Product> products = repository.getAllProducts();

        for (Product product : products) {
            System.out.println(product);
        }
    }
}
