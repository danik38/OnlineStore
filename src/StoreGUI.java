
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;


public class StoreGUI extends JFrame {

    private final ProductService productService;
    private final OrderService orderService;
    private final Runnable logoutAction;

    private JTable productTable, orderTable;
    private DefaultTableModel tableModel, orderModel;

    private final Color background = new Color(25, 27, 35);
    private final Color panelColor = new Color(35, 38, 48);
    private final Color accent = new Color(75, 125, 255);
    private final Color textColor = new Color(235, 238, 245);

    public StoreGUI(ProductService productService, OrderService orderService, Runnable logoutAction) {
        this.productService = productService;
        this.orderService = orderService;
        this.logoutAction = logoutAction;

        setTitle("Online Store - Admin Panel");
        setSize(1050, 650);
        setMinimumSize(new Dimension(850, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(background);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(panelColor);
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("ONLINE STORE  |  ADMIN PANEL");
        title.setFont(new Font("Arial", Font.BOLD, 22));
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
        tabs.addTab("Orders", createOrdersPanel());

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(tabs, BorderLayout.CENTER);
        add(mainPanel);

        refreshProducts();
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
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(background);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Name", "Category", "Price (KZT)", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        styleTable(productTable);

        JLabel title = new JLabel("PRODUCT MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(textColor);

        JButton refreshButton = createButton("Refresh", accent);
        JButton addButton = createButton("Add Product", new Color(45, 145, 100));
        JButton updateButton = createButton("Update Product", new Color(190, 135, 45));
        JButton deleteButton = createButton("Delete Product", new Color(190, 65, 75));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        buttons.setBackground(background);
        buttons.add(refreshButton);
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> refreshProducts());
        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());

        return panel;
    }

    private JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(background);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));

        orderModel = new DefaultTableModel(
                new Object[]{"Order ID", "Customer", "Total (KZT)", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        orderTable = new JTable(orderModel);
        styleTable(orderTable);

        JLabel title = new JLabel("CUSTOMER ORDERS");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(textColor);

        JButton refreshButton = createButton("Refresh Orders", accent);
        JButton shipButton = createButton("Ship Order", new Color(45, 145, 100));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        buttons.setBackground(background);
        buttons.add(refreshButton);
        buttons.add(shipButton);

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(orderTable), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> refreshOrders());
        shipButton.addActionListener(e -> shipOrder());

        return panel;
    }

    private void refreshProducts() {
        productService.loadProducts();
        tableModel.setRowCount(0);

        for (Product product : productService.getAllProducts()) {
            tableModel.addRow(new Object[]{
                    product.getId(), product.getName(), product.getCategory(),
                    product.getPrice(), product.getStock()
            });
        }
    }

    private void refreshOrders() {
        orderModel.setRowCount(0);
        for (Order order : orderService.getAllOrders()) {
            orderModel.addRow(new Object[]{
                    order.getId(), order.getCustomer().getFullName(),
                    order.getTotalCost(), order.getStatus()
            });
        }
    }

    private void addProduct() {
        try {
            String name = JOptionPane.showInputDialog(this, "Enter product name:");
            if (name == null || name.trim().isEmpty()) return;

            String[] categories = {"Electronics", "Clothing"};
            String category = (String) JOptionPane.showInputDialog(
                    this, "Select category:", "Product Category",
                    JOptionPane.QUESTION_MESSAGE, null, categories, categories[0]);
            if (category == null) return;

            String priceText = JOptionPane.showInputDialog(this, "Enter price:");
            if (priceText == null) return;
            String stockText = JOptionPane.showInputDialog(this, "Enter stock quantity:");
            if (stockText == null) return;

            double price = Double.parseDouble(priceText);
            int stock = Integer.parseInt(stockText);

            if (price <= 0 || stock < 0) {
                JOptionPane.showMessageDialog(this, "Invalid price or stock!");
                return;
            }

            Product product = ProductFactory.createProduct(0, name.trim(), category, price, stock);
            productService.addProduct(product);
            refreshProducts();
            JOptionPane.showMessageDialog(this, "Product added successfully!");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updateProduct() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first!");
            return;
        }

        try {
            int id = (int) tableModel.getValueAt(row, 0);
            String priceText = JOptionPane.showInputDialog(this, "Enter new price:");
            if (priceText == null) return;
            String stockText = JOptionPane.showInputDialog(this, "Enter new stock:");
            if (stockText == null) return;

            double price = Double.parseDouble(priceText);
            int stock = Integer.parseInt(stockText);

            if (price <= 0 || stock < 0) {
                JOptionPane.showMessageDialog(this, "Invalid price or stock!");
                return;
            }

            productService.updateProduct(id, price, stock);
            refreshProducts();
            JOptionPane.showMessageDialog(this, "Product updated successfully!");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deleteProduct() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first!");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        int answer = JOptionPane.showConfirmDialog(
                this, "Are you sure you want to delete this product?",
                "Delete Product", JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            try {
                productService.deleteProduct(id);
                refreshProducts();
                JOptionPane.showMessageDialog(this, "Product deleted successfully!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    private void shipOrder() {
        int row = orderTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an order first!");
            return;
        }

        int orderId = (int) orderModel.getValueAt(row, 0);
        try {
            orderService.shipOrder(orderId);
            refreshOrders();
            JOptionPane.showMessageDialog(this, "Order shipped successfully!");
        } catch (AppException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
