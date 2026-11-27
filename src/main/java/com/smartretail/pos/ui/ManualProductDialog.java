package com.smartretail.pos.ui;

import com.smartretail.pos.dao.ProductDAO;
import com.smartretail.pos.model.Models.Product;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/** Product browser used for manually adding an item to the POS cart. */
public class ManualProductDialog extends JDialog {

    @FunctionalInterface
    public interface ProductAddHandler {
        void add(Product product, int quantity);
    }

    private final ProductDAO productDAO = new ProductDAO();
    private final ProductAddHandler addHandler;
    private final java.util.List<Product> displayedProducts = new ArrayList<>();

    private final JTextField searchField = new JTextField(28);
    private final JTextField quantityField = new JTextField("1", 7);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Product", "Barcode", "Price", "Available Stock"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable productTable = new JTable(tableModel);

    public ManualProductDialog(Window owner, ProductAddHandler addHandler) {
        super(owner, "Manually Add Product", Dialog.ModalityType.APPLICATION_MODAL);
        this.addHandler = addHandler;
        initComponents();
        loadProducts();
    }

    private void initComponents() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setMinimumSize(new Dimension(800, 500));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search product or barcode:"));
        searchPanel.add(searchField);

        JButton searchButton = UI.button("Search");
        JButton showAllButton = UI.button("Show All");
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);
        add(searchPanel, BorderLayout.NORTH);

        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.setAutoCreateRowSorter(true);
        productTable.setRowHeight(25);
        productTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(260);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        add(new JScrollPane(productTable), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.add(new JLabel("Quantity:"));
        actionPanel.add(quantityField);

        JButton addButton = UI.button("Add Product");
        JButton cancelButton = UI.button("Close");
        actionPanel.add(addButton);
        actionPanel.add(cancelButton);
        add(actionPanel, BorderLayout.SOUTH);

        searchButton.addActionListener(event -> loadProducts());
        searchField.addActionListener(event -> loadProducts());
        showAllButton.addActionListener(event -> {
            searchField.setText("");
            loadProducts();
        });
        addButton.addActionListener(event -> addSelectedProduct());
        cancelButton.addActionListener(event -> dispose());

        productTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2) {
                    addSelectedProduct();
                }
            }
        });

        getRootPane().setDefaultButton(searchButton);
        pack();
        setLocationRelativeTo(getOwner());
    }

    private void loadProducts() {
        try {
            displayedProducts.clear();
            displayedProducts.addAll(productDAO.search(searchField.getText().trim()));
            tableModel.setRowCount(0);

            for (Product product : displayedProducts) {
                tableModel.addRow(new Object[]{
                    product.id(),
                    product.name(),
                    product.barcode(),
                    product.sellingPrice(),
                    product.quantity()
                });
            }

            if (!displayedProducts.isEmpty()) {
                productTable.setRowSelectionInterval(0, 0);
            }
        } catch (Exception exception) {
            UI.error(this, exception);
        }
    }

    private void addSelectedProduct() {
        int viewRow = productTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a product from the table.",
                    "Product Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            if (quantity <= 0) {
                throw new IllegalArgumentException(
                        "Quantity must be greater than zero.");
            }

            int modelRow = productTable.convertRowIndexToModel(viewRow);
            Product selectedProduct = displayedProducts.get(modelRow);

            if (selectedProduct.quantity() <= 0) {
                throw new IllegalArgumentException(
                        "This product is out of stock.");
            }

            if (quantity > selectedProduct.quantity()) {
                throw new IllegalArgumentException(
                        "Only " + selectedProduct.quantity()
                        + " units are currently available.");
            }

            addHandler.add(selectedProduct, quantity);
            quantityField.setText("1");

            JOptionPane.showMessageDialog(
                    this,
                    selectedProduct.name() + " was added to the cart.",
                    "Product Added",
                    JOptionPane.INFORMATION_MESSAGE);

            // Keep the dialog open so the cashier can manually add more products.
            searchField.setText("");
            loadProducts();
            searchField.requestFocusInWindow();

        } catch (NumberFormatException exception) {
            UI.error(this, new IllegalArgumentException(
                    "Quantity must be a whole number."));
        } catch (Exception exception) {
            UI.error(this, exception);
        }
    }
}
