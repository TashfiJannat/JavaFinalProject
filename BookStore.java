import java.io.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;

enum BookType {
    FICTION, NON_FICTION
}

class Customer implements Serializable {
    private static final long serialVersionUID = 1L;
    int id;
    String name, email, phone, address;

    Customer(int i, String n, String e, String p, String a) {
        this.id = i;
        this.name = n;
        this.email = e;
        this.phone = p;
        this.address = a;
    }

    Object[] row() {
        return new Object[] { id, name, email, phone, address };
    }
}

class Category implements Serializable {
    private static final long serialVersionUID = 1L;
    int id;
    String name, description;

    Category(int i, String n, String d) {
        this.id = i;
        this.name = n;
        this.description = d;
    }

    Object[] row() {
        return new Object[] { id, name, description };
    }
}

class Book implements Serializable {
    private static final long serialVersionUID = 1L;
    int id, categoryId, stock;
    String title, author, isbn;
    BigDecimal price;
    BookType type;

    Book(int i, String t, String a, String s, BigDecimal p, int q, int c, BookType k) {
        this.id = i;
        this.title = t;
        this.author = a;
        this.isbn = s;
        this.price = p;
        this.stock = q;
        this.categoryId = c;
        this.type = k;
    }

    Object[] row() {
        return new Object[] { id, title, author, isbn, price, stock, categoryId, type };
    }
}

class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    int id, customerId, bookId, quantity;
    LocalDate date;
    BigDecimal total;

    Order(int i, int c, int b, int q, LocalDate d, BigDecimal t) {
        this.id = i;
        this.customerId = c;
        this.bookId = b;
        this.quantity = q;
        this.date = d;
        this.total = t;
    }

    Object[] row() {
        return new Object[] { id, customerId, bookId, quantity, date, total };
    }
}

class Store implements Serializable {
    private static final long serialVersionUID = 1L;
    ArrayList<Customer> customers = new ArrayList<>();
    ArrayList<Book> books = new ArrayList<>();
    ArrayList<Category> categories = new ArrayList<>();
    ArrayList<Order> orders = new ArrayList<>();
}
