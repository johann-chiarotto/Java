package gui;

import javax.swing.*;

public class JeuPlusOuMoins extends JFrame {
    public JeuPlusOuMoins() {
        setTitle("Jeu du Plus ou Moins");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        setResizable(false);
        
        JeuPlusOuMoinsPanel gamePanel = new JeuPlusOuMoinsPanel();
        add(gamePanel);
        
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new JeuPlusOuMoins();
        });
    }
}