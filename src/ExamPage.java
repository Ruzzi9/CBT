import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ExamPage {
    private JFrame frame;
    private JLabel questionLabel;
    private JRadioButton[] options;
    private ButtonGroup optionGroup;
    private JButton nextButton, previousButton, submitButton;
    private JLabel timerLabel;
    private JLabel questionsCounterLabel;
    private JLabel answeredQuestionsLabel;
    private JPanel questionButtonsPanel;
    private JPanel subjectButtonsPanel;

    private Map<String, List<Question>> questionsBySubject = new HashMap<>();
    private Map<String, String[]> selectedAnswersBySubject = new HashMap<>();
    private List<String> subjectsOrder = new ArrayList<>();

    private String currentSubject = "";
    private int questionIndex = 0;
    private String username;

    // Database connection constants
    private static final String DB_URL = "jdbc:mysql://127.0.0.1:3306/cbtexam";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "ANOTHERbanger999";

    public ExamPage(String username, List<String> selectedSubjects) {
        this.username = username;

        loadQuestions(selectedSubjects);

        if (questionsBySubject.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "No questions found for the selected subjects!\nPlease contact the administrator.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            // new StartExamPage(username);
            return;
        }

        currentSubject = subjectsOrder.get(0);

        initializeUI();
        startTimer();
        setButtonsFocusableFalse();
    }

    private void loadQuestions(List<String> selectedSubjects) {
        if (selectedSubjects == null || selectedSubjects.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No subjects selected!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        StringBuilder sql = new StringBuilder("SELECT * FROM questions WHERE subject IN (");
        for (int i = 0; i < selectedSubjects.size(); i++) {
            sql.append("?");
            if (i < selectedSubjects.size() - 1) {
                sql.append(", ");
            }
        }
        sql.append(") ORDER BY subject, id");

        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            statement = connection.prepareStatement(sql.toString());

            for (int i = 0; i < selectedSubjects.size(); i++) {
                statement.setString(i + 1, selectedSubjects.get(i));
            }

            resultSet = statement.executeQuery();

            while (resultSet.next()) {
                String questionText = resultSet.getString("question_text");
                String optionA = resultSet.getString("option_a");
                String optionB = resultSet.getString("option_b");
                String optionC = resultSet.getString("option_c");
                String optionD = resultSet.getString("option_d");
                String correctOption = resultSet.getString("correct_option");
                String subject = resultSet.getString("subject");

                if (questionText != null && !questionText.trim().isEmpty()) {
                    Question q = new Question(questionText, optionA, optionB, optionC, optionD, correctOption, subject);

                    questionsBySubject.computeIfAbsent(subject, k -> new ArrayList<>()).add(q);
                }
            }

            for (String subject : selectedSubjects) {
                List<Question> list = questionsBySubject.get(subject);
                if (list != null && !list.isEmpty()) {
                    selectedAnswersBySubject.put(subject, new String[list.size()]);
                    subjectsOrder.add(subject);
                }
            }

            System.out.println("Loaded questions for subjects: " + subjectsOrder);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Database Error: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (resultSet != null) resultSet.close();
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void initializeUI() {
        frame = new JFrame("CBT Exam System - Exam Page");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 650);
        frame.setLayout(new BorderLayout());
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(Color.WHITE);

        // === Top Panel with Subject Buttons, Timer, and Question Counter ===
        JPanel northWrapperPanel = new JPanel(new BorderLayout());
        northWrapperPanel.setBackground(Color.WHITE);

        // 1. Subject Buttons Panel
        subjectButtonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        subjectButtonsPanel.setBackground(new Color(230, 230, 250));
        subjectButtonsPanel.setBorder(BorderFactory.createTitledBorder("Subjects"));

        for (String subject : subjectsOrder) {
            JButton subjectBtn = new JButton(subject);
            subjectBtn.setFont(new Font("Arial", Font.BOLD, 14));
            subjectBtn.setFocusable(false);
            if (subject.equals(currentSubject)) {
                subjectBtn.setBackground(new Color(60, 179, 113));
                subjectBtn.setForeground(Color.WHITE);
            } else {
                subjectBtn.setBackground(Color.LIGHT_GRAY);
            }
            subjectBtn.addActionListener(e -> switchSubject(subject));
            subjectButtonsPanel.add(subjectBtn);
        }

        northWrapperPanel.add(subjectButtonsPanel, BorderLayout.NORTH);

        // 2. Timer and General Counter Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(70, 130, 180));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        timerLabel = new JLabel("Time Remaining: 10:00");
        timerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        timerLabel.setForeground(Color.WHITE);
        topPanel.add(timerLabel, BorderLayout.WEST);

        int totalQuestions = questionsBySubject.values().stream().mapToInt(List::size).sum();
        questionsCounterLabel = new JLabel("Question: 1/" + questionsBySubject.get(currentSubject).size() + " (Total: " + totalQuestions + ")");
        questionsCounterLabel.setFont(new Font("Arial", Font.BOLD, 18));
        questionsCounterLabel.setForeground(Color.WHITE);
        topPanel.add(questionsCounterLabel, BorderLayout.EAST);

        northWrapperPanel.add(topPanel, BorderLayout.SOUTH);
        frame.add(northWrapperPanel, BorderLayout.NORTH);

        // === Center Panel (Question + Options) ===
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);

        // Question Label: Centered text
        questionLabel = new JLabel("", SwingConstants.CENTER);
        questionLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        questionLabel.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 40));
        centerPanel.add(questionLabel, BorderLayout.NORTH);

        // Options Wrapper: Used to center the options panel's container
        JPanel optionsWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        optionsWrapper.setBackground(Color.WHITE);

        // Options Panel: Holds the option rows, achieving the offset-left look.
        JPanel optionsPanel = new JPanel();
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
        optionsPanel.setBackground(Color.WHITE);
        // Adjusted left padding to move options slightly further left
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 20)); // <-- Adjusted left padding

        options = new JRadioButton[4];
        optionGroup = new ButtonGroup();

        for (int i = 0; i < 4; i ++) {
            JPanel optionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            optionRow.setBackground(Color.WHITE);

            JLabel optionLetterLabel = new JLabel(String.valueOf((char)('A' + i )) + ".");
            optionLetterLabel.setFont(new Font("Arial", Font.BOLD, 16));
            optionLetterLabel.setPreferredSize(new Dimension(20, 20));

            options[i] = new JRadioButton();
            options[i].setFont(new Font("Arial", Font.PLAIN, 16));
            options[i].setBackground(Color.WHITE);
            options[i].setActionCommand(String.valueOf((char)('A' + i)));

            optionGroup.add(options[i]);

            optionRow.add(optionLetterLabel);
            optionRow.add(options[i]);

            options[i].setText("Option Text Placeholder");

            options[i].addActionListener(e -> saveAnswer());

            optionsPanel.add(optionRow);
        }

        optionsWrapper.add(optionsPanel);

        centerPanel.add(optionsWrapper, BorderLayout.CENTER);
        frame.add(centerPanel, BorderLayout.CENTER);

        // === Bottom Navigation ===
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(245, 245, 245));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        buttonPanel.setBackground(new Color(245, 245, 245));
        Dimension buttonSize = new Dimension(120, 40);

        previousButton = new JButton("Previous");
        previousButton.addActionListener(e -> navigateQuestion(-1));
        previousButton.setEnabled(false);
        previousButton.setPreferredSize(buttonSize);
        buttonPanel.add(previousButton);

        nextButton = new JButton("Next");
        nextButton.addActionListener(e -> navigateQuestion(1));
        nextButton.setPreferredSize(buttonSize);
        buttonPanel.add(nextButton);

        submitButton = new JButton("Submit");
        submitButton.addActionListener(e -> confirmSubmit());
        submitButton.setBackground(new Color(220, 53, 69));
        submitButton.setForeground(Color.WHITE);
        submitButton.setPreferredSize(buttonSize);
        buttonPanel.add(submitButton);

        bottomPanel.add(buttonPanel, BorderLayout.NORTH);

        totalQuestions = questionsBySubject.values().stream().mapToInt(List::size).sum();

        int totalAnswered = (int) selectedAnswersBySubject.values().stream()
                .flatMap(arr -> java.util.Arrays.stream(arr))
                .filter(ans -> ans != null)
                .count();
        answeredQuestionsLabel = new JLabel("Answered: " + totalAnswered + "/" + totalQuestions);
        answeredQuestionsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        answeredQuestionsLabel.setHorizontalAlignment(SwingConstants.CENTER);
        bottomPanel.add(answeredQuestionsLabel, BorderLayout.SOUTH);

        // === Question Navigation Buttons ===
        questionButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        questionButtonsPanel.setBackground(new Color(245, 245, 245));

        JScrollPane scrollPane = new JScrollPane(questionButtonsPanel);
        scrollPane.setPreferredSize(new Dimension(1000, 100));
        scrollPane.setBorder(null);
        bottomPanel.add(scrollPane, BorderLayout.CENTER);

        frame.add(bottomPanel, BorderLayout.SOUTH);

        updateQuestionNavigator();
        displayQuestion();
        frame.setVisible(true);
    }

    private void switchSubject(String newSubject) {
        if (newSubject.equals(currentSubject)) return;

        for (Component comp : subjectButtonsPanel.getComponents()) {
            if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                if (btn.getText().equals(newSubject)) {
                    btn.setBackground(new Color(60, 179, 113));
                    btn.setForeground(Color.WHITE);
                } else if (btn.getText().equals(currentSubject)) {
                    btn.setBackground(Color.LIGHT_GRAY);
                    btn.setForeground(Color.BLACK);
                }
            }
        }

        currentSubject = newSubject;
        questionIndex = 0;

        updateQuestionNavigator();
        displayQuestion();
    }

    private void updateQuestionNavigator() {
        questionButtonsPanel.removeAll();
        List<Question> currentList = questionsBySubject.get(currentSubject);
        if (currentList == null) return;

        String[] selected = selectedAnswersBySubject.get(currentSubject);

        for (int i = 0; i < currentList.size(); i++) {
            JButton qButton = new JButton(String.valueOf(i + 1));
            qButton.setFocusable(false);
            qButton.setPreferredSize(new Dimension(50, 35));
            int index = i;

            if (selected[i] != null) {
                qButton.setBackground(new Color(40, 167, 69));
                qButton.setForeground(Color.WHITE);
            } else {
                qButton.setBackground(null);
                qButton.setForeground(Color.BLACK);
            }

            qButton.addActionListener(e -> goToQuestion(index));
            questionButtonsPanel.add(qButton);
        }

        // Removed setBorder here

        questionButtonsPanel.revalidate();
        questionButtonsPanel.repaint();
    }

    private void displayQuestion() {
        List<Question> currentList = questionsBySubject.get(currentSubject);
        if (currentList == null || currentList.isEmpty()) return;

        Question q = currentList.get(questionIndex);
        String[] currentSelectedAnswers = selectedAnswersBySubject.get(currentSubject);

        // 🛑 FIX 1: Ensure the question text is set correctly.
        questionLabel.setText("<html><div style='text-align:center;'><b>Q" + (questionIndex + 1) + ".</b> " +
                q.getQuestionText() + "</div></html>");

        String[] opts = q.getOptions();
        optionGroup.clearSelection();

        for (int i = 0; i < opts.length; i++) {
            // 🛑 FIX 2: Ensure the option text is set correctly on the JRadioButton.
            options[i].setText(opts[i]);

            // Get the letter from the radio button's ActionCommand (A, B, C, D)
            String optionLetter = options[i].getActionCommand();

            // CRITICAL CHECK: Compare the saved letter (in the array)
            // against the radio button's letter (ActionCommand)
            if (currentSelectedAnswers[questionIndex] != null &&
                    currentSelectedAnswers[questionIndex].equals(optionLetter)) {
                options[i].setSelected(true); // Restore the selection
            } else {
                options[i].setSelected(false);
            }
        }

        questionsCounterLabel.setText("Question: " + (questionIndex + 1) + "/" + currentList.size());
        previousButton.setEnabled(questionIndex > 0 || subjectsOrder.indexOf(currentSubject) > 0);

        boolean isLastQuestionInSubject = questionIndex == currentList.size() - 1;
        int currentSubjectIndex = subjectsOrder.indexOf(currentSubject);
        boolean isLastSubject = currentSubjectIndex == subjectsOrder.size() - 1;

        if (isLastQuestionInSubject && isLastSubject) {
            nextButton.setEnabled(false);
        } else {
            nextButton.setEnabled(true);
        }

        int totalQuestions = questionsBySubject.values().stream().mapToInt(List::size).sum();
        int totalAnswered = (int) selectedAnswersBySubject.values().stream()
                .flatMap(arr -> java.util.Arrays.stream(arr))
                .filter(ans -> ans != null)
                .count();
        answeredQuestionsLabel.setText("Answered: " + totalAnswered + "/" + totalQuestions);
    }

    private void navigateQuestion(int direction) {
        List<Question> currentList = questionsBySubject.get(currentSubject);
        if (currentList == null) return;

        int nextIndex = questionIndex + direction;

        if (direction == 1) {
            if (nextIndex < currentList.size()) {
                questionIndex = nextIndex;
            } else {
                int currentSubjectIndex = subjectsOrder.indexOf(currentSubject);
                int nextSubjectIndex = currentSubjectIndex + 1;

                if (nextSubjectIndex < subjectsOrder.size()) {
                    switchSubject(subjectsOrder.get(nextSubjectIndex));
                    return;
                }
            }
        } else if (direction == -1) {
            if (nextIndex >= 0) {
                questionIndex = nextIndex;
            } else {
                int currentSubjectIndex = subjectsOrder.indexOf(currentSubject);
                int prevSubjectIndex = currentSubjectIndex - 1;

                if (prevSubjectIndex >= 0) {
                    String prevSubject = subjectsOrder.get(prevSubjectIndex);
                    switchSubject(prevSubject);
                    questionIndex = questionsBySubject.get(prevSubject).size() - 1;
                    return;
                }
            }
        }

        displayQuestion();
    }

    private void goToQuestion(int index) {
        questionIndex = index;
        displayQuestion();
    }

    private void saveAnswer() {
        String[] currentSelectedAnswers = selectedAnswersBySubject.get(currentSubject);
        if (currentSelectedAnswers == null) return;

        // 🛑 FIX: Use a local variable to store the selected option's ActionCommand (the letter)
        String selectedActionCommand = null;

        for (JRadioButton option : options) {
            if (option.isSelected()) {
                // The ActionCommand holds the letter (A, B, C, D) set in initializeUI()
                selectedActionCommand = option.getActionCommand();
                break;
            }
        }

        // Store the letter (A, B, C, or D) in the array
        currentSelectedAnswers[questionIndex] = selectedActionCommand;

        // Update the answered question counter label
        int totalQuestions = questionsBySubject.values().stream().mapToInt(List::size).sum();
        int totalAnswered = (int) selectedAnswersBySubject.values().stream()
                .flatMap(arr -> java.util.Arrays.stream(arr))
                .filter(ans -> ans != null)
                .count();
        answeredQuestionsLabel.setText("Answered: " + totalAnswered + "/" + totalQuestions);

        // Update the color of the question navigator button
        Component btn = questionButtonsPanel.getComponent(questionIndex);
        if (btn instanceof JButton) {
            if (selectedActionCommand != null) {
                btn.setBackground(new Color(40, 167, 69)); // Green for answered
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(null); // Default color for unanswered
                btn.setForeground(Color.BLACK);
            }
        }
    }

    private void confirmSubmit() {
        saveAnswer();

        int totalQuestions = questionsBySubject.values().stream().mapToInt(List::size).sum();
        int totalAnswered = (int) selectedAnswersBySubject.values().stream()
                .flatMap(arr -> java.util.Arrays.stream(arr))
                .filter(ans -> ans != null)
                .count();
        int unanswered = totalQuestions - totalAnswered;

        String message = "Are you sure you want to submit?\n\n" +
                "Answered: " + totalAnswered + "/" + totalQuestions;

        if (unanswered > 0) {
            message += "\nUnanswered: " + unanswered;
        }

        int confirm = JOptionPane.showConfirmDialog(frame, message,
                "Submit Exam", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            finishExam();
        }
    }

    private void finishExam() {
        int overallCorrect = 0;
        int overallTotal = 0;

        Map<String, String> subjectScores = new HashMap<>();

        for (String subject : subjectsOrder) {
            List<Question> questionList = questionsBySubject.get(subject);
            String[] selectedAnswers = selectedAnswersBySubject.get(subject); // This now holds the letter (A, B, C, D)

            if (questionList != null) {
                int subjectCorrect = 0;
                int subjectTotal = questionList.size();

                for (int i = 0; i < subjectTotal; i++) {
                    Question q = questionList.get(i);
                    String studentAnswerLetter = selectedAnswers[i]; // Renamed for clarity

                    // CHECK: Compare the saved letter (A, B, C, D) with the correct option letter
                    if (studentAnswerLetter != null &&
                            studentAnswerLetter.equalsIgnoreCase(q.getCorrectOption())) {
                        subjectCorrect++;
                    }
                }

                // --- Calculation and Mapping ---
                overallCorrect += subjectCorrect;
                overallTotal += subjectTotal;


                String mapKey = subject.toLowerCase().replace(" ", "_") + "_score";
                // The score is correctly calculated as Correct/Total
                subjectScores.put(mapKey, subjectCorrect + "/" + subjectTotal);
            }
        }

        // Overall percentage calculation (over 100)
        double percentage = (overallTotal == 0) ? 0 : (overallCorrect * 100.0) / overallTotal;

        // The logic in saveResultToDatabase is correct for dynamic insertion
        saveResultToDatabase(overallCorrect, overallTotal, percentage, subjectScores);

        JOptionPane.showMessageDialog(frame,
                "Exam submitted successfully!.",
                "Exam Complete", JOptionPane.INFORMATION_MESSAGE);

        frame.dispose();
        new LoginPage();
    }
    private void saveResultToDatabase(int scoreCorrect, int totalQuestions, double percentage, Map<String, String> subjectScores) {

        Map<String, String> columnMap = new HashMap<>();
        columnMap.put("mathematics_score", "Mathematics");
        columnMap.put("english_score", "English");
        columnMap.put("biology_score", "Biology");
        columnMap.put("chemistry_score", "Chemistry");
        columnMap.put("physics_score", "Physics");

        List<String> columnsToInsert = new ArrayList<>();
        List<String> valuePlaceholders = new ArrayList<>();

        columnsToInsert.add("username");
        valuePlaceholders.add("?");
        columnsToInsert.add("score");
        valuePlaceholders.add("?");
        columnsToInsert.add("total_questions");
        valuePlaceholders.add("?");


        List<String> subjectScoreValuesToBind = new ArrayList<>();

        for (Map.Entry<String, String> entry : subjectScores.entrySet()) {
            String mapKey = entry.getKey();

            if (columnMap.containsKey(mapKey) && entry.getValue() != null) {


                columnsToInsert.add(columnMap.get(mapKey));

                valuePlaceholders.add("?");

                subjectScoreValuesToBind.add(entry.getValue());
            }
        }


        String columnsList = String.join(", ", columnsToInsert);
        String valuesList = String.join(", ", valuePlaceholders);

        String query = "INSERT INTO student_results (" + columnsList + ") VALUES (" + valuesList + ")";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = connection.prepareStatement(query)) {

            int paramIndex = 1;

            stmt.setString(paramIndex++, username);
            stmt.setDouble(paramIndex++, percentage);
            stmt.setInt(paramIndex++, totalQuestions);

            for (String subjectScore : subjectScoreValuesToBind) {
                stmt.setString(paramIndex++, subjectScore);
            }

            stmt.executeUpdate();
            System.out.println("Results dynamically saved for attempted subjects for user: " + username);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame,
                    "Warning: Could not save results to database.\n" +
                            "Please contact admin.",
                    "Database Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    private void startTimer() {
        final int[] time = {10 * 60};

        Timer timer = new Timer(1000, e -> {
            time[0]--;
            int min = time[0] / 60;
            int sec = time[0] % 60;
            timerLabel.setText(String.format("Time Remaining: %02d:%02d", min, sec));

            if (time[0] <= 60) {
                timerLabel.setForeground(Color.RED);
            } else if (time[0] <= 300) {
                timerLabel.setForeground(Color.ORANGE);
            }

            if (time[0] <= 0) {
                ((Timer) e.getSource()).stop();

                finishExam(); // Saves result and closes window silently
            }
        });
        timer.start();
    }

    private void setButtonsFocusableFalse() {
        nextButton.setFocusable(false);
        previousButton.setFocusable(false);
        submitButton.setFocusable(false);
        for (JRadioButton option : options) {
            option.setFocusable(false);
        }
    }

    class Question {
        private final String questionText;
        private final String[] options;
        private final String correctOption;
        private final String subject;

        public Question(String q, String a, String b, String c, String d,
                        String correct, String subject) {
            this.questionText = q;
            this.options = new String[]{a, b, c, d};
            this.correctOption = correct;
            this.subject = subject;
        }

        public String getQuestionText() { return questionText; }
        public String[] getOptions() { return options; }
        public String getCorrectOption() { return correctOption; }
        public String getSubject() { return subject; }
    }
}