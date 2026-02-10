import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/**
 * UI screen for when the computer is guessing a number
 *
 * Displays the computer's guesses and processes human's answers
 * Tracks the computer's guesses
 *
 * TODO: refactor this class
 */
public class ComputerGuessesPanel extends JPanel {

    private int numGuesses;
    private int lastGuess;

    // upperBound and lowerBound track the computer's knowledge about the correct number
    // They are updated after each guess is made
    private int upperBound; // correct number is <= upperBound
    private int lowerBound; // correct number is >= lowerBound

    public ComputerGuessesPanel(JPanel cardsPanel, Consumer<GameResult> gameFinishedCallback){
        resetGame();

        this.setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));

        JLabel guessMessage = new JLabel("I guess ___.");
        guessMessage.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.add(guessMessage);
        guessMessage.setAlignmentX(Component.CENTER_ALIGNMENT);

        this.add(Box.createRigidArea(new Dimension(0, 40)));

        JLabel prompt = new JLabel("Your number is...");
        this.add(prompt);
        prompt.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.add(Box.createRigidArea(new Dimension(0,10)));

        JButton lowerBtn = new JButton("Lower");
        lowerBtn.addActionListener(e -> handleLowerResponse(guessMessage));
        this.add(lowerBtn);
        lowerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.add(Box.createRigidArea(new Dimension(0,10)));

        JButton correctBtn = new JButton("Equal");
        correctBtn.addActionListener(e -> handleCorrectResponse(cardsPanel, guessMessage, gameFinishedCallback));
        this.add(correctBtn);
        correctBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.add(Box.createRigidArea(new Dimension(0,10)));

        JButton higherBtn = new JButton("Higher");
        higherBtn.addActionListener(e -> handleHigherResponse(guessMessage));
        this.add(higherBtn);
        higherBtn.setAlignmentX(Component.CENTER_ALIGNMENT);


        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent e) {
                resetGame();
                updateGuessDisplay(guessMessage, lastGuess);
            }
        });
    }

    private void resetGame() {
        numGuesses = 0;
        upperBound = 1000;
        lowerBound = 1;
        lastGuess = calculateNextGuess();
    }

    private int calculateNextGuess() {
        return (lowerBound + upperBound + 1) / 2;
    }

    private void updateGuessDisplay(JLabel guessMessage, int guess) {
        guessMessage.setText("I guess " + guess + ".");
    }

    private void handleLowerResponse(JLabel guessMessage) {
        upperBound = Math.min(upperBound, lastGuess);
        lastGuess = calculateNextGuess();
        numGuesses += 1;
        updateGuessDisplay(guessMessage, lastGuess);
    }

    private void handleHigherResponse(JLabel guessMessage) {
        lowerBound = Math.max(lowerBound, lastGuess + 1);
        lastGuess = calculateNextGuess();
        numGuesses += 1;
        updateGuessDisplay(guessMessage, lastGuess);
    }

    private void handleCorrectResponse(JPanel cardsPanel, JLabel guessMessage, Consumer<GameResult> gameFinishedCallback) {
        guessMessage.setText("I guess ___.");

        GameResult result = new GameResult(false, lastGuess, numGuesses);
        gameFinishedCallback.accept(result);

        CardLayout cardLayout = (CardLayout) cardsPanel.getLayout();
        cardLayout.show(cardsPanel, ScreenID.GAME_OVER.name());
    }

}
