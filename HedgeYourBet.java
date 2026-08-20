import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import javax.swing.border.EmptyBorder;

public class HedgeYourBet extends JFrame {
    private JLabel questionLabel;
    private JCheckBox option1, option2, option3, option4, option5;
    private JButton submitButton;
    private JLabel scoreLabel;
    private JLabel feedbackLabel;
    private JLabel previousScoreLabel;
    private JLabel questionNumberLabel;
    private JPanel mainPanel;
    
    private String[][] questions = {
        {"What is the capital of France?", "Paris", "London", "Berlin", "Madrid"},
        {"What is the largest planet in our solar system?", "Jupiter", "Saturn", "Neptune", "Mars"},
        {"Which element has the chemical symbol 'O'?", "Oxygen", "Gold", "Silver", "Iron"},
        {"What is the fastest land animal?", "Cheetah", "Lion", "Leopard", "Tiger"},
        {"Which country is known as the Land of the Rising Sun?", "Japan", "China", "Korea", "Thailand"}
    };
    
    private int currentQuestion = 0;
    private int score = 0;
    private int totalQuestions = 5;
    private int previousScore = 0;
    private final String SCORE_FILE = "previous_score.txt";
    private final Color NAVY = new Color(15, 21, 91);
    private final Color PURPLE = new Color(91, 76, 230);
    private final Color PURPLE_HOVER = new Color(71, 57, 205);
    private final Color TEXT = new Color(40, 40, 55);
    
    public HedgeYourBet() {
        setTitle("Hedge Your Bet");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(246, 247, 252));
        setSize(680, 680);
        setLocationRelativeTo(null);
        
