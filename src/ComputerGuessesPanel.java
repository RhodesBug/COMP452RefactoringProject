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

    private ComputerGameState gameState;
    private GuessMessageDisplay messageDisplay;

    public ComputerGuessesPanel(JPanel cardsPanel, Consumer<GameResult> gameFinishedCallback){
        gameState = new ComputerGameState();
        messageDisplay = new GuessMessageDisplay();
        this.setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));
        
        messageDisplay.addToPanel(this);
        addSpacing(40);
        addPromptLabel();
        addLowerButton();
        addEqualButton(cardsPanel, gameFinishedCallback);
        addHigherButton();
        setupComponentListener();
    }
    
    private void addPromptLabel() {
        JLabel prompt = new JLabel("Your number is...");
        addCenteredComponent(prompt);
        addSpacing(10);
    }
    
    private void addLowerButton() {
        JButton lowerBtn = new JButton("Lower");
        lowerBtn.addActionListener(e -> {
            gameState.updateBoundsForLower();
            int guess = gameState.makeGuess();
            messageDisplay.updateGuess(guess);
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
            gameState.updateBoundsForHigher();
            int guess = gameState.makeGuess();
            messageDisplay.updateGuess(guess);
        });
        addCenteredComponent(higherBtn);
    }
    
    private void setupComponentListener() {
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent e) {
                gameState.reset();
                int guess = gameState.makeGuess();
                messageDisplay.updateGuess(guess);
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
    
    private void handleCorrectGuess(JPanel cardsPanel, Consumer<GameResult> gameFinishedCallback) {
        messageDisplay.reset();

        // Send the result of the finished game to the callback
        GameResult result = new GameResult(false, gameState.getLastGuess(), gameState.getNumGuesses());
        gameFinishedCallback.accept(result);

        CardLayout cardLayout = (CardLayout) cardsPanel.getLayout();
        cardLayout.show(cardsPanel, ScreenID.GAME_OVER.name());
    }
    
    private class GuessMessageDisplay {
        private JLabel guessLabel;
        
        private GuessMessageDisplay() {
            guessLabel = new JLabel("I guess ___.");
        }
        
        private void addToPanel(JPanel panel) {
            guessLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(guessLabel);
            guessLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        
        private void updateGuess(int guess) {
            guessLabel.setText("I guess " + guess + ".");
        }
        
        private void reset() {
            guessLabel.setText("I guess ___.");
        }
    }
    
    private class ComputerGameState {
        private int numGuesses;
        private int lastGuess;
        private int upperBound; // correct number is <= upperBound
        private int lowerBound; // correct number is >= lowerBound
        
        private ComputerGameState() {
            reset();
        }
        
        private void reset() {
            numGuesses = 0;
            upperBound = 1000;
            lowerBound = 1;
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
        
        private int getLastGuess() {
            return lastGuess;
        }
        
        private int getNumGuesses() {
            return numGuesses;
        }
    }

}