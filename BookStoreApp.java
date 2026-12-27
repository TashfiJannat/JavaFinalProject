// Step 1: Import all necessary components
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

// Step 2: Extend JFrame
public class BookStoreApp extends JFrame {
    // Step 3: Declare components and other fields
    private Color navy = new Color(37, 55, 76);
    private Color accent = new Color(35, 122, 118);
    private Color bg = new Color(242, 245, 249);
    private Store store;
    private ObjectSerialization objectSerialization;
    private CardLayout cards;
    private JPanel content, dashboard, side;
    private JLabel brand;
    private ArrayList<Page> pages;
    private NavigationHandler navigationHandler;
    private String[] pageNames = {"Books", "Customers", "Categories", "Orders"};

    // Step 4: Declare constructor
    public BookStoreApp() {
        // Step 4.1: Call parent constructor
        super("BookStore Management System");
        // Step 5: Set layout
        setLayout(new BorderLayout());
        
        // Step 6: Initialize components and fields
        objectSerialization = new ObjectSerialization("bookstore.ser");
        store = objectSerialization.readStore();
        cards = new CardLayout();
        content = new JPanel(cards);
        dashboard = new JPanel(new GridLayout(2, 3, 16, 16));
        pages = new ArrayList<>();
        side = new JPanel();
        side.setBackground(navy);
        side.setPreferredSize(new Dimension(220, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        brand = new JLabel("   BOOKSTORE");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 21));
        brand.setBorder(BorderFactory.createEmptyBorder(25, 10, 30, 0));
        
        // Step 10: Create navigation event-handler object
        navigationHandler = new NavigationHandler();
        
        // Step 7: Add components
        side.add(brand);
        addNav("Dashboard");
        for (String name : pageNames) addNav(name);
        add(side, BorderLayout.WEST);
        dashboard.setBackground(bg);
        dashboard.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        content.add(dashboard, "Dashboard");
        for (String name : pageNames) {
            Page page = new Page(name);
            pages.add(page);
            content.add(page, name);
        }
        add(content, BorderLayout.CENTER);
        refreshAll();
    }

