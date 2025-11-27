import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class AdminBarChartPage {
    private JFrame frame;
    private Map<String, Integer> performanceData;

    public AdminBarChartPage() {
        frame = new JFrame("Admin - Student Performance Chart");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 700);
        frame.setLocationRelativeTo(null);

        // Set icon
        try {
            ImageIcon icon = new ImageIcon("C:\\Users\\user\\Desktop\\Pictures\\Saved Pictures\\book.png");
            frame.setIconImage(icon.getImage());
        } catch (Exception e) {
            System.out.println("Icon not found");
        }

        // Initialize performance data
        performanceData = new HashMap<>();
        performanceData.put("0-39", 0);
        performanceData.put("40-49", 0);
        performanceData.put("50-59", 0);
        performanceData.put("60-69", 0);
        performanceData.put("70-100", 0);

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(240, 248, 255));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(240, 248, 255));
        JLabel titleLabel = new JLabel("Student Performance Analysis");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(new Color(0, 0, 139));
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // Load data from database
        loadPerformanceData();

        // Chart Panel
        ChartPanel chartPanel = new ChartPanel();
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 130, 180), 3),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        mainPanel.add(chartPanel, BorderLayout.CENTER);

        // Bottom Panel with Statistics and Back Button
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(240, 248, 255));

        // Statistics Panel
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        statsPanel.setBackground(new Color(240, 248, 255));

        int totalStudents = performanceData.values().stream().mapToInt(Integer::intValue).sum();

        JLabel statsLabel = new JLabel("Total Students: " + totalStudents);
        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        statsLabel.setForeground(new Color(0, 0, 139));
        statsPanel.add(statsLabel);

        // Show highest performance range
        String highestRange = "";
        int maxCount = 0;
        for (Map.Entry<String, Integer> entry : performanceData.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                highestRange = entry.getKey();
            }
        }

        // ✅ FIXED: Declare highestLabel outside the if block
        JLabel highestLabel = new JLabel("Most Common Range: " + highestRange + "% (" + maxCount + " students)");
        highestLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        highestLabel.setForeground(new Color(34, 139, 34));

        if (totalStudents > 0) {
            statsPanel.add(highestLabel);
        }

        bottomPanel.add(statsPanel, BorderLayout.NORTH);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        buttonPanel.setBackground(new Color(240, 248, 255));

        JButton refreshButton = new JButton("Refresh Data");
        styleButton(refreshButton, new Color(34, 139, 34), new Dimension(180, 50));
        refreshButton.addActionListener(e -> {
            loadPerformanceData();
            chartPanel.repaint();
            frame.revalidate();

            // Update statistics
            int newTotal = performanceData.values().stream().mapToInt(Integer::intValue).sum();
            statsLabel.setText("Total Students: " + newTotal);

            String newHighestRange = "";
            int newMaxCount = 0;
            for (Map.Entry<String, Integer> entry : performanceData.entrySet()) {
                if (entry.getValue() > newMaxCount) {
                    newMaxCount = entry.getValue();
                    newHighestRange = entry.getKey();
                }
            }
            if (newTotal > 0) {
                highestLabel.setText("Most Common Range: " + newHighestRange + "% (" + newMaxCount + " students)");
            }
        });
        buttonPanel.add(refreshButton);

        JButton backButton = new JButton("Back to Dashboard");
        styleButton(backButton, new Color(70, 130, 180), new Dimension(200, 50));
        backButton.addActionListener(e -> {
            frame.dispose();
            new AdminDashboard();
        });
        buttonPanel.add(backButton);

        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        frame.add(mainPanel);
        frame.setVisible(true);
    }

    private void loadPerformanceData() {
        // Reset counts
        performanceData.put("0-39", 0);
        performanceData.put("40-49", 0);
        performanceData.put("50-59", 0);
        performanceData.put("60-69", 0);
        performanceData.put("70-100", 0);

        String url = "jdbc:mysql://127.0.0.1:3306/cbtexam";
        String dbUsername = "root";
        String dbPassword = "ANOTHERbanger999";

        // Query to get all student scores from student_results table
        String query = "SELECT score, total_questions FROM student_results";

        try (Connection connection = DriverManager.getConnection(url, dbUsername, dbPassword);
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            int recordCount = 0;
            while (resultSet.next()) {
                String scoreStr = resultSet.getString("score");
                int totalQuestions = resultSet.getInt("total_questions");

                System.out.println("Processing record: score=" + scoreStr + ", total=" + totalQuestions);

                if (scoreStr != null && !scoreStr.trim().isEmpty()) {
                    double percentage = 0;

                    // Check if score is in "X/Y" format (e.g., "25/30")
                    if (scoreStr.contains("/")) {
                        String[] parts = scoreStr.split("/");
                        try {
                            int scored = Integer.parseInt(parts[0].trim());
                            int total = Integer.parseInt(parts[1].trim());

                            // Calculate percentage
                            if (total > 0) {
                                percentage = (scored * 100.0) / total;
                            }
                        } catch (NumberFormatException e) {
                            System.err.println("Error parsing score format X/Y: " + scoreStr);
                            continue;
                        }
                    }
                    // Check if score is already a percentage number (e.g., "85.5" or "85")
                    else {
                        try {
                            percentage = Double.parseDouble(scoreStr.trim());
                        } catch (NumberFormatException e) {
                            System.err.println("Error parsing score as percentage: " + scoreStr);
                            continue;
                        }
                    }

                    System.out.println("Calculated percentage: " + percentage + "%");

                    // Categorize into performance ranges
                    if (percentage < 40) {
                        performanceData.put("0-39", performanceData.get("0-39") + 1);
                    } else if (percentage >= 40 && percentage < 50) {
                        performanceData.put("40-49", performanceData.get("40-49") + 1);
                    } else if (percentage >= 50 && percentage < 60) {
                        performanceData.put("50-59", performanceData.get("50-59") + 1);
                    } else if (percentage >= 60 && percentage < 70) {
                        performanceData.put("60-69", performanceData.get("60-69") + 1);
                    } else if (percentage >= 70) {
                        performanceData.put("70-100", performanceData.get("70-100") + 1);
                    }

                    recordCount++;
                }
            }

            System.out.println("Total records processed: " + recordCount);
            System.out.println("Performance data loaded: " + performanceData);

            if (recordCount == 0) {
                JOptionPane.showMessageDialog(frame,
                        "No student results found in the database.\n" +
                                "Students need to complete exams first.",
                        "No Data", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame,
                    "Database Error: " + e.getMessage() +
                            "\n\nPlease ensure:\n" +
                            "1. MySQL server is running\n" +
                            "2. Database 'cbtexam' exists\n" +
                            "3. Table 'student_results' exists with 'score' column",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void styleButton(JButton button, Color bgColor, Dimension size) {
        button.setPreferredSize(size);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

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

    // Custom panel to draw the bar chart
    class ChartPanel extends JPanel {
        private final Color[] barColors = {
                new Color(220, 53, 69),   // Red for 0-39
                new Color(255, 193, 7),   // Yellow for 40-49
                new Color(255, 152, 0),   // Orange for 50-59
                new Color(76, 175, 80),   // Green for 60-69
                new Color(33, 150, 243)   // Blue for 70-100
        };

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int padding = 60;
            int labelPadding = 30;

            // Chart dimensions
            int chartWidth = width - 2 * padding;
            int chartHeight = height - 2 * padding;

            // Draw chart background
            g2d.setColor(new Color(250, 250, 250));
            g2d.fillRect(padding, padding, chartWidth, chartHeight);

            // Draw axes
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));
            // Y-axis
            g2d.drawLine(padding, padding, padding, height - padding);
            // X-axis
            g2d.drawLine(padding, height - padding, width - padding, height - padding);

            // Get max value for scaling
            int maxValue = performanceData.values().stream().mapToInt(Integer::intValue).max().orElse(10);
            if (maxValue == 0) maxValue = 10; // Prevent division by zero

            // Y-axis labels (Number of Students)
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
            for (int i = 0; i <= 5; i++) {
                int y = height - padding - (i * chartHeight / 5);
                int value = (maxValue * i) / 5;
                g2d.drawString(String.valueOf(value), padding - 35, y + 5);

                // Grid lines
                g2d.setColor(new Color(200, 200, 200));
                g2d.drawLine(padding, y, width - padding, y);
                g2d.setColor(Color.BLACK);
            }

            // Y-axis title
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2d.drawString("Number of Students", 10, padding - 10);

            // X-axis title
            g2d.drawString("Performance Range (%)", width / 2 - 80, height - 10);

            // Draw bars
            String[] ranges = {"0-39", "40-49", "50-59", "60-69", "70-100"};
            int barWidth = chartWidth / (ranges.length + 1);
            int barSpacing = barWidth / 6;

            for (int i = 0; i < ranges.length; i++) {
                int count = performanceData.get(ranges[i]);
                int barHeight = (int) ((count * chartHeight) / (double) maxValue);

                int x = padding + (i + 1) * barWidth - barWidth / 2 + barSpacing / 2;
                int y = height - padding - barHeight;

                // Draw bar with gradient
                GradientPaint gradient = new GradientPaint(
                        x, y, barColors[i],
                        x, height - padding, barColors[i].darker()
                );
                g2d.setPaint(gradient);
                g2d.fillRect(x, y, barWidth - barSpacing, barHeight);

                // Draw bar outline
                g2d.setColor(barColors[i].darker());
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRect(x, y, barWidth - barSpacing, barHeight);

                // Draw count on top of bar
                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
                String countStr = String.valueOf(count);
                int strWidth = g2d.getFontMetrics().stringWidth(countStr);
                g2d.drawString(countStr, x + (barWidth - barSpacing - strWidth) / 2, y - 5);

                // Draw range label
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 13));
                String label = ranges[i] + "%";
                int labelWidth = g2d.getFontMetrics().stringWidth(label);
                g2d.drawString(label, x + (barWidth - barSpacing - labelWidth) / 2, height - padding + 20);
            }

            // Draw legend
            int legendX = width - padding - 150;
            int legendY = padding + 20;
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2d.drawString("Grade Legend:", legendX, legendY);

            String[] grades = {"Fail", "Pass", "Credit", "Good", "Excellent"};
            for (int i = 0; i < ranges.length; i++) {
                g2d.setColor(barColors[i]);
                g2d.fillRect(legendX, legendY + 20 + (i * 25), 15, 15);
                g2d.setColor(Color.BLACK);
                g2d.drawString(ranges[i] + "% - " + grades[i], legendX + 20, legendY + 32 + (i * 25));
            }
        }
    }
}