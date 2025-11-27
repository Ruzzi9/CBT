import javax.swing.*;
import java.awt.*;

public class AdminDashboard {
    private JFrame frame;

    public AdminDashboard() {
        frame = new JFrame("Admin Dashboard");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 600);
        frame.setLocationRelativeTo(null);

        BackgroundPanel backgroundPanel = new BackgroundPanel("C:\\Users\\user\\Desktop\\Pictures\\Saved Pictures\\admin7.jpg");
        backgroundPanel.setLayout(new BorderLayout());
        frame.setContentPane(backgroundPanel);

        // Set icon
        try {
            ImageIcon icon = new ImageIcon("C:\\Users\\user\\Desktop\\Pictures\\Saved Pictures\\book.png");
            frame.setIconImage(icon.getImage());
        } catch (Exception e) {
            System.out.println("Icon not found");
        }

        // Main Panel with background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Light blue gradient background
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(173, 216, 230),
                        0, getHeight(), new Color(135, 206, 250)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());

        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(40, 20, 40, 20));

        JLabel titleLabel = new JLabel("Admin Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        titleLabel.setForeground(new Color(0, 0, 139)); // Dark blue
        titlePanel.add(titleLabel);

        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // Center Panel - Buttons
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Dimension buttonSize = new Dimension(250, 50);

        JButton addQuestionBtn = createStyledButton("Add Question", buttonSize);
        addQuestionBtn.addActionListener(e -> {
            frame.dispose();
            new AddQuestionPage();
        });
        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(addQuestionBtn, gbc);

        // View Results Button
        JButton viewResultsBtn = createStyledButton("View Results", buttonSize);
        viewResultsBtn.addActionListener(e -> {
            frame.dispose();
            new AdminResultPage();
        });
        gbc.gridy = 1;
        centerPanel.add(viewResultsBtn, gbc);

        // View Bar Chart Button
        JButton viewBarChartBtn = createStyledButton("View Bar Chart", buttonSize);
        viewBarChartBtn.addActionListener(e -> {
            frame.dispose();
           new AdminBarChartPage(); // You'll need to create this class
        });
        gbc.gridy = 2;
        centerPanel.add(viewBarChartBtn, gbc);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Bottom Panel - Back Button
        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 30, 20));

        JButton backButton = createStyledButton("Back", new Dimension(150, 45));
        backButton.setBackground(new Color(220, 53, 69)); // Red color
        backButton.addActionListener(e -> {
            frame.dispose();
            new AdminPage();
        });
        bottomPanel.add(backButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        frame.add(mainPanel);
        frame.setVisible(true);
    }

    // Helper method to create styled buttons
    private JButton createStyledButton(String text, Dimension size) {
        JButton button = new JButton(text);
        button.setPreferredSize(size);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setBackground(new Color(0, 0, 255)); // Blue
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(0, 0, 200));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (text.equals("Back")) {
                    button.setBackground(new Color(220, 53, 69));
                } else {
                    button.setBackground(new Color(0, 0, 255));
                }
            }
        });

        return button;
    }
}