    private void addNav(String name) {
        JButton button = new JButton(name);
        button.setActionCommand(name);
        button.setMaximumSize(new Dimension(220, 48));
        button.setBackground(navy);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 10));
        side.add(button);
        // Step 11: Register navigation event handler
        button.addActionListener(navigationHandler);
    }

    // Steps 8 and 9: Named navigation inner class
    private class NavigationHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            cards.show(content, e.getActionCommand());
            refreshAll();
        }
    }

    private JButton button(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }

    private void save() {
        try {
            objectSerialization.writeStore(store);
        } catch (java.io.IOException e) {
            JOptionPane.showMessageDialog(this, "Save failed: " + e.getMessage());
        }
    }

    private void refreshAll() {
        dashboard.removeAll();
        BigDecimal sales = BigDecimal.ZERO;
        for (Order o : store.orders) sales = sales.add(o.total);
        tile("Books", store.books.size() + " titles", "Inventory");
        tile("Customers", "" + store.customers.size(), "Registered customers");
        tile("Categories", "" + store.categories.size(), "Book categories");
        tile("Orders", "" + store.orders.size(), "Sales records");
        tile("Revenue", sales.toPlainString() + " BDT", "Recorded sales");
        tile("Low stock", "" + lowStockCount(), "5 or fewer copies");
        dashboard.revalidate();
        dashboard.repaint();
        for (Page page : pages) page.refresh();
    }

    private int lowStockCount() {
        int count = 0;
        for (Book b : store.books) if (b.stock <= 5) count++;
        return count;
    }
    private boolean hasBookOrder(int id) {
        for (Order o : store.orders) if (o.bookId == id) return true;
        return false;
    }
    private boolean hasCustomerOrder(int id) {
        for (Order o : store.orders) if (o.customerId == id) return true;
        return false;
    }
    private boolean hasCategoryBook(int id) {
        for (Book b : store.books) if (b.categoryId == id) return true;
        return false;
    }
    private boolean hasCategory(int id) {
        for (Category c : store.categories) if (c.id == id) return true;
        return false;
    }
    private boolean hasCustomer(int id) {
        for (Customer c : store.customers) if (c.id == id) return true;
        return false;
    }
    private Book findBook(int id) {
        for (Book b : store.books) if (b.id == id) return b;
        throw new IllegalArgumentException("Book not found.");
    }
    private void tile(String name, String number, String detail) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 226, 233)), BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        JLabel title = new JLabel(name), value = new JLabel(number), description = new JLabel(detail);
        title.setForeground(accent);
        value.setFont(new Font("SansSerif", Font.BOLD, 28));
        description.setForeground(Color.GRAY);
        card.add(title, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(description, BorderLayout.SOUTH);
        dashboard.add(card);
    }
    private int next(java.util.List<?> list) {
        int max = 0;
        for (Object x : list) max = Math.max(max, (Integer) row(x)[0]);
        return max + 1;
    }
    private Object[] row(Object x) {
        if (x instanceof Book) return ((Book) x).row();
        if (x instanceof Customer) return ((Customer) x).row();
        if (x instanceof Category) return ((Category) x).row();
        return ((Order) x).row();
    }

    // Management panel, following the same component declaration and constructor steps
    private class Page extends JPanel {
        private String kind;
        private String[] fields;
        private JTextField search;
        private DefaultTableModel model;
        private JTable table;
        private TableRowSorter<DefaultTableModel> sorter;
        private JPanel top, tools;
        private JLabel title, searchLabel;
        private JScrollPane scroll;
        private JButton addButton, editButton, deleteButton, refreshButton;
        private ManagementHandler handler;
        private SearchHandler searchHandler;
        private TableHandler tableHandler;

        Page(String kind) 
        {
            // Step 5: Set layout
            setLayout(new BorderLayout(12, 12));
            
            // Step 6: Initialize components
            this.kind = kind;
            setBackground(bg);
            setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));
            search = new JTextField(22);
            top = new JPanel(new BorderLayout(10, 10));
            top.setOpaque(false);
            title = new JLabel(kind + " Management");
            title.setFont(new Font("SansSerif", Font.BOLD, 26));
            tools = new JPanel(new FlowLayout(FlowLayout.LEFT));
            tools.setOpaque(false);
            searchLabel = new JLabel("Search:");
            addButton = button("Add", accent);
            editButton = button("Edit", accent);
            deleteButton = button("Delete", new Color(170, 65, 65));
            refreshButton = button("Refresh", accent);
            if (kind.equals("Books")) fields = new String[]{"ID", "Title", "Author", "ISBN", "Price", "Stock", "Category ID", "Book Type"};
            else if (kind.equals("Customers")) fields = new String[]{"ID", "Name", "Email", "Phone", "Address"};
            else if (kind.equals("Categories")) fields = new String[]{"ID", "Name", "Description"};
            else fields = new String[]{"ID", "Customer ID", "Book ID", "Quantity", "Order Date", "Total (BDT)"};
            model = new DefaultTableModel(fields, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            table = new JTable(model);
            table.setRowHeight(32);
            table.setShowGrid(false);
            table.setIntercellSpacing(new Dimension(0, 0));
            table.getTableHeader().setBackground(navy);
            table.getTableHeader().setForeground(Color.WHITE);
            table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
            sorter = new TableRowSorter<>(model);
            table.setRowSorter(sorter);
            scroll = new JScrollPane(table);
            scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 226, 233)));
            
            // Step 10: Initialize handler objects
            handler = new ManagementHandler();
            searchHandler = new SearchHandler();
            tableHandler = new TableHandler();
            
            // Step 7: Add components
            top.add(title, BorderLayout.NORTH);
            tools.add(searchLabel);
            tools.add(search);
            tools.add(addButton);
            tools.add(editButton);
            tools.add(deleteButton);
            tools.add(refreshButton);
            top.add(tools, BorderLayout.CENTER);
            add(top, BorderLayout.NORTH);
            add(scroll, BorderLayout.CENTER);
            
            // Step 11: Register listeners
            addButton.addActionListener(handler);
            editButton.addActionListener(handler);
            deleteButton.addActionListener(handler);
            refreshButton.addActionListener(handler);
            search.getDocument().addDocumentListener(searchHandler);
            table.addMouseListener(tableHandler);
        }

        // Steps 8 and 9: Named ActionListener for all management buttons
        private class ManagementHandler implements ActionListener {
            @Override
            public void actionPerformed(ActionEvent e) {
                action(e.getActionCommand());
            }
        }
        // JTextField search changes require DocumentListener, not ActionListener
        private class SearchHandler implements DocumentListener {
            private void filter() {
                String q = search.getText().trim();
                sorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q)));
            }
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        }
        // Double-click requires MouseAdapter
        private class TableHandler extends MouseAdapter {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) action("Edit");
            }
        }
        private java.util.List<?> records() {
            switch (kind) {
                case "Books": return store.books;
                case "Customers": return store.customers;
                case "Categories": return store.categories;
                default: return store.orders;
            }
        }
        private void refresh() {
            model.setRowCount(0);
            for (Object x : records()) model.addRow(row(x));
        }
        private void action(String actionName) {
            if (actionName.equals("Refresh")) { refreshAll(); return; }
            int view = table.getSelectedRow();
            int index = view < 0 ? -1 : table.convertRowIndexToModel(view);
            java.util.List records = records();
            if (!actionName.equals("Add") && index < 0) {
                JOptionPane.showMessageDialog(this, "Please select a record first.");
                return;
            }
            if (actionName.equals("Delete")) {
                int id = (Integer) row(records.get(index))[0];
                if ((kind.equals("Books") && hasBookOrder(id)) || (kind.equals("Customers") && hasCustomerOrder(id)) || (kind.equals("Categories") && hasCategoryBook(id))) {
                    JOptionPane.showMessageDialog(this, "This record is linked to other records.");
                    return;
                }
                if (JOptionPane.showConfirmDialog(this, "Delete this record?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                if (kind.equals("Orders")) {
                    Order order = (Order) records.get(index);
                    findBook(order.bookId).stock += order.quantity;
                }
                records.remove(index);
                save();
                refreshAll();
                return;
            }
            Object old = index < 0 ? null : records.get(index);
            Editor editor = new Editor(kind, old, next(records));
            if (JOptionPane.showConfirmDialog(this, editor, kind + " | " + actionName, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            try {
                Object result = editor.result();
                if (kind.equals("Orders")) {
                    Order newOrder = (Order) result;
                    Book newBook = findBook(newOrder.bookId);
                    Order previous = (Order) old;
                    Book previousBook = previous == null ? null : findBook(previous.bookId);
                    int available = newBook.stock + (previousBook == newBook ? previous.quantity : 0);
                    if (newOrder.quantity > available) throw new IllegalArgumentException("Not enough stock. Available: " + available);
                    if (previousBook != null) previousBook.stock += previous.quantity;
                    newBook.stock -= newOrder.quantity;
                }
                if (old == null) records.add(result);
                else records.set(index, result);
                save();
                refreshAll();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Editor panel: declarations, layout, initialization, then add components
    private class Editor extends JPanel {
        private String kind;
        private int id;
        private JTextField[] fields;
        private JSpinner date;
        private ButtonGroup group;
        private JLabel idLabel, idValue, bookTypeLabel, dateLabel;
        private JPanel radioPanel;
        private String[] labels;
        private Object old;
        Editor(String kind, Object old, int newId)
        {
            // Step 5: Set layout
            setLayout(new GridLayout(0, 2, 12, 12));
            
            // Step 6: Initialize components
            this.kind = kind;
            this.old = old;
            Object[] values = old == null ? null : row(old);
            id = old == null ? newId : (Integer) values[0];
            labels = kind.equals("Books") ? new String[]{"Title", "Author", "ISBN", "Price", "Stock", "Category ID"} : kind.equals("Customers") ? new String[]{"Name", "Email", "Phone", "Address"} : kind.equals("Categories") ? new String[]{"Name", "Description"} : new String[]{"Customer ID", "Book ID", "Quantity"};
            setPreferredSize(new Dimension(450, Math.max(220, (labels.length + 2) * 35)));
            idLabel = new JLabel("Record ID");
            idValue = new JLabel("" + id);
            fields = new JTextField[labels.length];
            for (int i = 0; i < labels.length; i++) fields[i] = new JTextField(values == null ? "" : values[i + 1].toString());
            
            // Step 7: Add components
            add(idLabel);
            add(idValue);
            for (int i = 0; i < labels.length; i++) {
                add(new JLabel(labels[i]));
                add(fields[i]);
            }
            if (kind.equals("Books")) {
                bookTypeLabel = new JLabel("Book Type");
                radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                group = new ButtonGroup();
                for (BookType type : BookType.values()) {
                    JRadioButton radio = new JRadioButton(type.toString());
                    radio.setActionCommand(type.toString());
                    group.add(radio);
                    radioPanel.add(radio);
                    if (type == (old == null ? BookType.OTHER : ((Book) old).type)) radio.setSelected(true);
                }
                add(bookTypeLabel);
                add(radioPanel);
            }
            if (kind.equals("Orders")) {
                dateLabel = new JLabel("Order Date");
                date = new JSpinner(new SpinnerDateModel());
                date.setEditor(new JSpinner.DateEditor(date, "yyyy-MM-dd"));
                if (old != null) date.setValue(Date.from(((Order) old).date.atStartOfDay(ZoneId.systemDefault()).toInstant()));
                add(dateLabel);
                add(date);
            }
        }
        private String text(int index) {
            String value = fields[index].getText().trim();
            if (value.isEmpty()) throw new IllegalArgumentException("Please complete all fields.");
            return value;
        }
        private int positive(int index) {
            int value = Integer.parseInt(text(index));
            if (value <= 0) throw new IllegalArgumentException("Value must be greater than zero.");
            return value;
        }
        private Object result() {
            if (kind.equals("Customers")) {
                if (!text(1).contains("@")) throw new IllegalArgumentException("Enter a valid email.");
                return new Customer(id, text(0), text(1), text(2), text(3));
            }
            if (kind.equals("Categories")) return new Category(id, text(0), text(1));
            if (kind.equals("Books")) {
                int category = positive(5), stock = Integer.parseInt(text(4));
                BigDecimal price = new BigDecimal(text(3));
                if (stock < 0 || price.signum() < 0) throw new IllegalArgumentException("Price and stock cannot be negative.");
                if (!hasCategory(category)) throw new IllegalArgumentException("Create the category first.");
                return new Book(id, text(0), text(1), text(2), price, stock, category, BookType.valueOf(group.getSelection().getActionCommand()));
            }
            int customer = positive(0), bookId = positive(1), quantity = positive(2);
            if (!hasCustomer(customer)) throw new IllegalArgumentException("Customer not found.");
            Book book = findBook(bookId);
            LocalDate orderDate = ((Date) date.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            return new Order(id, customer, bookId, quantity, orderDate, book.price.multiply(BigDecimal.valueOf(quantity)));
        }
    }
}
