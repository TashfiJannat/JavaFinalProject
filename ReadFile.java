import java.io.*;
import java.util.ArrayList;

public class ReadFile {

    public static void main(String[] args) {

        ObjectSerialization storage = new ObjectSerialization();

        Store store = storage.readStore();

        // Display Customers
        System.out.println("\n========== CUSTOMERS ==========");

        for (Customer c : store.customers) {
            System.out.println("ID: " + c.id);
            System.out.println("Name: " + c.name);
            System.out.println("Email: " + c.email);
            System.out.println("Phone: " + c.phone);
            System.out.println("Address: " + c.address);
            System.out.println("----------------------");
        }

        // Display Categories
        System.out.println("\n========== CATEGORIES ==========");

        for (Category c : store.categories) {
            System.out.println("ID: " + c.id);
            System.out.println("Name: " + c.name);
            System.out.println("Description: " + c.description);
            System.out.println("----------------------");
        }

        // Display Books
        System.out.println("\n========== BOOKS ==========");

        for (Book b : store.books) {
            System.out.println("ID: " + b.id);
            System.out.println("Title: " + b.title);
            System.out.println("Author: " + b.author);
            System.out.println("ISBN: " + b.isbn);
            System.out.println("Category ID: " + b.categoryId);
            System.out.println("Stock: " + b.stock);
            System.out.println("Price: " + b.price);
            System.out.println("Type: " + b.type);
            System.out.println("----------------------");
        }

        // Display Orders
        System.out.println("\n========== ORDERS ==========");

        for (Order o : store.orders) {
            System.out.println("Order ID: " + o.id);
            System.out.println("Customer ID: " + o.customerId);
            System.out.println("Book ID: " + o.bookId);
            System.out.println("Quantity: " + o.quantity);

            if (o.date != null) {
                System.out.println("Date: "
                        + o.date.day + "/"
                        + o.date.month + "/"
                        + o.date.year);
            }

            System.out.println("Total: " + o.total);
            System.out.println("----------------------");
        }
    }
}
