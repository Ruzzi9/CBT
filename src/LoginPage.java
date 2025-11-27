
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginPage {
    private JFrame frame;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginPage() {
        frame = new JFrame("CBT Exam System - Login");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 600);
        frame.setLayout(new GridBagLayout());
        frame.setLocationRelativeTo(null); // Center the frame

        ImageIcon icon = new ImageIcon("C:\\Users\\user\\Desktop\\Pictures\\Saved Pictures\\book.png"); // Replace with your image path
        frame.setIconImage(icon.getImage());  // Set the icon for the JFrame


        // Create the custom JPanel for the background
        BackgroundPanel backgroundPanel = new BackgroundPanel("C:\\Users\\user\\Desktop\\Pictures\\Saved Pictures\\book5.png");
        frame.setContentPane(backgroundPanel);
        backgroundPanel.setLayout(new GridBagLayout());


        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Load the image from your local system
        ImageIcon logoIcon = new ImageIcon("C:\\Users\\user\\Desktop\\Pictures\\Saved Pictures\\ima.png");  // Update with your image file path

        // Resize the image (scale it to 200x200)
        Image img = logoIcon.getImage();  // Convert ImageIcon to Image
        Image scaledImg = img.getScaledInstance(200, 200, Image.SCALE_SMOOTH);  // Resize the image
        logoIcon = new ImageIcon(scaledImg);  // Create a new ImageIcon with the scaled image

        // Add the resized image to the frame
        JLabel logoLabel = new JLabel(logoIcon);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;  // Make the image span across both columns
        frame.add(logoLabel, gbc);

        // Title
        JLabel titleLabel = new JLabel("Student Login");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 25));
        titleLabel.setForeground(Color.BLACK);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        frame.add(titleLabel, gbc);

        // Username
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 17));
        usernameLabel.setForeground(Color.BLACK);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        frame.add(usernameLabel, gbc);

        usernameField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 2;
        frame.add(usernameField, gbc);

        // Password
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 17));
        passwordLabel.setForeground(Color.BLACK);
        gbc.gridx = 0;
        gbc.gridy = 3;
        frame.add(passwordLabel, gbc);

        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        gbc.gridy = 3;
        frame.add(passwordField, gbc);

        // Login Button
        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> validateLogin());
        // loginButton.setBackground(Color.BLACK);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        loginButton.setFocusable(false);
        frame.add(loginButton, gbc);


        // Sign Up Button
        JButton signUpButton = new JButton("Sign Up");
        signUpButton.addActionListener(e -> openSignUpPage());
        //signUpButton.setBackground(Color.BLACK);
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        signUpButton.setFocusable(false);
        frame.add(signUpButton, gbc);

        // Back Button
        JButton backButton = new JButton("Back");
        backButton.setFocusable(false);
        backButton.setBackground(Color.BLUE); // Set background color to blue
        backButton.setForeground(Color.WHITE); // Set text color to white
        backButton.addActionListener(e -> {
            frame.dispose();
            new WelcomePage(); // Navigate back to the Welcome Page
        });
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        frame.add(backButton, gbc);

        frame.setVisible(true);
    }

    private void openSignUpPage() {
        frame.dispose();
        new SignUpPage();
    }

    // Validate Login credentials
    private void validateLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Username and Password cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection connection = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/cbtexam", "root", "ANOTHERbanger999");
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM students WHERE username = ? AND pass_word = ?")) {

            statement.setString(1, username);
            statement.setString(2, password);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                JOptionPane.showMessageDialog(frame, "Login successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                frame.dispose();
                new StartExamPage(username);
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid username or password!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
