package com.smartretail.pos.ui;

import com.smartretail.pos.dao.ProductDAO;
import com.smartretail.pos.model.Models.CartItem;
import com.smartretail.pos.model.Models.PaymentMethod;
import com.smartretail.pos.model.Models.Product;
import com.smartretail.pos.model.Models.SaleRequest;
import com.smartretail.pos.model.Models.SaleResult;
import com.smartretail.pos.service.SalesService;
import com.smartretail.pos.service.Session;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class POSPanel extends JPanel {

    private final ProductDAO products = new ProductDAO();
    private final java.util.List<CartItem> cart = new ArrayList<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Product", "Barcode", "Qty", "Unit Price", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField productInput = new JTextField(24);
    private final JTextField quantityInput = new JTextField("1", 6);
    private final JTextField discount = new JTextField("0.00", 8);
    private final JTextField received = new JTextField("0.00", 8);
    private final JComboBox<PaymentMethod> method =
            new JComboBox<>(PaymentMethod.values());
    private final JLabel totals =
            new JLabel("Subtotal: Rs. 0.00 | Total: Rs. 0.00");

    public POSPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));

        // Manual entry and barcode scanner area
        JPanel entryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        entryPanel.add(new JLabel("Product name / barcode:"));
        entryPanel.add(productInput);
        entryPanel.add(new JLabel("Quantity:"));
        entryPanel.add(quantityInput);

        JButton addButton = UI.button("Quick Add");
        JButton manualAddButton = UI.button("Manual Add");
        JButton removeButton = UI.button("Remove");
        JButton clearButton = UI.button("Clear Cart");

        entryPanel.add(addButton);
        entryPanel.add(manualAddButton);
        entryPanel.add(removeButton);
        entryPanel.add(clearButton);
        add(entryPanel, BorderLayout.NORTH);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel paymentFields = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        paymentFields.add(totals);
        paymentFields.add(new JLabel("Discount:"));
        paymentFields.add(discount);
        paymentFields.add(new JLabel("Payment:"));
        paymentFields.add(method);
        paymentFields.add(new JLabel("Received:"));
        paymentFields.add(received);

        JButton checkoutButton = UI.button("Checkout");
        paymentFields.add(checkoutButton);
        add(paymentFields, BorderLayout.SOUTH);

        addButton.addActionListener(event -> addManualItem());
        manualAddButton.addActionListener(event -> openManualProductDialog());

        // Most USB barcode scanners send Enter after the barcode.
        productInput.addActionListener(event -> addManualItem());
        quantityInput.addActionListener(event -> addManualItem());

        removeButton.addActionListener(event -> removeSelectedItem());
        clearButton.addActionListener(event -> clearCart());
        checkoutButton.addActionListener(event -> checkout());
        discount.addActionListener(event -> refreshCart());
    }

    private void openManualProductDialog() {
        java.awt.Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        ManualProductDialog dialog = new ManualProductDialog(
                owner,
                this::addProductToCart);
        dialog.setVisible(true);
    }

    private void addProductToCart(Product selectedProduct, int requestedQuantity) {
        if (requestedQuantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        int existingQuantity = 0;
        int existingIndex = -1;

        for (int index = 0; index < cart.size(); index++) {
            if (cart.get(index).product().id() == selectedProduct.id()) {
                existingQuantity = cart.get(index).quantity();
                existingIndex = index;
                break;
            }
        }

        int newQuantity = existingQuantity + requestedQuantity;
        if (newQuantity > selectedProduct.quantity()) {
            throw new IllegalArgumentException(
                    "Insufficient stock. Available: "
                    + selectedProduct.quantity()
                    + ", already in cart: " + existingQuantity + ".");
        }

        if (existingIndex >= 0) {
            cart.remove(existingIndex);
        }

        cart.add(new CartItem(
                selectedProduct,
                newQuantity,
                selectedProduct.sellingPrice()));
        refreshCart();
    }

    private void addManualItem() {
        try {
            String productText = productInput.getText().trim();
            if (productText.isEmpty()) {
                throw new IllegalArgumentException(
                        "Enter a product name or barcode.");
            }

            int requestedQuantity;
            try {
                requestedQuantity = Integer.parseInt(
                        quantityInput.getText().trim());
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException(
                        "Quantity must be a whole number.");
            }

            if (requestedQuantity <= 0) {
                throw new IllegalArgumentException(
                        "Quantity must be greater than zero.");
            }

            java.util.List<Product> matches = products.search(productText);
            if (matches.isEmpty()) {
                throw new IllegalArgumentException("Product not found.");
            }

            Product selectedProduct = selectProduct(matches);
            if (selectedProduct == null) {
                return;
            }

            addProductToCart(selectedProduct, requestedQuantity);

            productInput.setText("");
            quantityInput.setText("1");
            productInput.requestFocusInWindow();
            refreshCart();

        } catch (Exception exception) {
            UI.error(this, exception);
        }
    }

    private Product selectProduct(java.util.List<Product> matches) {
        if (matches.size() == 1) {
            return matches.get(0);
        }

        ProductChoice[] choices = matches.stream()
                .map(ProductChoice::new)
                .toArray(ProductChoice[]::new);

        ProductChoice choice = (ProductChoice) JOptionPane.showInputDialog(
                this,
                "Several products matched. Select one:",
                "Select Product",
                JOptionPane.QUESTION_MESSAGE,
                null,
                choices,
                choices[0]);

        return choice == null ? null : choice.product;
    }

    private void removeSelectedItem() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Select a cart item to remove.");
            return;
        }

        cart.remove(selectedRow);
        refreshCart();
    }

    private void clearCart() {
        if (cart.isEmpty()) {
            return;
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                "Clear all items from the cart?",
                "Confirm",
                JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            cart.clear();
            refreshCart();
        }
    }

    private void refreshCart() {
        model.setRowCount(0);

        for (CartItem item : cart) {
            model.addRow(new Object[]{
                item.product().name(),
                item.product().barcode(),
                item.quantity(),
                item.unitPrice(),
                item.total()
            });
        }

        try {
            BigDecimal subtotal = SalesService.subtotal(cart);
            BigDecimal discountAmount = new BigDecimal(
                    discount.getText().trim());
            BigDecimal finalTotal = SalesService.total(
                    subtotal, discountAmount);

            totals.setText("Subtotal: Rs. " + subtotal
                    + " | Total: Rs. " + finalTotal);
        } catch (Exception exception) {
            totals.setText("Enter a valid discount");
        }
    }

    private void checkout() {
        try {
            BigDecimal discountAmount = new BigDecimal(
                    discount.getText().trim());
            BigDecimal receivedAmount = new BigDecimal(
                    received.getText().trim());

            SaleRequest request = new SaleRequest(
                    null,
                    Session.user().employeeId(),
                    java.util.List.copyOf(cart),
                    discountAmount,
                    (PaymentMethod) method.getSelectedItem(),
                    receivedAmount);

            SaleResult result = new SalesService().complete(request);

            JOptionPane.showMessageDialog(this,
                    "Sale completed successfully.\n"
                    + "Invoice: " + result.invoice() + "\n"
                    + "Total: Rs. " + result.total() + "\n"
                    + "Change: Rs. " + result.change(),
                    "Sale Completed",
                    JOptionPane.INFORMATION_MESSAGE);

            cart.clear();
            discount.setText("0.00");
            received.setText("0.00");
            quantityInput.setText("1");
            refreshCart();
            productInput.requestFocusInWindow();

        } catch (NumberFormatException exception) {
            UI.error(this, new IllegalArgumentException(
                    "Enter valid discount and payment amounts."));
        } catch (Exception exception) {
            UI.error(this, exception);
        }
    }

    private static final class ProductChoice {

        private final Product product;

        private ProductChoice(Product product) {
            this.product = product;
        }

        @Override
        public String toString() {
            return product.name()
                    + " | Barcode: " + product.barcode()
                    + " | Stock: " + product.quantity()
                    + " | Rs. " + product.sellingPrice();
        }
    }
}
