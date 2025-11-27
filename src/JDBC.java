
import javax.swing.*;


public class JDBC {
    private static final String DB_URL = "jdbc:mysql://127.0.0.1:3306/cbtexam";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "ANOTHERbanger999";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WelcomePage());
    }
}


