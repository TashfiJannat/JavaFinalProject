// Step 1: Import all necessary components
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.util.*;

// Step 2: Declare a class which will extend JFrame
public class BookStoreApp extends JFrame {

    // Step 3: Declare all components and variables
    private Color navyColor = new Color(37, 55, 76);
    private Color accentColor = new Color(35, 122, 118);
    private Color backgroundColor = new Color(242, 245, 249);

    private Store store;
    private ObjectSerialization objectSerialization;

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JPanel dashboardPanel;
    private JPanel sidebarPanel;
    private JLabel brandLabel;

    private ArrayList<Page> pages;
    private NavigationHandler navigationHandler;
    private String[] pageNames = { "Books", "Customers", "Categories", "Orders" };

    // Step 4: Declare constructor
    public BookStoreApp() {
        // Step 4.1: Call parent constructor
        super("BookStore Management System");

        // Step 5: Set layout
        setLayout(new BorderLayout());

        // Step 6: Initialize all components and fields
        objectSerialization = new ObjectSerialization();
        store = objectSerialization.readStore();

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        dashboardPanel = new JPanel(new GridLayout(2, 3, 16, 16));
        dashboardPanel.setBackground(backgroundColor);
        dashboardPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        pages = new ArrayList<>();

        sidebarPanel = new JPanel();
        sidebarPanel.setBackground(navyColor);
        sidebarPanel.setPreferredSize(new Dimension(220, 0));
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));

        brandLabel = new JLabel("   BOOKSTORE");
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setFont(new Font("SansSerif", Font.BOLD, 21));
        brandLabel.setBorder(BorderFactory.createEmptyBorder(25, 10, 30, 0));

        // Step 10: Create navigation event-handler object
        navigationHandler = new NavigationHandler();

        // Step 7: Add components to the frame
        sidebarPanel.add(brandLabel);
        addNavButton("Dashboard");

        for (String name : pageNames) {
            addNavButton(name);
        }

        add(sidebarPanel, BorderLayout.WEST);
        contentPanel.add(dashboardPanel, "Dashboard");

        for (String name : pageNames) {
            Page page = new Page(name);
            pages.add(page);
            contentPanel.add(page, name);
        }

        add(contentPanel, BorderLayout.CENTER);
        refreshAll();
    }

    private void addNavButton(String name) {
        JButton button = new JButton(name);
        button.setActionCommand(name);
        button.setMaximumSize(new Dimension(220, 48));
        button.setBackground(navyColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 10));

        sidebarPanel.add(button);

        // Step 11: Register navigation event handler
        button.addActionListener(navigationHandler);
    }

    // Steps 8 and 9: Named navigation inner class
    private class NavigationHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String pageName = e.getActionCommand();
            cardLayout.show(contentPanel, pageName);
            refreshAll();
        }
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }

    private void saveData() {
        try {
            objectSerialization.writeStore(store);
        } catch (java.io.IOException e) {
            JOptionPane.showMessageDialog(this, "Save failed: " + e.getMessage());
        }
    }

    private void refreshAll() {
        dashboardPanel.removeAll();
        BigDecimal totalSales = BigDecimal.ZERO;

        for (Order order : store.orders) {
            totalSales = totalSales.add(order.total);
        }

        addDashboardTile("Books", store.books.size() + " titles", "Inventory");
        addDashboardTile("Customers", String.valueOf(store.customers.size()), "Registered customers");
        addDashboardTile("Categories", String.valueOf(store.categories.size()), "Book categories");
        addDashboardTile("Orders", String.valueOf(store.orders.size()), "Sales records");
        addDashboardTile("Revenue", totalSales.toPlainString() + " BDT", "Recorded sales");
        addDashboardTile("Low stock", String.valueOf(getLowStockCount()), "5 or fewer copies");

        dashboardPanel.revalidate();
        dashboardPanel.repaint();

        for (Page page : pages) {
            page.refresh();
        }
    }

    private int getLowStockCount() {
        int count = 0;
        for (Book book : store.books) {
            if (book.stock <= 5) {
                count++;
            }
        }
        return count;
    }

    private boolean hasBookOrder(int bookId) {
        for (Order order : store.orders) {
            if (order.bookId == bookId) {
                return true;
            }
        }
        return false;
    }

    private boolean hasCustomerOrder(int customerId) {
        for (Order order : store.orders) {
            if (order.customerId == customerId) {
                return true;
            }
        }
        return false;
    }

    private boolean hasCategoryBook(int categoryId) {
        for (Book book : store.books) {
            if (book.categoryId == categoryId) {
                return true;
            }
        }
        return false;
    }

    private boolean hasCategory(int categoryId) {
        for (Category category : store.categories) {
            if (category.id == categoryId) {
                return true;
            }
        }
        return false;
    }

    private boolean hasCustomer(int customerId) {
        for (Customer customer : store.customers) {
            if (customer.id == customerId) {
                return true;
            }
        }
        return false;
    }

    private Book findBook(int bookId) {
        for (Book book : store.books) {
            if (book.id == bookId) {
                return book;
            }
        }
        throw new IllegalArgumentException("Book not found.");
    }

    private void addDashboardTile(String titleText, String numberText, String detailText) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 233)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel title = new JLabel(titleText);
        title.setForeground(accentColor);

        JLabel value = new JLabel(numberText);
        value.setFont(new Font("SansSerif", Font.BOLD, 28));

        JLabel description = new JLabel(detailText);
        description.setForeground(Color.GRAY);

        card.add(title, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(description, BorderLayout.SOUTH);

        dashboardPanel.add(card);
    }

    private int getNextId(java.util.List<?> list) {
        int maxId = 0;
        for (Object item : list) {
            Object[] rowData = getRowData(item);
            int currentId = (Integer) rowData[0];
            if (currentId > maxId) {
                maxId = currentId;
            }
        }
        return maxId + 1;
    }

    private Object[] getRowData(Object item) {
        if (item instanceof Book) {
            return ((Book) item).row();
        } else if (item instanceof Customer) {
            return ((Customer) item).row();
        } else if (item instanceof Category) {
            return ((Category) item).row();
        } else {
            return ((Order) item).row();
        }
    }

    private void renumberIds(String kind) {

        if (kind.equals("Books")) {
            for (int i = 0; i < store.books.size(); i++) {
                Book book = store.books.get(i);
                int oldId = book.id;
                int newId = i + 1;

                if (oldId != newId) {
                    for (Order order : store.orders) {
                        if (order.bookId == oldId) {
                            order.bookId = newId;
                        }
                    }
                    book.id = newId;
                }
            }
        }

        else if (kind.equals("Customers")) {
            for (int i = 0; i < store.customers.size(); i++) {
                Customer customer = store.customers.get(i);
                int oldId = customer.id;
                int newId = i + 1;

                if (oldId != newId) {
                    for (Order order : store.orders) {
                        if (order.customerId == oldId) {
                            order.customerId = newId;
                        }
                    }
                    customer.id = newId;
                }
            }
        }

        else if (kind.equals("Categories")) {
            for (int i = 0; i < store.categories.size(); i++) {
                Category category = store.categories.get(i);
                int oldId = category.id;
                int newId = i + 1;

                if (oldId != newId) {
                    for (Book book : store.books) {
                        if (book.categoryId == oldId) {
                            book.categoryId = newId;
                        }
                    }
                    category.id = newId;
                }
            }
        }

        else if (kind.equals("Orders")) {
            for (int i = 0; i < store.orders.size(); i++) {
                store.orders.get(i).id = i + 1;
            }
        }
    }

    // Management panel for Books, Customers, Categories, and Orders
    private class Page extends JPanel {
        private String kind;
        private String[] columnNames;
        private JTextField searchField;
        private DefaultTableModel tableModel;
        private JTable table;
        private JButton searchButton;
        private JPanel topPanel;
        private JPanel toolsPanel;
        private JLabel titleLabel;
        private JLabel searchLabel;
        private JScrollPane scrollPane;
        private JButton addButton;
        private JButton editButton;
        private JButton deleteButton;
        private JButton refreshButton;
        private ManagementHandler handler;
        private TableHandler tableHandler;

        Page(String kind) {
            // Step 5: Set layout
            setLayout(new BorderLayout(12, 12));

            // Step 6: Initialize components
            this.kind = kind;
            setBackground(backgroundColor);
            setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));

            searchField = new JTextField(22);
            searchField.setActionCommand("Search");

            topPanel = new JPanel(new BorderLayout(10, 10));
            topPanel.setOpaque(false);

            titleLabel = new JLabel(kind + " Management");
            titleLabel.setFont(new Font("SansSerif", Font.BOLD, 26));

            toolsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            toolsPanel.setOpaque(false);

            searchLabel = new JLabel("Search:");
            searchButton = createStyledButton("Search", accentColor);
            addButton = createStyledButton("Add", accentColor);

            editButton = createStyledButton("Edit", accentColor);
            deleteButton = createStyledButton("Delete", new Color(170, 65, 65));
            refreshButton = createStyledButton("Refresh", accentColor);
            if (kind.equals("Books")) {
                columnNames = new String[] { "ID", "Title", "Author", "ISBN", "Price", "Stock", "Category ID",
                        "Book Type" };
            } else if (kind.equals("Customers")) {
                columnNames = new String[] { "ID", "Name", "Email", "Phone", "Address" };
            } else if (kind.equals("Categories")) {
                columnNames = new String[] { "ID", "Name", "Description" };
            } else {
                columnNames = new String[] { "ID", "Customer ID", "Book ID", "Quantity", "Order Date", "Total (BDT)" };
            }
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            table = new JTable(tableModel);
            table.setRowHeight(32);
            table.setShowGrid(false);
            table.setIntercellSpacing(new Dimension(0, 0));
            table.getTableHeader().setBackground(navyColor);
            table.getTableHeader().setForeground(Color.WHITE);
            table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
            scrollPane = new JScrollPane(table);
            scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 226, 233)));
            
            // Step 10: Initialize handler objects
            handler = new ManagementHandler();
            tableHandler = new TableHandler();
            
            // Step 7: Add components
            topPanel.add(titleLabel, BorderLayout.NORTH);
            toolsPanel.add(searchLabel);
            toolsPanel.add(searchField);
            toolsPanel.add(searchButton);
            toolsPanel.add(addButton);
            toolsPanel.add(editButton);
            toolsPanel.add(deleteButton);
            toolsPanel.add(refreshButton);
            topPanel.add(toolsPanel, BorderLayout.CENTER);
            add(topPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
            
            // Step 11: Register listeners
            addButton.addActionListener(handler);
            editButton.addActionListener(handler);
            deleteButton.addActionListener(handler);
            refreshButton.addActionListener(handler);
            searchButton.addActionListener(handler);
            searchField.addActionListener(handler);
            table.addMouseListener(tableHandler);
        }

        // Steps 8 and 9: Named ActionListener for all management buttons
        private class ManagementHandler implements ActionListener {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAction(e.getActionCommand());
            }
        }

        // MouseAdapter for double click to edit
        private class TableHandler extends MouseAdapter {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    handleAction("Edit");
                }
            }
        }

        private java.util.List<?> getRecords() {
            if (kind.equals("Books")) {
                return store.books;
            } else if (kind.equals("Customers")) {
                return store.customers;
            } else if (kind.equals("Categories")) {
                return store.categories;
            } else {
                return store.orders;
            }
        }

        private void refresh() {
            tableModel.setRowCount(0);
            String query = searchField.getText().trim().toLowerCase();
            for (Object item : getRecords()) {
                Object[] values = getRowData(item);
                boolean matches = query.isEmpty();
                for (Object value : values) {
                    if (value.toString().toLowerCase().contains(query)) {
                        matches = true;
                        break;
                    }
                }
                if (matches) {
                    tableModel.addRow(values);
                }
            }
        }

        private void handleAction(String actionName) {
            if (actionName.equals("Refresh")) {
                searchField.setText("");
                refreshAll();
                return;
            }
            if (actionName.equals("Search")) {
                refresh();
                return;
            }
            int selectedRow = table.getSelectedRow();
            java.util.List records = (java.util.List) getRecords();
            int recordIndex = -1;
            if (selectedRow >= 0) {
                int selectedId = (Integer) tableModel.getValueAt(selectedRow, 0);
                for (int i = 0; i < records.size(); i++) {
                    int currentId = (Integer) getRowData(records.get(i))[0];
                    if (currentId == selectedId) {
                        recordIndex = i;
                        break;
                    }
                }
            }
            if (!actionName.equals("Add") && recordIndex < 0) {
                JOptionPane.showMessageDialog(this, "Please select a record first.");
                return;
            }
            if (actionName.equals("Delete")) {
                int id = (Integer) getRowData(records.get(recordIndex))[0];
                boolean isLinked = false;
                if (kind.equals("Books") && hasBookOrder(id)) {
                    isLinked = true;
                } else if (kind.equals("Customers") && hasCustomerOrder(id)) {
                    isLinked = true;
                } else if (kind.equals("Categories") && hasCategoryBook(id)) {
                    isLinked = true;
                }
                if (isLinked) {
                    JOptionPane.showMessageDialog(this, "This record is linked to other records.");
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(
                        this, "Delete this record?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
                if (kind.equals("Orders")) {
                    Order order = (Order) records.get(recordIndex);
                    Book orderedBook = findBook(order.bookId);
                    orderedBook.stock += order.quantity;
                }
                records.remove(recordIndex);
                renumberIds(kind);
                saveData();
                refreshAll();

                return;
            }
            Object existingRecord = null;
            if (actionName.equals("Edit")
                    && recordIndex >= 0) {

                existingRecord = records.get(recordIndex);
            }
            Editor editor = new Editor(kind, existingRecord, getNextId(records));
            int dialogChoice = JOptionPane.showConfirmDialog(
                    this, editor, kind + " | " + actionName, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (dialogChoice != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                Object newRecord = editor.getResult();
                if (kind.equals("Orders")) {
                    Order newOrder = (Order) newRecord;
                    Book newBook = findBook(newOrder.bookId);
                    Order previousOrder = (Order) existingRecord;
                    Book previousBook = null;
                    if (previousOrder != null) {
                        previousBook = findBook(previousOrder.bookId);
                    }
                    int availableStock = newBook.stock;
                    if (previousBook == newBook) {
                        availableStock += previousOrder.quantity;
                    }
                    if (newOrder.quantity > availableStock) {
                        throw new IllegalArgumentException("Not enough stock. Available: " + availableStock);
                    }
                    if (previousBook != null) {
                        previousBook.stock += previousOrder.quantity;
                    }
                    newBook.stock -= newOrder.quantity;
                }
                if (existingRecord == null) {
                    records.add(newRecord);
                } else {
                    records.set(recordIndex, newRecord);
                }
                saveData();
                refreshAll();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Pop-up dialog form for adding and editing records
    private class Editor extends JPanel {
        private String kind;
        private int id;
        private JTextField[] textFields;
        private JSpinner dateSpinner;
        private ButtonGroup bookTypeGroup;
        private JLabel idLabel;
        private JLabel idValueLabel;
        private JLabel bookTypeLabel;
        private JLabel dateLabel;
        private JPanel radioPanel;
        private String[] fieldLabels;

        Editor(String kind, Object existingRecord, int newId) 
        {
            // Step 5: Set layout
            setLayout(new GridLayout(0, 2, 12, 12));
            
            // Step 6: Initialize components
            this.kind = kind;
            Object[] existingValues = null;
            if (existingRecord != null) {
                existingValues = getRowData(existingRecord);
                id = (Integer) existingValues[0];
            } else {
                id = newId;
            }
            if (kind.equals("Books")) {
                fieldLabels = new String[] { "Title", "Author", "ISBN", "Price", "Stock", "Category ID" };
            } else if (kind.equals("Customers")) {
                fieldLabels = new String[] { "Name", "Email", "Phone", "Address" };
            } else if (kind.equals("Categories")) {
                fieldLabels = new String[] { "Name", "Description" };
            } else {
                fieldLabels = new String[] { "Customer ID", "Book ID", "Quantity" };
            }
            setPreferredSize(new Dimension(450, Math.max(220, (fieldLabels.length + 2) * 35)));
            idLabel = new JLabel("Record ID");
            idValueLabel = new JLabel(String.valueOf(id));
            textFields = new JTextField[fieldLabels.length];
            for (int i = 0; i < fieldLabels.length; i++) {
                String initialText = "";
                if (existingValues != null) {
                    initialText = existingValues[i + 1].toString();
                }
                textFields[i] = new JTextField(initialText);
            }
            // Step 7: Add components
            add(idLabel);
            add(idValueLabel);
            for (int i = 0; i < fieldLabels.length; i++) {
                add(new JLabel(fieldLabels[i]));
                add(textFields[i]);
            }
            if (kind.equals("Books")) {
                bookTypeLabel = new JLabel("Book Type");
                radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                bookTypeGroup = new ButtonGroup();
                BookType selectedType = BookType.OTHER;
                if (existingRecord != null) {
                    selectedType = ((Book) existingRecord).type;
                }
                for (BookType type : BookType.values()) {
                    JRadioButton radio = new JRadioButton(type.toString());
                    radio.setActionCommand(type.toString());
                    bookTypeGroup.add(radio);
                    radioPanel.add(radio);
                    if (type == selectedType) {
                        radio.setSelected(true);
                    }
                }
                add(bookTypeLabel);
                add(radioPanel);
            }
            if (kind.equals("Orders")) {
                dateLabel = new JLabel("Order Date");
                dateSpinner = new JSpinner(new SpinnerDateModel());
                dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
                if (existingRecord != null) {
                    Order oldOrder = (Order) existingRecord;
                    GregorianCalendar calendar = new GregorianCalendar(
                            oldOrder.date.year, oldOrder.date.month - 1, oldOrder.date.day);
                    dateSpinner.setValue(calendar.getTime());
                }
                add(dateLabel);
                add(dateSpinner);
            }
        }

        private String getTextValue(int index) {
            String value = textFields[index].getText().trim();
            if (value.isEmpty()) {
                throw new IllegalArgumentException("Please complete all fields.");
            }
            return value;
        }

        private int getPositiveInt(int index) {
            int value = Integer.parseInt(getTextValue(index));
            if (value <= 0) {
                throw new IllegalArgumentException("Value must be greater than zero.");
            }
            return value;
        }

        private Object getResult() {
            if (kind.equals("Customers")) {
                String email = getTextValue(1);
                if (!email.contains("@")) {
                    throw new IllegalArgumentException("Enter a valid email.");
                }
                return new Customer(id, getTextValue(0), email, getTextValue(2), getTextValue(3));
            }
            if (kind.equals("Categories")) {
                return new Category(id, getTextValue(0), getTextValue(1));
            }
            if (kind.equals("Books")) {
                int categoryId = getPositiveInt(5);
                int stock = Integer.parseInt(getTextValue(4));
                BigDecimal price = new BigDecimal(getTextValue(3));
                if (stock < 0 || price.signum() < 0) {
                    throw new IllegalArgumentException("Price and stock cannot be negative.");
                }
                if (!hasCategory(categoryId)) {
                    throw new IllegalArgumentException("Create the category first.");
                }
                String selectedBookType = bookTypeGroup.getSelection().getActionCommand();
                return new Book(id, getTextValue(0), getTextValue(1), getTextValue(2),
                        price, stock, categoryId, BookType.valueOf(selectedBookType));
            }
            // Otherwise, build an Order object
            int customerId = getPositiveInt(0);
            int bookId = getPositiveInt(1);
            int quantity = getPositiveInt(2);
            if (!hasCustomer(customerId)) {
                throw new IllegalArgumentException("Customer not found.");
            }
            Book book = findBook(bookId);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime((java.util.Date) dateSpinner.getValue());
            int day = calendar.get(Calendar.DAY_OF_MONTH);
            int month = calendar.get(Calendar.MONTH) + 1;
            int year = calendar.get(Calendar.YEAR);
            Date orderDate = new Date(day, month, year);
            BigDecimal totalPrice = book.price.multiply(BigDecimal.valueOf(quantity));
            return new Order(id, customerId, bookId, quantity, orderDate, totalPrice);
        }
    }
}
