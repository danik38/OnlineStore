import java.util.ArrayList;
import java.util.List;

// Корзина покупателя
public class Cart {
    private List<CartItem> items = new ArrayList<>();

    public void addProduct(Product product, int quantity) throws AppException {
        if (quantity < 1) {
            throw new AppException("Quantity must be at least 1.");
        }
        CartItem existing = findItem(product.getId());
        int totalQuantity = quantity;
        if (existing != null) {
            totalQuantity += existing.getQuantity();
        }
        if (totalQuantity > product.getStock()) {
            throw new AppException("Not enough '" + product.getName() + "' in stock. Available: "
                    + product.getStock());
        }
        if (existing != null) {
            existing.setQuantity(totalQuantity);
        } else {
            items.add(new CartItem(product, quantity));
        }
    }

    public void removeProduct(int productId) throws AppException {
        CartItem item = findItem(productId);
        if (item == null) {
            throw new AppException("There is no such product in your cart.");
        }
        items.remove(item);
    }

    public double getTotal() {
        double total = 0;
        for (CartItem item : items) {
            total += item.getSum();
        }
        return Math.round(total * 100) / 100.0;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void clear() {
        items.clear();
    }

    private CartItem findItem(int productId) {
        for (CartItem item : items) {
            if (item.getProduct().getId() == productId) {
                return item;
            }
        }
        return null;
    }
}
