import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

/**
 * Displays statistics about how many guesses the person took during past games
 * Loads data from the file and displays in a JPanel
 *
 * TODO: refactor this class
 */
public class StatsPanel extends JPanel {

    // Stats will display the number of games in each "bin"
    // A bin goes from BIN_EDGES[i] through BIN_EDGES[i+1]-1, inclusive
    private static final int [] BIN_EDGES = {1, 2, 4, 6, 8, 10, 12, 14};
    
    private StatsDisplay statsDisplay;

    public StatsPanel(JPanel cardsPanel) {
        statsDisplay = new StatsDisplay();
        this.setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));

        addTitleLabels();
        addSpacing(40);
        statsDisplay.addToPanel(this);
        statsDisplay.updateDisplay();
        this.add(Box.createVerticalGlue());
        addBackButton(cardsPanel);
        addSpacing(20);
        setupComponentListener();
    }
    
    private void addTitleLabels() {
        JLabel title = new JLabel("Your Stats");
        addCenteredComponent(title);
        
        JLabel subtitle = new JLabel("(Past 30 Days)");
        addCenteredComponent(subtitle);
    }
    
    private void addBackButton(JPanel cardsPanel) {
        JButton quit = new JButton("Back to Home");
        quit.addActionListener(e -> {
            // See itemStateChanged in https://docs.oracle.com/javase/tutorial/uiswing/examples/layout/CardLayoutDemoProject/src/layout/CardLayoutDemo.java
            CardLayout cardLayout = (CardLayout) cardsPanel.getLayout();
            cardLayout.show(cardsPanel, ScreenID.HOME.name());
        });
        addCenteredComponent(quit);
    }
    
    private void setupComponentListener() {
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent e) {
                statsDisplay.updateDisplay();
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

    
    private static String formatBinName(int binIndex) {
        if(binIndex == BIN_EDGES.length-1){
            // last bin
            return BIN_EDGES[binIndex] + " or more";
        }
        else{
            int upperBound = BIN_EDGES[binIndex+1] - 1;
            if(upperBound > BIN_EDGES[binIndex]){
                return BIN_EDGES[binIndex] + "-" + upperBound;
            }
            else{
                return Integer.toString(BIN_EDGES[binIndex]);
            }
        }
    }
    
    private static int calculateGamesInBin(GameStats stats, int binIndex) {
        final int lowerBound = BIN_EDGES[binIndex];
        int numGames = 0;

        if(binIndex == BIN_EDGES.length-1){
            // last bin
            // Sum all the results from lowerBound on up
            for(int numGuesses=lowerBound; numGuesses<stats.maxNumGuesses(); numGuesses++){
                numGames += stats.numGames(numGuesses);
            }
        }
        else{
            int upperBound = BIN_EDGES[binIndex+1];
            for(int numGuesses=lowerBound; numGuesses <= upperBound; numGuesses++) {
                numGames += stats.numGames(numGuesses);
            }
        }
        
        return numGames;
    }
    
    private static GameStats loadGameStats() {
        return new StatsFile();
    }
    
    private class StatsDisplay {
        private final JPanel resultsPanel;
        private ArrayList<JLabel> resultsLabels;
        
        private StatsDisplay() {
            resultsPanel = new JPanel();
            resultsLabels = new ArrayList<>();
            setupResultsGrid();
        }
        
        private void setupResultsGrid() {
            resultsPanel.setLayout(new GridLayout(0, 2));
            resultsPanel.add(new JLabel("Guesses"));
            resultsPanel.add(new JLabel("Games"));
            
            for(int binIndex=0; binIndex<BIN_EDGES.length; binIndex++){
                String binName = formatBinName(binIndex);
                resultsPanel.add(new JLabel(binName));
                
                JLabel result = new JLabel("--");
                resultsLabels.add(result);
                resultsPanel.add(result);
            }
            
            resultsPanel.setMinimumSize(new Dimension(120, 120));
        }
        
        private void addToPanel(JPanel panel) {
            panel.add(resultsPanel);
            resultsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        
        private void clearResults(){
            for(JLabel lbl : resultsLabels){
                lbl.setText("--");
            }
        }
        
        private void updateDisplay(){
            clearResults();
            GameStats stats = loadGameStats();
            
            for(int binIndex=0; binIndex<BIN_EDGES.length; binIndex++){
                int numGames = calculateGamesInBin(stats, binIndex);
                JLabel resultLabel = resultsLabels.get(binIndex);
                resultLabel.setText(Integer.toString(numGames));
            }
        }
    }
}
