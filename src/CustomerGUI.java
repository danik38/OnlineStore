
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CustomerGUI extends JFrame {

    private final ProductService productService;
    private final OrderService orderService;
    private final Customer customer;
    private final Runnable logoutAction;

    private JTable productTable, cartTable, orderTable;
    private DefaultTableModel productModel, cartModel, orderModel;
    private JLabel totalLabel;

    private final Color background = new Color(25, 27, 35);
    private final Color panelColor = new Color(35, 38, 48);
    private final Color accent = new Color(75, 125, 255);
    private final Color textColor = new Color(235, 238, 245);

    public CustomerGUI(ProductService productService, OrderService orderService,
                       Customer customer, Runnable logoutAction) {

        this.productService = productService;
        this.orderService = orderService;
        this.customer = customer;
        this.logoutAction = logoutAction;

        setTitle("Online Store - Customer");
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        try {
            orderService.loadCustomerOrders(customer);
        } catch (AppException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(background);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(panelColor);
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("ONLINE STORE  |  " + customer.getFullName());
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(textColor);

        JButton logoutButton = createButton("Logout", new Color(190, 65, 75));
        logoutButton.addActionListener(e -> {
            dispose();
            logoutAction.run();
        });

        header.add(title, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        JTabbedPane tabs = createTabs();
        tabs.addTab("Products", createProductsPanel());
        tabs.addTab("My Cart", createCartPanel());
        tabs.addTab("My Orders", createOrdersPanel());

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(tabs, BorderLayout.CENTER);
        add(mainPanel);

        refreshProducts();
        refreshCart();
        refreshOrders();
    }

    private JTabbedPane createTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 14));
        tabs.setBackground(panelColor);
        tabs.setForeground(Color.WHITE);
        tabs.setOpaque(true);
        tabs.setFocusable(false);

        tabs.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {

            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement,
                                              int tabIndex, int x, int y, int w, int h, boolean isSelected) {

                g.setColor(isSelected
                        ? new Color(65, 72, 90)
                        : new Color(35, 38, 48));

                g.fillRect(x, y, w, h);
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement,
                                          int tabIndex, int x, int y, int w, int h, boolean isSelected) {

                g.setColor(new Color(55, 59, 72));
                g.drawRect(x, y, w, h);
            }

            @Override
            protected void paintText(Graphics g, int tabPlacement,
                                     Font font, FontMetrics metrics, int tabIndex,
                                     String title, Rectangle textRect, boolean isSelected) {

                g.setFont(font);
                g.setColor(Color.WHITE);
                g.drawString(title, textRect.x, textRect.y + metrics.getAscent());
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
                // Не перекрашиваем содержимое вкладок.
            }
        });

        return tabs;
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setForeground(textColor);
        table.setBackground(panelColor);
        table.setSelectionBackground(accent);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(55, 59, 72));
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(48, 53, 67));
        table.getTableHeader().setForeground(textColor);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
    }

    private JPanel createProductsPanel() {
        JPanel panel = createPanel();
        productModel = new DefaultTableModel(
                new Object[]{"ID", "Name", "Category", "Price (KZT)", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(productModel);
        styleTable(productTable);

        JButton refreshButton = createButton("Refresh", accent);
        JButton addButton = createButton("Add to Cart", new Color(45, 145, 100));

        refreshButton.addActionListener(e -> {
            productService.loadProducts();
            refreshProducts();
        });
        addButton.addActionListener(e -> addToCart());

        JPanel buttons = createButtonPanel(refreshButton, addButton);

        panel.add(createTitle("AVAILABLE PRODUCTS"), BorderLayout.NORTH);
        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createCartPanel() {
        JPanel panel = createPanel();
        cartModel = new DefaultTableModel(
                new Object[]{"Product", "Quantity", "Sum (KZT)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        cartTable = new JTable(cartModel);
        styleTable(cartTable);

        totalLabel = new JLabel("Total: 0 KZT");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setForeground(textColor);

        JButton removeButton = createButton("Remove", new Color(190, 65, 75));
        JButton checkoutButton = createButton("Checkout", new Color(45, 145, 100));

        removeButton.addActionListener(e -> removeFromCart());
        checkoutButton.addActionListener(e -> checkout());

        JPanel bottom = createButtonPanel(totalLabel, removeButton, checkoutButton);

        panel.add(createTitle("SHOPPING CART"), BorderLayout.NORTH);
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createOrdersPanel() {
        JPanel panel = createPanel();
        orderModel = new DefaultTableModel(
                new Object[]{"Order ID", "Order Information", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        orderTable = new JTable(orderModel);
        styleTable(orderTable);

        JButton refreshButton = createButton("Refresh", accent);
        JButton payButton = createButton("Pay Order", new Color(45, 145, 100));
        JButton cancelButton = createButton("Cancel Order", new Color(190, 65, 75));

        refreshButton.addActionListener(e -> refreshOrders());
        payButton.addActionListener(e -> payOrder());
        cancelButton.addActionListener(e -> cancelOrder());

        JPanel buttons = createButtonPanel(refreshButton, payButton, cancelButton);

        panel.add(createTitle("MY ORDERS"), BorderLayout.NORTH);
        panel.add(new JScrollPane(orderTable), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(background);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
        return panel;
    }

    private JLabel createTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 20));
        label.setForeground(textColor);
        return label;
    }

    private JPanel createButtonPanel(Component... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        panel.setBackground(background);
        for (Component component : components) {
            panel.add(component);
        }
        return panel;
    }

    private void refreshProducts() {
        productModel.setRowCount(0);
        for (Product product : productService.getAllProducts()) {
            productModel.addRow(new Object[]{
                    product.getId(), product.getName(), product.getCategory(),
                    product.getFinalPrice(), product.getStock()
            });
        }
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        for (CartItem item : customer.getCart().getItems()) {
            cartModel.addRow(new Object[]{
                    item.getProduct().getName(), item.getQuantity(), item.getSum()
            });
        }
        totalLabel.setText("Total: " + customer.getCart().getTotal() + " KZT");
    }

    private void refreshOrders() {
        try {
            orderService.loadCustomerOrders(customer);
        } catch (AppException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        orderModel.setRowCount(0);
        for (Order order : customer.getOrders()) {
            orderModel.addRow(new Object[]{
                    order.getId(),
                    "Order #" + order.getId() + " | " + order.getTotalCost() + " KZT",
                    order.getStatus()
            });
        }
    }

    private void addToCart() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first.");
            return;
        }

        int id = (int) productModel.getValueAt(row, 0);
        try {
            Product product = productService.findById(id);
            String input = JOptionPane.showInputDialog(this, "Enter quantity:", "1");
            if (input == null) return;

            int quantity = Integer.parseInt(input);
            customer.getCart().addProduct(product, quantity);
            refreshCart();
            JOptionPane.showMessageDialog(this, "Product added to cart.");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid quantity.");
        } catch (AppException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product in the cart.");
            return;
        }

        try {
            String productName = (String) cartModel.getValueAt(row, 0);
            for (CartItem item : customer.getCart().getItems()) {
                if (item.getProduct().getName().equals(productName)) {
                    customer.getCart().removeProduct(item.getProduct().getId());
                    break;
                }
            }
            refreshCart();
        } catch (AppException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void checkout() {
        try {
            Order order = orderService.placeOrder(customer);

            for (CartItem item : order.getItems()) {
                productService.updateProduct(
                        item.getProduct().getId(),
                        item.getProduct().getPrice(),
                        item.getProduct().getStock()
                );
            }

            refreshProducts();
            refreshCart();
            refreshOrders();

            JOptionPane.showMessageDialog(this,
                    "Order #" + order.getId() + " created successfully!\n" +
                            "Total: " + order.getTotalCost() + " KZT");

        } catch (AppException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void payOrder() {
        int row = orderTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an order first.");
            return;
        }

        int orderId = (int) orderModel.getValueAt(row, 0);
        String[] methods = {"Card", "Cash", "Online"};

        String method = (String) JOptionPane.showInputDialog(
                this, "Choose payment method:", "Payment",
                JOptionPane.QUESTION_MESSAGE, null, methods, methods[0]);

        if (method == null) return;

        try {
            orderService.payOrder(customer, orderId, method);
            refreshOrders();
            JOptionPane.showMessageDialog(this, "Payment completed successfully!");
        } catch (AppException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void cancelOrder() {
        int row = orderTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an order first.");
            return;
        }

        int orderId = (int) orderModel.getValueAt(row, 0);

        try {
            Order selectedOrder = null;
            for (Order order : customer.getOrders()) {
                if (order.getId() == orderId) {
                    selectedOrder = order;
                    break;
                }
            }

            orderService.cancelOrder(customer, orderId);

            if (selectedOrder != null) {
                for (CartItem item : selectedOrder.getItems()) {
                    productService.updateProduct(
                            item.getProduct().getId(),
                            item.getProduct().getPrice(),
                            item.getProduct().getStock()
                    );
                }
            }

            refreshProducts();
            refreshOrders();
            JOptionPane.showMessageDialog(this, "Order cancelled.");

        } catch (AppException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
