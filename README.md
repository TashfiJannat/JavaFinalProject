**BookStore Management System**
A simple Java desktop application for managing a bookstore using Java Swing.

**Features**
- Manage books and customers
- Manage orders
- Save and load data using file serialization
- User-friendly graphical interface
- 
**Technologies Used**
- Java
- Java Swing
- File Serialization

## Project Structure

- BookStore.java – Contains the entity classes and Store data.
- BookStoreApp.java – Contains the graphical user interface and application functionality.
- BookStoreAppTest.java – Runs the main application.
- ObjectSerialization.java – Handles saving and loading bookstore records.
- ReadFile.java – Reads and displays serialized entity records.
- ReadFileTest.java – Tests the file reading functionality.

## Serialization Files

The project uses three separate serialization files:

- customers.ser – Stores customer records.
- categories.ser – Stores category records.
- books_orders.ser – Stores book and order records.

## How to Run

1. Download or clone the repository.
2. Open the project in a Java IDE or VS Code.
3. Compile the Java files.
4. Run BookStoreAppTest.java to start the application.
5. Run ReadFileTest.java to display the saved records in the console.
