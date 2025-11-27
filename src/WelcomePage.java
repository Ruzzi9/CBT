
import javax.swing.*;
import java.awt.*;

public class WelcomePage {
    public WelcomePage() {
        // Create the main frame
        JFrame frame = new JFrame("Welcome to CBT Exam System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 600);
        frame.setLocationRelativeTo(null);

        ImageIcon icon = new ImageIcon("C:\\Users\\user\\Desktop\\Pictures\\Saved Pictures\\book.png"); // Replace with your image path
        frame.setIconImage(icon.getImage());  // Set the icon for the JFrame

        // Set the background panel
        BackgroundPanel backgroundPanel = new BackgroundPanel("C:\\Users\\user\\Desktop\\Pictures\\Saved Pictures\\CBT.png");
        backgroundPanel.setLayout(new BorderLayout());
        frame.setContentPane(backgroundPanel);

        // Create a panel for the welcome label at the top
        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false); // Transparent to show background
        JLabel welcomeLabel = new JLabel("Welcome to the CBT Exam Portal");
        welcomeLabel.setFont(new Font("Helvetica", Font.BOLD, 50));
        welcomeLabel.setForeground(Color.BLUE); // Green text for visibility
        topPanel.add(welcomeLabel);
        backgroundPanel.add(topPanel, BorderLayout.NORTH); // Add top panel to the NORTH

        // Create a panel for buttons at the center
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false); // Transparent to show background
        centerPanel.setLayout(new GridBagLayout()); // Use GridBagLayout for alignment
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20); // Spacing between buttons

        // Create the Student button
        JButton studentButton = new JButton("Student");
        studentButton.setFocusable(false);
        studentButton.setBackground(Color.BLUE); // Set blue background
        studentButton.setForeground(Color.WHITE); // White text for contrast
        studentButton.setPreferredSize(new Dimension(200, 50));
        studentButton.addActionListener(e -> {
            frame.dispose();
            new LoginPage();
        });
        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(studentButton, gbc);

        // Create the Admin button
        JButton adminButton = new JButton("Admin");
        adminButton.setFocusable(false);
        adminButton.setBackground(Color.BLUE); // Set blue background
        adminButton.setForeground(Color.WHITE); // White text for contrast
        adminButton.setPreferredSize(new Dimension(200, 50));
        adminButton.addActionListener(e -> {
            frame.dispose();
            new AdminPage(); // Navigate to the admin page
        });
        gbc.gridy = 1;
        centerPanel.add(adminButton, gbc);

        // Add the center panel to the CENTER
        backgroundPanel.add(centerPanel, BorderLayout.CENTER);

        // Make the frame visible
        frame.setVisible(true);
    }
}

