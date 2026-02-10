import com.opencsv.CSVWriter;

import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Panel displays after a game has concluded
 * Displays the game outcome
 * Writes the results to file (if human was guessing)
 *
 * TODO: Refactor the setGameResults method. Leave the rest of this file unchanged.
 */
public class GameOverPanel extends JPanel {

    private GameResult gameResult;
    private ResultsDisplay resultsDisplay;

    public GameOverPanel(JPanel cardsPanel){
        this.gameResult = null;
        this.resultsDisplay = new ResultsDisplay();
        this.setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));

        addTitleLabel();
        addSpacing(20);
        resultsDisplay.addToPanel(this);
        addSpacing(60);
        addButtonPanel(cardsPanel);
    }
    
    private void addTitleLabel() {
        JLabel title = new JLabel("Game Finished");
        addCenteredComponent(title);
    }
    
    private void addButtonPanel(JPanel cardsPanel) {
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(createPlayAgainButton(cardsPanel));
        buttonPanel.add(createBackToHomeButton(cardsPanel));
        addCenteredComponent(buttonPanel);
    }
    
    private JButton createPlayAgainButton(JPanel cardsPanel) {
        JButton restart = new JButton("Play Again");
        restart.addActionListener(e -> {
            // See itemStateChanged in https://docs.oracle.com/javase/tutorial/uiswing/examples/layout/CardLayoutDemoProject/src/layout/CardLayoutDemo.java
            CardLayout cardLayout = (CardLayout) cardsPanel.getLayout();
            String screenName = (gameResult == null || gameResult.humanWasPlaying ?
                    ScreenID.HUMAN_PLAY.name() : ScreenID.COMPUTER_PLAY_LAUNCH.name());
            cardLayout.show(cardsPanel, screenName);
        });
        return restart;
    }
    
    private JButton createBackToHomeButton(JPanel cardsPanel) {
        JButton quit = new JButton("Back to Home");
        quit.addActionListener(e -> {
            // See itemStateChanged in https://docs.oracle.com/javase/tutorial/uiswing/examples/layout/CardLayoutDemoProject/src/layout/CardLayoutDemo.java
            CardLayout cardLayout = (CardLayout) cardsPanel.getLayout();
            cardLayout.show(cardsPanel, ScreenID.HOME.name());
        });
        return quit;
    }
    
    private void addCenteredComponent(JComponent component) {
        this.add(component);
        component.setAlignmentX(Component.CENTER_ALIGNMENT);
    }
    
    private void addSpacing(int height) {
        this.add(Box.createRigidArea(new Dimension(0, height)));
    }

    /**
     * Sets the game results, updates the UI, and saves results to the log file (if human was playing)
     */
    public void setGameResults(GameResult result){
        this.gameResult = result;
        resultsDisplay.updateDisplay(result);
        
        if(result.humanWasPlaying){
            saveGameStats(result);
        }
    }
    
    private void saveGameStats(GameResult result) {
        try(CSVWriter writer = new CSVWriter(new FileWriter(StatsFile.FILENAME, true))) {
            String [] record = createStatsRecord(result);
            writer.writeNext(record);
        } catch (IOException e) {
            // NOTE: In a full implementation, we would log this error and possibly alert the user
            // NOTE: For this project, you do not need unit tests for handling this exception.
        }
    }
    
    private String[] createStatsRecord(GameResult result) {
        String [] record = new String[2];
        record[0] = LocalDateTime.now().toString();
        record[1] = Integer.toString(result.numGuesses);
        return record;
    }
    
    private class ResultsDisplay {
        private JLabel answerTxt;
        private JLabel numGuessesTxt;
        
        private ResultsDisplay() {
            answerTxt = new JLabel("The answer was ___.");
            numGuessesTxt = new JLabel("It took ___ ___ guesses.");
        }
        
        private void addToPanel(JPanel panel) {
            panel.add(answerTxt);
            answerTxt.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(numGuessesTxt);
            numGuessesTxt.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        
        private void updateDisplay(GameResult result) {
            answerTxt.setText(formatAnswerText(result.correctValue));
            numGuessesTxt.setText(formatNumGuessesText(result.humanWasPlaying, result.numGuesses));
        }
        
        private String formatAnswerText(int correctValue) {
            return "The answer was " + correctValue + ".";
        }
        
        private String formatNumGuessesText(boolean humanWasPlaying, int numGuesses) {
            if(numGuesses == 1){
                return (humanWasPlaying ? "You" : "I") + " guessed it on the first try!";
            }
            else {
                return "It took " + (humanWasPlaying ? "you" : "me") + " " + numGuesses + " guesses.";
            }
        }
    }
}