        // Load previous score from file
        loadPreviousScore();
        
        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(28, 34, 28, 34));

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        statsPanel.setOpaque(false);
        scoreLabel = createStatLabel("Score", "0");
        JLabel levelLabel = createStatLabel("Level", "1");
        questionNumberLabel = createStatLabel("Question", "1/" + totalQuestions);
        statsPanel.add(scoreLabel);
        statsPanel.add(levelLabel);
        statsPanel.add(questionNumberLabel);
        mainPanel.add(statsPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 48)));

        questionLabel = new JLabel("", SwingConstants.CENTER);
        questionLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        questionLabel.setForeground(TEXT);
        questionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(questionLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        JPanel optionsPanel = new JPanel(new GridLayout(3, 2, 12, 12));
        optionsPanel.setOpaque(false);
        
        option1 = new JCheckBox();
        option2 = new JCheckBox();
        option3 = new JCheckBox();
        option4 = new JCheckBox();
        option5 = new JCheckBox("E. All of the above");
        
        styleOption(option1);
        styleOption(option2);
        styleOption(option3);
        styleOption(option4);
        styleOption(option5);
        
        optionsPanel.add(option1);
        optionsPanel.add(option2);
        optionsPanel.add(option3);
        optionsPanel.add(option4);
        optionsPanel.add(option5);
        optionsPanel.add(new JLabel());
        optionsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(optionsPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 22)));
        
        submitButton = new JButton("Submit Answer");
        submitButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        submitButton.setForeground(Color.WHITE);
        submitButton.setBackground(NAVY);
        submitButton.setFocusPainted(false);
        submitButton.setBorderPainted(false);
        submitButton.setOpaque(true);
        submitButton.setPreferredSize(new Dimension(180, 42));
        submitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        submitButton.addActionListener(new SubmitButtonListener());
        mainPanel.add(submitButton);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 16)));
        
        feedbackLabel = new JLabel("", SwingConstants.CENTER);
        feedbackLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        feedbackLabel.setForeground(PURPLE);
        feedbackLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(feedbackLabel);
        
        JPanel cardWrapper = new JPanel(new BorderLayout());
        cardWrapper.setOpaque(false);
        cardWrapper.setBorder(new EmptyBorder(22, 22, 22, 22));
        cardWrapper.add(mainPanel, BorderLayout.CENTER);
        add(cardWrapper, BorderLayout.CENTER);
        
        // Load first question
        loadQuestion();
    }

    private JLabel createStatLabel(String title, String value) {
        JLabel label = new JLabel("<html><div style='text-align:center'><font size='2'>" + title
            + "</font><br><b>" + value + "</b></div></html>", SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setOpaque(true);
        label.setBackground(NAVY);
        label.setBorder(new EmptyBorder(7, 8, 7, 8));
        return label;
    }

    private void styleOption(JCheckBox option) {
        option.setFont(new Font("SansSerif", Font.BOLD, 15));
        option.setForeground(Color.WHITE);
        option.setBackground(PURPLE);
        option.setOpaque(true);
        option.setFocusPainted(false);
        option.setBorderPainted(false);
        option.setHorizontalAlignment(SwingConstants.CENTER);
        option.setBorder(new EmptyBorder(16, 8, 16, 8));
    }
    
    private void loadPreviousScore() {
        try {
            File file = new File(SCORE_FILE);
            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                String line = reader.readLine();
                if (line != null) {
                    previousScore = Integer.parseInt(line.trim());
                }
                reader.close();
            } else {
                previousScore = 0;
                // Create file with initial value
                saveScore(0);
            }
        } catch (Exception e) {
            previousScore = 0;
        }
    }
    
    private void saveScore(int scoreToSave) {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(SCORE_FILE));
            writer.write(String.valueOf(scoreToSave));
            writer.close();
        } catch (IOException e) {
            System.err.println("Error saving score: " + e.getMessage());
        }
    }
    
    private void loadQuestion() {
        if (currentQuestion < totalQuestions) {
            questionLabel.setText("Question " + (currentQuestion + 1) + ": " + 
                                questions[currentQuestion][0]);
            option1.setText("A. " + questions[currentQuestion][1]);
            option2.setText("B. " + questions[currentQuestion][2]);
            option3.setText("C. " + questions[currentQuestion][3]);
            option4.setText("D. " + questions[currentQuestion][4]);
            questionNumberLabel.setText("<html><div style='text-align:center'><font size='2'>Question</font><br><b>"
                + (currentQuestion + 1) + "/" + totalQuestions + "</b></div></html>");
            
            // Reset checkboxes
            option1.setSelected(false);
            option2.setSelected(false);
            option3.setSelected(false);
            option4.setSelected(false);
            option5.setSelected(false);
            feedbackLabel.setText("");
            submitButton.setEnabled(true);
        } else {
            showFinalResult();
        }
    }
    
    private class SubmitButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // Count selected boxes
            int selectedCount = 0;
            if (option1.isSelected()) selectedCount++;
            if (option2.isSelected()) selectedCount++;
            if (option3.isSelected()) selectedCount++;
            if (option4.isSelected()) selectedCount++;
            if (option5.isSelected()) selectedCount++;
            
            if (selectedCount == 0) {
                feedbackLabel.setText("Please select at least one answer!");
                return;
            }
            
            // Check if answer is correct
            boolean isCorrect = checkAnswer();
            int pointsEarned = 0;
            
            if (isCorrect) {
                if (selectedCount == 1) {
                    pointsEarned = 5;
                } else if (selectedCount == 2) {
                    pointsEarned = 2;
                } else {
                    pointsEarned = 1;
                }
                feedbackLabel.setText("Correct! +" + pointsEarned + " points");
            } else {
                if (selectedCount < 4) {
                    pointsEarned = 0;
                    feedbackLabel.setText("Incorrect. 0 points");
                } else {
                    pointsEarned = 1;
                    feedbackLabel.setText("Correct! +1 point (selected all four)");
                }
            }
            
            score += pointsEarned;
            updateScoreLabel();
            submitButton.setEnabled(false);
            
            // Move to next question after a delay
            Timer timer = new Timer(1500, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent evt) {
                    currentQuestion++;
                    loadQuestion();
                }
            });
            timer.setRepeats(false);
            timer.start();
        }
    }
    
    private boolean checkAnswer() {
        String correctAnswer = questions[currentQuestion][1];
        boolean selectedCorrect = false;

        if (option5.isSelected()) {
            return option1.isSelected() && option2.isSelected()
                && option3.isSelected() && option4.isSelected();
        }
        
        if (option1.isSelected() && option1.getText().contains(correctAnswer)) {
            selectedCorrect = true;
        }
        if (option2.isSelected() && option2.getText().contains(correctAnswer)) {
            selectedCorrect = true;
        }
        if (option3.isSelected() && option3.getText().contains(correctAnswer)) {
            selectedCorrect = true;
        }
        if (option4.isSelected() && option4.getText().contains(correctAnswer)) {
            selectedCorrect = true;
        }
        
        if (option1.isSelected() && option2.isSelected() && option3.isSelected() && option4.isSelected()) {
            return true;
        }
        
        // Check if all selected answers include the correct one
        // and none of the selected answers are incorrect
        if (selectedCorrect) {
            // Check if any selected answer is incorrect
            boolean hasIncorrect = false;
            if (option1.isSelected() && !option1.getText().contains(correctAnswer)) {
                hasIncorrect = true;
            }
            if (option2.isSelected() && !option2.getText().contains(correctAnswer)) {
                hasIncorrect = true;
            }
            if (option3.isSelected() && !option3.getText().contains(correctAnswer)) {
                hasIncorrect = true;
            }
            if (option4.isSelected() && !option4.getText().contains(correctAnswer)) {
                hasIncorrect = true;
            }
            return !hasIncorrect;
        }
        
        return false;
    }
    
    private void showFinalResult() {
        String message;
        if (score > 21) {
            message = "Fantastic!";
        } else if (score > 15) {
            message = "Very good";
        } else {
            message = "OK";
        }
        
        // Save the current score as previous score for next game
        saveScore(score);
        
        JOptionPane.showMessageDialog(this, 
            "Quiz Complete!\n\nYour current score: " + score + "/25\n" +
            "Previous score: " + previousScore + "\n" +
            "Rating: " + message + "\n\nTotal of 25 points possible.",
            "Quiz Results",
            JOptionPane.INFORMATION_MESSAGE);
        
        // Option to play again
        int response = JOptionPane.showConfirmDialog(this, 
            "Would you like to play again?", 
            "Play Again?", 
            JOptionPane.YES_NO_OPTION);
        
        if (response == JOptionPane.YES_OPTION) {
            // Update previous score to current score before resetting
            previousScore = score;
            currentQuestion = 0;
            score = 0;
            updateScoreLabel();
            loadQuestion();
        } else {
            System.exit(0);
        }
    }

    private void updateScoreLabel() {
        scoreLabel.setText("<html><div style='text-align:center'><font size='2'>Score</font><br><b>"
            + score + "</b></div></html>");
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new HedgeYourBet().setVisible(true);
            }
        });
    }
}