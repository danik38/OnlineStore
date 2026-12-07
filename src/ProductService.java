
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class ProductService {

    private List<Product> products = new ArrayList<>();
    private Map<Integer, Product> productMap = new HashMap<>();
    private Set<String> categories = new HashSet<>();

    private final IProductRepository productRepository;

    private int nextId = 1;

    public ProductService() {
        this(new ProductRepository());
    }

    public ProductService(IProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void loadProducts() {
        products = productRepository.getAllProducts();

        productMap.clear();
        categories.clear();

        for (Product product : products) {
            productMap.put(product.getId(), product);
            categories.add(product.getCategory());

            if (product.getId() >= nextId) {
                nextId = product.getId() + 1;
            }
        }
    }

    public void addProduct(Product product) {
        productRepository.addProduct(
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getStock()
        );

        loadProducts();
    }

    public int generateId() {
        return nextId++;
    }

    public List<Product> getAllProducts() {
        return products;
    }

    public Product findById(int id) throws AppException {
        Product product = productMap.get(id);

        if (product == null) {
            throw new AppException("Product with id " + id + " not found.");
        }

        return product;
    }

    public Set<String> getCategories() {
        return categories;
    }

    public void updateProduct(int id, double price, int stock)
            throws AppException {

        findById(id);
        productRepository.updateProduct(id, price, stock);
        loadProducts();
    }

    public void deleteProduct(int id) throws AppException {
        findById(id);
        productRepository.deleteProduct(id);
        loadProducts();
    }
}
