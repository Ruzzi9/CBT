import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class AdminPage {
    public AdminPage() {
        JFrame frame = new JFrame("Admin Login");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 600);
        frame.setLocationRelativeTo(null);

        ImageIcon icon = new ImageIcon("C:\\Users\\user\\Desktop\\Pictures\\Saved Pictures\\book.png");
        frame.setIconImage(icon.getImage());

        BackgroundPanel backgroundPanel = new BackgroundPanel("C:\\Users\\user\\Desktop\\Pictures\\Saved Pictures\\admin7.jpg");
        backgroundPanel.setLayout(new BorderLayout());
        frame.setContentPane(backgroundPanel);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);

        // Top Panel: Welcome Label
        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        JLabel welcomeLabel = new JLabel("Welcome to the Admin Section");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 30));
        welcomeLabel.setForeground(Color.BLUE);
        topPanel.add(welcomeLabel);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Center Panel: Username and Password Fields
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridBagLayout());
        centerPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(usernameLabel, gbc);

        JTextField usernameField = new JTextField(15);
        gbc.gridx = 1;
        centerPanel.add(usernameField, gbc);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridx = 0;
        gbc.gridy = 1;
        centerPanel.add(passwordLabel, gbc);

        JPasswordField passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        centerPanel.add(passwordField, gbc);

        JButton loginButton = new JButton("Login");
        loginButton.setBackground(Color.BLUE);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusable(false);
        loginButton.setPreferredSize(new Dimension(200, 40));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        loginButton.addActionListener(e -> validateAdminLogin(frame, usernameField.getText(), new String(passwordField.getPassword())));
        centerPanel.add(loginButton, gbc);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Bottom Panel: Back Button
        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        JButton backButton = new JButton("Back");
        backButton.setFocusable(false);
        backButton.setBackground(Color.BLUE);
        backButton.setForeground(Color.WHITE);
        backButton.setPreferredSize(new Dimension(100, 40));
        backButton.addActionListener(e -> {
            frame.dispose();
            new WelcomePage();
        });
        bottomPanel.add(backButton);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        frame.add(mainPanel);
        frame.setVisible(true);
    }

    private void validateAdminLogin(JFrame frame, String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Username and password cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection connection = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/cbtexam", "root", "ANOTHERbanger999");
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM Admin WHERE username = ? AND pass_word = ?")) {

            statement.setString(1, username);
            statement.setString(2, password);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                JOptionPane.showMessageDialog(frame, "Login successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                frame.dispose();

                // ✅ CHANGED: Open AdminDashboard instead of AdminResultPage
                new AdminDashboard();
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid username or password!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}


class AdminResultPage {
    private JTable resultTable;
    private DefaultTableModel tableModel;

    public AdminResultPage() {
        JFrame frame = new JFrame("Admin - Student Results");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 650);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(new Color(240, 248, 255));

        try {
            ImageIcon icon = new ImageIcon("C:\\Users\\user\\Desktop\\Pictures\\Saved Pictures\\book.png");
            frame.setIconImage(icon.getImage());
        } catch (Exception e) {
            System.out.println("Icon not found");
        }

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(240, 248, 255));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title Panel
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(240, 248, 255));
        JLabel titleLabel = new JLabel("Student Examination Results");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(0, 0, 139));
        topPanel.add(titleLabel);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Table with better column headers
        String[] columnNames = {"Full Name", "Username", "Score", "Total Questions", "Mathematics", "English", "Biology", "Chemistry", "Physics"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };

        resultTable = new JTable(tableModel);
        resultTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        resultTable.setRowHeight(25);
        resultTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        resultTable.getTableHeader().setBackground(new Color(70, 130, 180));
        resultTable.getTableHeader().setForeground(Color.WHITE);
        resultTable.setSelectionBackground(new Color(173, 216, 230));

        JScrollPane tableScrollPane = new JScrollPane(resultTable);
        tableScrollPane.setBorder(BorderFactory.createLineBorder(new Color(70, 130, 180), 2));
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(240, 248, 255));

        JButton viewResultsButton = new JButton("Load Results");
        viewResultsButton.setBackground(new Color(34, 139, 34));
        viewResultsButton.setForeground(Color.WHITE);
        viewResultsButton.setFocusable(false);
        viewResultsButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        viewResultsButton.setPreferredSize(new Dimension(180, 45));
        viewResultsButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewResultsButton.addActionListener(e -> loadResults());
        buttonPanel.add(viewResultsButton);

        JButton backButton = new JButton("Back to Dashboard");
        backButton.setBackground(new Color(0, 0, 255));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusable(false);
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        backButton.setPreferredSize(new Dimension(200, 45));
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> {
            frame.dispose();
            new AdminDashboard();
        });
        buttonPanel.add(backButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        frame.add(mainPanel);
        frame.setVisible(true);

        // Auto-load results on opening
        loadResults();
    }

    private void loadResults() {
        String url = "jdbc:mysql://127.0.0.1:3306/cbtexam";
        String dbUsername = "root";
        String dbPassword = "ANOTHERbanger999";

        String query = "SELECT CONCAT(s.First_name, ' ', s.Last_name) AS full_name, " +
                "s.username, r.score, r.total_questions, " +
                "r.Mathematics, r.English, r.Biology, r.Chemistry, r.Physics " +
                "FROM students s " +
                "JOIN student_results r ON s.username = r.username " +
                "ORDER BY s.Last_name, s.First_name";

        try (Connection connection = DriverManager.getConnection(url, dbUsername, dbPassword);
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            tableModel.setRowCount(0);

            while (resultSet.next()) {
                String fullName = resultSet.getString("full_name");
                String username = resultSet.getString("username");
                String score = resultSet.getString("score");
                int totalQuestions = resultSet.getInt("total_questions");
                String math = resultSet.getString("Mathematics");
                String english = resultSet.getString("English");
                String biology = resultSet.getString("Biology");
                String chemistry = resultSet.getString("Chemistry");
                String physics = resultSet.getString("Physics");

                tableModel.addRow(new Object[]{
                        fullName,
                        username,
                        score,
                        totalQuestions,
                        math != null ? math : "-",
                        english != null ? english : "-",
                        biology != null ? biology : "-",
                        chemistry != null ? chemistry : "-",
                        physics != null ? physics : "-"
                });
            }

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(null,
                        "No results found in the database.",
                        "Information",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Database Error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}