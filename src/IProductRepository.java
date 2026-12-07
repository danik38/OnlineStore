
import java.util.List;

public interface IProductRepository {

    void addProduct(String name, String category, double price, int stock);

    List<Product> getAllProducts();

    void updateProduct(int id, double price, int stock);

    void deleteProduct(int id);
}
