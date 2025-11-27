import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;

public class AddQuestionPage {
    private JFrame frame;
    private JTextArea questionTextArea;
    private JComboBox<String> subjectComboBox;
    private JTextField optionAField, optionBField, optionCField, optionDField;
    private JComboBox<String> correctOptionComboBox;
    private JButton addButton, clearButton, backButton;

    // Database credentials
    private static final String DB_URL = "jdbc:mysql://127.0.0.1:3306/cbtexam";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "ANOTHERbanger999";

    public AddQuestionPage() {
        frame = new JFrame("Admin - Add Question");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 700);
        frame.setLocationRelativeTo(null);

        // Set icon
        try {
            ImageIcon icon = new ImageIcon("C:\\Users\\user\\Desktop\\Pictures\\Saved Pictures\\book.png");
            frame.setIconImage(icon.getImage());
        } catch (Exception e) {
            System.out.println("Icon not found");
        }

        // Main Panel with gradient background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(240, 248, 255),
                        0, getHeight(), new Color(230, 240, 255)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Add New Question");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(new Color(0, 0, 139));
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // Center Panel - Form
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        // Create a white card panel for better contrast
        JPanel formCard = new JPanel();
        formCard.setBackground(Color.WHITE);
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(70, 130, 180), 2, true),
                new EmptyBorder(25, 25, 25, 25)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Subject Selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        JLabel subjectLabel = createLabel("Subject:");
        formCard.add(subjectLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        String[] subjects = {"Mathematics", "English", "Physics", "Chemistry", "Biology"};
        subjectComboBox = new JComboBox<>(subjects);
        subjectComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subjectComboBox.setPreferredSize(new Dimension(400, 35));
        formCard.add(subjectComboBox, gbc);

        // Question Text
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        JLabel questionLabel = createLabel("Question Text:");
        formCard.add(questionLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        questionTextArea = new JTextArea(5, 30);
        questionTextArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        questionTextArea.setLineWrap(true);
        questionTextArea.setWrapStyleWord(true);
        questionTextArea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(180, 180, 180), 1),
                new EmptyBorder(8, 8, 8, 8)
        ));
        JScrollPane questionScrollPane = new JScrollPane(questionTextArea);
        questionScrollPane.setPreferredSize(new Dimension(400, 100));
        formCard.add(questionScrollPane, gbc);

        // Reset for options
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;

        // Option A
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        JLabel optionALabel = createLabel("Option A:");
        formCard.add(optionALabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        optionAField = createStyledTextField();
        formCard.add(optionAField, gbc);

        // Option B
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel optionBLabel = createLabel("Option B:");
        formCard.add(optionBLabel, gbc);

        gbc.gridx = 1;
        optionBField = createStyledTextField();
        formCard.add(optionBField, gbc);

        // Option C
        gbc.gridx = 0;
        gbc.gridy = 4;
        JLabel optionCLabel = createLabel("Option C:");
        formCard.add(optionCLabel, gbc);

        gbc.gridx = 1;
        optionCField = createStyledTextField();
        formCard.add(optionCField, gbc);

        // Option D
        gbc.gridx = 0;
        gbc.gridy = 5;
        JLabel optionDLabel = createLabel("Option D:");
        formCard.add(optionDLabel, gbc);

        gbc.gridx = 1;
        optionDField = createStyledTextField();
        formCard.add(optionDField, gbc);

        // Correct Option
        gbc.gridx = 0;
        gbc.gridy = 6;
        JLabel correctOptionLabel = createLabel("Correct Option:");
        formCard.add(correctOptionLabel, gbc);

        gbc.gridx = 1;
        String[] correctOptions = {"A", "B", "C", "D"};
        correctOptionComboBox = new JComboBox<>(correctOptions);
        correctOptionComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        correctOptionComboBox.setPreferredSize(new Dimension(400, 35));
        formCard.add(correctOptionComboBox, gbc);

        centerPanel.add(formCard);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Bottom Panel - Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        buttonPanel.setOpaque(false);

        // Add Question Button
        addButton = new JButton("Add Question");
        styleButton(addButton, new Color(34, 139, 34), new Dimension(180, 50));
        addButton.addActionListener(e -> addQuestion());
        buttonPanel.add(addButton);

        // Clear Form Button
        clearButton = new JButton("Clear Form");
        styleButton(clearButton, new Color(255, 140, 0), new Dimension(180, 50));
        clearButton.addActionListener(e -> clearForm());
        buttonPanel.add(clearButton);

        // Back Button
        backButton = new JButton("Back to Dashboard");
        styleButton(backButton, new Color(70, 130, 180), new Dimension(200, 50));
        backButton.addActionListener(e -> {
            frame.dispose();
            new AdminDashboard();
        });
        buttonPanel.add(backButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        frame.add(mainPanel);
        frame.setVisible(true);
    }

    // Helper method to create styled labels
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(new Color(0, 0, 0));
        return label;
    }

    // Helper method to create styled text fields
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setPreferredSize(new Dimension(400, 35));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(180, 180, 180), 1),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }

    // Helper method to style buttons
    private void styleButton(JButton button, Color bgColor, Dimension size) {
        button.setPreferredSize(size);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        Color originalColor = bgColor;
        Color hoverColor = bgColor.darker();
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(originalColor);
            }
        });
    }

    // Method to add question to database
    private void addQuestion() {
        // Get all input values
        String subject = (String) subjectComboBox.getSelectedItem();
        String questionText = questionTextArea.getText().trim();
        String optionA = optionAField.getText().trim();
        String optionB = optionBField.getText().trim();
        String optionC = optionCField.getText().trim();
        String optionD = optionDField.getText().trim();
        String correctOptionText = (String) correctOptionComboBox.getSelectedItem();

        // Validate inputs
        if (questionText.isEmpty()) {
            showError("Question text cannot be empty!");
            return;
        }

        if (optionA.isEmpty() || optionB.isEmpty() || optionC.isEmpty() || optionD.isEmpty()) {
            showError("All options must be filled!");
            return;
        }

        // Map correct option to actual option text
        String correctOption = "";
        switch (correctOptionText) {
            case "Option A":
                correctOption = optionA;
                break;
            case "Option B":
                correctOption = optionB;
                break;
            case "Option C":
                correctOption = optionC;
                break;
            case "Option D":
                correctOption = optionD;
                break;
        }

        // Insert into database
        String query = "INSERT INTO questions (subject, question_text, option_a, option_b, option_c, option_d, correct_option) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = connection.prepareStatement(query)) {

            stmt.setString(1, subject);
            stmt.setString(2, questionText);
            stmt.setString(3, optionA);
            stmt.setString(4, optionB);
            stmt.setString(5, optionC);
            stmt.setString(6, optionD);
            stmt.setString(7, correctOption);

            int rowsInserted = stmt.executeUpdate();

            if (rowsInserted > 0) {
                showSuccess("Question added successfully!");
                clearForm();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showError("Database Error: " + e.getMessage() +
                    "\n\nPlease ensure your 'questions' table has these columns:\n" +
                    "- id (INT, AUTO_INCREMENT, PRIMARY KEY)\n" +
                    "- subject (VARCHAR)\n" +
                    "- question_text (TEXT)\n" +
                    "- option_a (VARCHAR)\n" +
                    "- option_b (VARCHAR)\n" +
                    "- option_c (VARCHAR)\n" +
                    "- option_d (VARCHAR)\n" +
                    "- correct_option (VARCHAR)");
        }
    }

    // Method to clear the form
    private void clearForm() {
        subjectComboBox.setSelectedIndex(0);
        questionTextArea.setText("");
        optionAField.setText("");
        optionBField.setText("");
        optionCField.setText("");
        optionDField.setText("");
        correctOptionComboBox.setSelectedIndex(0);
        questionTextArea.requestFocus();
    }

    // Helper method to show success message
    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(frame, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // Helper method to show error message
    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}