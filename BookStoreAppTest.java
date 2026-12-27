import javax.swing.JFrame;
import java.awt.Dimension;

public class BookStoreAppTest {

    public static void main(String[] args) {

        BookStoreApp app = new BookStoreApp();

        app.setSize(1200, 760);
        app.setMinimumSize(new Dimension(950, 650));
        app.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        app.setLocationRelativeTo(null);
        app.setVisible(true);
    }
}