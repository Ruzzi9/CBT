import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.sql.*;
import java.util.ArrayList;

import javax.imageio.ImageIO;

public class StartExamPage {
    private JFrame frame;
    private JLabel profilePictureLabel;
    private JLabel nameLabel;
    private JLabel usernameLabel;
    private JComboBox<String> subjectBox1, subjectBox2, subjectBox3;
    private ArrayList<String> availableSubjects = new ArrayList<>();

    public StartExamPage(String username) {
        // create frame
        frame = new JFrame("CBT Exam System - Start Exam");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1060, 650);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(new Color(173, 216, 230));
        frame.setLayout(new BorderLayout());

        // header (full width)
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(188, 224, 239)); // pale blue
        header.setBorder(new EmptyBorder(14, 10, 14, 10));
        JLabel title = new JLabel("Welcome to the Exam Portal", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        header.add(title, BorderLayout.CENTER);
        frame.add(header, BorderLayout.NORTH);

        // center area: left profile and right info + subjects
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(new Color(173, 216, 230));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(12, 12, 12, 12);
        c.fill = GridBagConstraints.BOTH;

        // LEFT: profile picture card (large white box with titled border)
        JPanel leftCard = new JPanel(new BorderLayout());
        leftCard.setBackground(Color.WHITE);
        leftCard.setPreferredSize(new Dimension(350, 420));
        leftCard.setBorder(createTitledBorder("Profile Picture"));
        profilePictureLabel = new JLabel("Loading...", SwingConstants.CENTER);
        profilePictureLabel.setPreferredSize(new Dimension(300, 300));
        leftCard.add(profilePictureLabel, BorderLayout.CENTER);

        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 0.34;
        c.weighty = 1.0;
        center.add(leftCard, c);

        // RIGHT: a vertical box containing Student Info card then Subjects card
        JPanel rightColumn = new JPanel();
        rightColumn.setLayout(new BoxLayout(rightColumn, BoxLayout.Y_AXIS));
        rightColumn.setBackground(new Color(173, 216, 230));
        rightColumn.setPreferredSize(new Dimension(660, 420));

        // Student Info card (white)
        JPanel infoCard = new JPanel(new GridBagLayout());
        infoCard.setBackground(Color.WHITE);
        infoCard.setBorder(createSectionBorder("Student Information"));
        GridBagConstraints ic = new GridBagConstraints();
        ic.insets = new Insets(6, 8, 6, 8);
        ic.gridx = 0;
        ic.gridy = 0;
        ic.anchor = GridBagConstraints.CENTER;

        nameLabel = new JLabel("Full Name: Loading...");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nameLabel.setHorizontalAlignment(SwingConstants.CENTER);

        usernameLabel = new JLabel("Username: " + username);
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameLabel.setForeground(new Color(0, 51, 102));
        usernameLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Place name and username centered
        ic.gridy = 0;
        infoCard.add(nameLabel, ic);
        ic.gridy = 1;
        infoCard.add(Box.createVerticalStrut(8), ic);
        ic.gridy = 2;
        infoCard.add(usernameLabel, ic);

        rightColumn.add(infoCard);
        rightColumn.add(Box.createRigidArea(new Dimension(0, 12)));

        // Subjects card (white) with labels on left and big comboboxes on right
        JPanel subjectsCard = new JPanel(new GridBagLayout());
        subjectsCard.setBackground(Color.WHITE);
        subjectsCard.setBorder(createSectionBorder("Select Subjects"));

        GridBagConstraints sc = new GridBagConstraints();
        sc.insets = new Insets(8, 16, 8, 16);
        sc.fill = GridBagConstraints.HORIZONTAL;

        // load subjects from DB
        loadSubjectsFromDatabase();

        String[] defaultSubjects = availableSubjects.isEmpty() ? new String[] {"Select Subject"} :
                concatSelect(availableSubjects);

        JLabel s1Label = new JLabel("Subject 1:");
        s1Label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sc.gridx = 0; sc.gridy = 0; sc.weightx = 0.25;
        subjectsCard.add(s1Label, sc);

        subjectBox1 = new JComboBox<>(defaultSubjects);
        subjectBox1.setPreferredSize(new Dimension(360, 34));
        sc.gridx = 1; sc.gridy = 0; sc.weightx = 0.75;
        subjectsCard.add(subjectBox1, sc);

        JLabel s2Label = new JLabel("Subject 2:");
        s2Label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sc.gridx = 0; sc.gridy = 1;
        subjectsCard.add(s2Label, sc);

        subjectBox2 = new JComboBox<>(defaultSubjects);
        subjectBox2.setPreferredSize(new Dimension(360, 34));
        sc.gridx = 1; sc.gridy = 1;
        subjectsCard.add(subjectBox2, sc);

        JLabel s3Label = new JLabel("Subject 3:");
        s3Label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sc.gridx = 0; sc.gridy = 2;
        subjectsCard.add(s3Label, sc);

        subjectBox3 = new JComboBox<>(defaultSubjects);
        subjectBox3.setPreferredSize(new Dimension(360, 34));
        sc.gridx = 1; sc.gridy = 2;
        subjectsCard.add(subjectBox3, sc);

        rightColumn.add(subjectsCard);

        c.gridx = 1;
        c.gridy = 0;
        c.weightx = 0.66;
        c.weighty = 1.0;
        center.add(rightColumn, c);

        frame.add(center, BorderLayout.CENTER);

        // Bottom: large centered Start Exam button (blue)
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setBackground(new Color(173, 216, 230));
        JButton startButton = new JButton("Start Exam");
        startButton.setPreferredSize(new Dimension(220, 46));
        startButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        startButton.setBackground(new Color(10, 96, 210));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setBorder(new LineBorder(new Color(6, 60, 134), 2));
        startButton.addActionListener(e -> handleStartExam(username));

        bottom.add(startButton);
        bottom.setBorder(new EmptyBorder(12,12,18,12));
        frame.add(bottom, BorderLayout.SOUTH);

        // fetch and display user info/picture
        fetchUserData(username);

        frame.setVisible(true);
    }

    // helper: create titled border for left card (Profile Picture)
    private TitledBorder createTitledBorder(String title) {
        TitledBorder tb = BorderFactory.createTitledBorder(new LineBorder(Color.GRAY, 2, true), title,
                TitledBorder.CENTER, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14));
        tb.setTitleColor(Color.DARK_GRAY);
        return tb;
    }

    // helper: create section border for info/subjects
    private CompoundBorder createSectionBorder(String title) {
        TitledBorder tb = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY,1), title,
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 13));
        tb.setTitleColor(Color.DARK_GRAY);
        return BorderFactory.createCompoundBorder(new EmptyBorder(8,8,8,8), tb);
    }

    // load subjects from DB into availableSubjects list
    private void loadSubjectsFromDatabase() {
        availableSubjects.clear();
        // If your questions table has subject values, this grabs distinct ones
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/cbtexam", "root", "ANOTHERbanger999");
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT DISTINCT subject FROM questions")) {

            while (rs.next()) {
                String sub = rs.getString("subject");
                if (sub != null && !sub.trim().isEmpty()) availableSubjects.add(sub);
            }
        } catch (Exception ex) {
            // if DB load fails, fallback to default list
            availableSubjects.clear();
            availableSubjects.add("English");
            availableSubjects.add("Mathematics");
            availableSubjects.add("Physics");
            availableSubjects.add("Chemistry");
            availableSubjects.add("Biology");
        }
    }

    // fetch user name and profile picture
    private void fetchUserData(String username) {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/cbtexam", "root", "ANOTHERbanger999");
             PreparedStatement ps = conn.prepareStatement("SELECT First_Name, Last_Name, profile_picture FROM students WHERE username = ?")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String first = rs.getString("First_Name");
                String last = rs.getString("Last_Name");
                if (first == null) first = "";
                if (last == null) last = "";
                nameLabel.setText("<html><div style='text-align:center'>Full Name: <b>" + escapeHtml(first + " " + last) + "</b></div></html>");
                usernameLabel.setText("Username: " + username);

                byte[] imageBytes = rs.getBytes("profile_picture");
                if (imageBytes != null && imageBytes.length > 10) {
                    try {
                        BufferedImage img = ImageIO.read(new ByteArrayInputStream(imageBytes));
                        if (img != null) {
                            Image scaled = img.getScaledInstance(250, 250, Image.SCALE_SMOOTH);
                            profilePictureLabel.setIcon(new ImageIcon(scaled));
                            profilePictureLabel.setText(null);
                        } else {
                            profilePictureLabel.setText("Invalid image");
                        }
                    } catch (Exception ex) {
                        profilePictureLabel.setText("Image error");
                    }
                } else {
                    profilePictureLabel.setText("No Image");
                }
            } else {
                nameLabel.setText("Full Name: Unknown");
                usernameLabel.setText("Username: " + username);
                profilePictureLabel.setText("No Image");
            }
        } catch (Exception e) {
            e.printStackTrace();
            // keep placeholder
        }
    }

    // validate selections and open ExamPage
    private void handleStartExam(String username) {
        // 1. Perform the DB Check: If true, block the exam.
        if (hasTakenExam(username)) {
            JOptionPane.showMessageDialog(
                    frame,
                    "You have already taken the exam.",
                    "Exam Already Taken",
                    JOptionPane.WARNING_MESSAGE
            );
            return; // Stop execution
        }
        String s1 = subjectBox1.getSelectedItem() == null ? "" : subjectBox1.getSelectedItem().toString();
        String s2 = subjectBox2.getSelectedItem() == null ? "" : subjectBox2.getSelectedItem().toString();
        String s3 = subjectBox3.getSelectedItem() == null ? "" : subjectBox3.getSelectedItem().toString();

        if (s1.isEmpty() || s2.isEmpty() || s3.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please select all 3 subjects.", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (s1.equals(s2) || s1.equals(s3) || s2.equals(s3)) {
            JOptionPane.showMessageDialog(frame, "Please choose three different subjects.", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ArrayList<String> selected = new ArrayList<>();
        selected.add(s1);
        selected.add(s2);
        selected.add(s3);

        // show confirmation then open exam
        JOptionPane.showMessageDialog(frame, "Subjects Selected: " + selected, "Starting Exam", JOptionPane.INFORMATION_MESSAGE);
        frame.dispose();
        new ExamPage(username, selected); // Make sure ExamPage has constructor (String, List<String>)
    }
    public boolean hasTakenExam(String username) {
        // Query to count the number of records for the given username
        String query = "SELECT COUNT(*) FROM student_results WHERE username = ?";

        // Use your existing database constants for connection
        final String DB_URL = "jdbc:mysql://127.0.0.1:3306/cbtexam";
        final String DB_USER = "root";
        final String DB_PASSWORD = "ANOTHERbanger999";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    // If the count (first column) is > 0, the student has a previous record.
                    return resultSet.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            // Log the error but treat it as though they haven't taken it, or notify the user.
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Database Check Error: Could not verify exam status.", "Error", JOptionPane.ERROR_MESSAGE);
            // Returning false here means they are allowed to proceed if the check fails.
            return false;
        }
        return false;
    }

    // small helper to build combo contents with "Select Subject" first
    private String[] concatSelect(ArrayList<String> list) {
        String[] arr = new String[list.size() + 1];
        arr[0] = "Select Subject";
        for (int i = 0; i < list.size(); i++) arr[i + 1] = list.get(i);
        return arr;
    }

    // escape HTML for label safety
    private String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
