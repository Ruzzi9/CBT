

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.sql.*;

public class SignUpPage {
    private JFrame frame;
    private JTextField firstNameField, lastNameField, usernameField;
    private JPasswordField passwordField;
    private JLabel profilePictureLabel;
    private byte[] profilePictureData;

    public SignUpPage() {
        frame = new JFrame("Sign Up");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(1100, 600);
        frame.setLayout(new GridBagLayout());
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(new Color(230, 240, 255)); // Light blue-gray background

        ImageIcon icon = new ImageIcon("C:\\Users\\user\\Desktop\\Pictures\\Saved Pictures\\book.png");
        frame.setIconImage(icon.getImage());  // Set the icon for the JFrame

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Title Label
        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 50));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(20, 10, 20, 10);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        frame.add(titleLabel, gbc);

        // Reset spacing for fields
        gbc.insets = new Insets(5, 5, 5, 5);

        // Profile Picture Section
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        frame.add(new JLabel("Profile Picture:"), gbc);

        gbc.gridy = 2;
        profilePictureLabel = new JLabel();
        profilePictureLabel.setPreferredSize(new Dimension(110, 110));
        profilePictureLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        frame.add(profilePictureLabel, gbc);

        // Add more space between profile picture and fields
        gbc.gridy = 3;
        gbc.insets = new Insets(2, 0, 10, 10);
        JButton uploadButton = createStyledButton("Choose an Image", e -> chooseProfilePicture(), 150, 35, new Color(0, 102, 204));
        frame.add(uploadButton, gbc);

        // Reset spacing for form fields
        gbc.insets = new Insets(2, 0, 0, 10);

        // Input Fields (Right Side)
        gbc.gridx = 1;
        gbc.gridy = 1;
        addField(gbc, "First Name:", firstNameField = new JTextField(14));
        gbc.gridy = 2;
        addField(gbc, "Last Name:", lastNameField = new JTextField(14));
        gbc.gridy = 3;
        addField(gbc, "Username:", usernameField = new JTextField(14));
        gbc.gridy = 4;
        addField(gbc, "Password:", passwordField = new JPasswordField(14));

        // Buttons
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        JButton signUpButton = createStyledButton("Sign Up", e -> signUpUser(), 120, 35, new Color(34, 153, 84));
        frame.add(signUpButton, gbc);

        gbc.gridy = 6;
        JButton backButton = createStyledButton("Back to Login", e -> backToLogin(), 120, 35, new Color(220, 53, 69));
        frame.add(backButton, gbc);

        frame.setVisible(true);
    }

    private void addField(GridBagConstraints gbc, String label, JTextField field) {
        // Adjusted horizontal spacing between text fields (align the text fields)
        gbc.insets = new Insets(5, 5, 5, 5); // Reduced spacing to tighten the layout
        frame.add(new JLabel(label), gbc);
        gbc.gridx = 2;
        frame.add(field, gbc);
        gbc.gridx = 1; // Reset column
    }


    private JButton createStyledButton(String text, java.awt.event.ActionListener action, int width, int height, Color color) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(width, height));
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(action);

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void chooseProfilePicture() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                profilePictureData = new byte[(int) file.length()];
                FileInputStream fis = new FileInputStream(file);
                fis.read(profilePictureData);
                fis.close();

                ImageIcon icon = new ImageIcon(new ImageIcon(file.getAbsolutePath()).getImage()
                        .getScaledInstance(110, 110, Image.SCALE_SMOOTH));
                profilePictureLabel.setIcon(icon);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, "Error loading image!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void signUpUser() {
        String firstName = firstNameField.getText();
        String lastName = lastNameField.getText();
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() || password.isEmpty() || profilePictureData == null) {
            JOptionPane optionPane = new JOptionPane("All fields and profile picture must be filled!", JOptionPane.ERROR_MESSAGE);
            JDialog dialog = optionPane.createDialog(frame, "Error");
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setFocusable(false); // Disable focus
            dialog.setVisible(true);
            return;
        }


        try (Connection connection = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/cbtexam", "root", "ANOTHERbanger999");
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO students (First_Name, Last_Name, username, pass_word, profile_picture) VALUES (?, ?, ?, ?, ?)");) {

            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setString(3, username);
            statement.setString(4, password);
            statement.setBytes(5, profilePictureData);

            if (statement.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(frame, "Sign up successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                frame.dispose();
                new LoginPage();
            } else {
                JOptionPane.showMessageDialog(frame, "Sign-up failed. Try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Database error. Try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void backToLogin() {
        frame.dispose();
        new LoginPage();
    }

}