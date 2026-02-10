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
    
    private JLabel guessMessage;

    public ComputerGuessesPanel(JPanel cardsPanel, Consumer<GameResult> gameFinishedCallback){
        resetGameState();
        this.setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));
        
        setupGuessMessageLabel();
        addSpacing(40);
        addPromptLabel();
        addLowerButton();
        addEqualButton(cardsPanel, gameFinishedCallback);
        addHigherButton();
        setupComponentListener();
    }
    
    private void setupGuessMessageLabel() {
        guessMessage = new JLabel("I guess ___.");
        guessMessage.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.add(guessMessage);
        guessMessage.setAlignmentX(Component.CENTER_ALIGNMENT);
    }
    
    private void addPromptLabel() {
        JLabel prompt = new JLabel("Your number is...");
        addCenteredComponent(prompt);
        addSpacing(10);
    }
    
    private void addLowerButton() {
        JButton lowerBtn = new JButton("Lower");
        lowerBtn.addActionListener(e -> {
            updateBoundsForLower();
            int guess = makeGuess();
            updateGuessMessage(guess);
        });
        addCenteredComponent(lowerBtn);
        addSpacing(10);
    }
    
    private void addEqualButton(JPanel cardsPanel, Consumer<GameResult> gameFinishedCallback) {
        JButton correctBtn = new JButton("Equal");
        correctBtn.addActionListener(e -> {
            handleCorrectGuess(cardsPanel, gameFinishedCallback);
        });
        addCenteredComponent(correctBtn);
        addSpacing(10);
    }
    
    private void addHigherButton() {
        JButton higherBtn = new JButton("Higher");
        higherBtn.addActionListener(e -> {
            updateBoundsForHigher();
            int guess = makeGuess();
            updateGuessMessage(guess);
        });
        addCenteredComponent(higherBtn);
    }
    
    private void setupComponentListener() {
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent e) {
                resetGameState();
                int guess = makeGuess();
                updateGuessMessage(guess);
            }
        });
    }
    
    private void addCenteredComponent(JComponent component) {
        this.add(component);
        component.setAlignmentX(Component.CENTER_ALIGNMENT);
    }
    
    private void addSpacing(int height) {
        this.add(Box.createRigidArea(new Dimension(0, height)));
    }
    
    private int calculateNextGuess() {
        return (lowerBound + upperBound + 1) / 2;
    }
    
    private int makeGuess() {
        lastGuess = calculateNextGuess();
        numGuesses += 1;
        return lastGuess;
    }
    
    private void updateBoundsForLower() {
        upperBound = Math.min(upperBound, lastGuess);
    }
    
    private void updateBoundsForHigher() {
        lowerBound = Math.max(lowerBound, lastGuess + 1);
    }
    
    private void resetGameState() {
        numGuesses = 0;
        upperBound = 1000;
        lowerBound = 1;
    }
    
    private void updateGuessMessage(int guess) {
        guessMessage.setText("I guess " + guess + ".");
    }
    
    private void resetGuessMessage() {
        guessMessage.setText("I guess ___.");
    }
    
    private void handleCorrectGuess(JPanel cardsPanel, Consumer<GameResult> gameFinishedCallback) {
        resetGuessMessage();

        // Send the result of the finished game to the callback
        GameResult result = new GameResult(false, lastGuess, numGuesses);
        gameFinishedCallback.accept(result);

        CardLayout cardLayout = (CardLayout) cardsPanel.getLayout();
        cardLayout.show(cardsPanel, ScreenID.GAME_OVER.name());
    }

}