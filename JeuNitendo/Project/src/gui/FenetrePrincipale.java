package gui;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import javax.imageio.ImageIO;
import java.io.IOException;

public class FenetrePrincipale extends JFrame {
    
    private class JeuEntry {
        String nom;
        String classeJeu;
        
        public JeuEntry(String nom, String classeJeu) {
            this.nom = nom;
            this.classeJeu = classeJeu;
        }
    }
    
    private final JeuEntry[] jeux = {
        new JeuEntry("Plus ou Moins", "JeuPlusOuMoins"),
        new JeuEntry("Motus", "JeuMotus"),
        new JeuEntry("BlackJack", "JeuBlackJack"),
        new JeuEntry("Snake", "JeuSnake"),
    };

    private Image backgroundImage;

    public static void restartMenu() {
        SwingUtilities.invokeLater(() -> {
            FenetrePrincipale menu = new FenetrePrincipale();
            menu.setVisible(true);
        });
    }

    public FenetrePrincipale() {
        setTitle("Menu Principal");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        try {
            backgroundImage = ImageIO.read(new File("./assets/fond_ecran_principale.png"));
        } catch (IOException e) {
            e.printStackTrace();
            backgroundImage = null;
        }

        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(Color.BLACK);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        JLabel titreLabel = new JLabel("BigFootCode", SwingConstants.CENTER);
        titreLabel.setFont(new Font("Arial", Font.BOLD, 36));
        titreLabel.setForeground(Color.WHITE);
        titreLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 40, 0));
        panel.add(titreLabel, BorderLayout.NORTH);

        JPanel entriesPanel = new JPanel();
        entriesPanel.setLayout(new BoxLayout(entriesPanel, BoxLayout.Y_AXIS));
        entriesPanel.setOpaque(false);
        entriesPanel.setBorder(BorderFactory.createEmptyBorder(0, 50, 0, 0));

        for (JeuEntry jeu : jeux) {
            entriesPanel.add(createJeuEntry(jeu));
            entriesPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        }

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(entriesPanel);

        panel.add(centerPanel, BorderLayout.CENTER);
        add(panel);

        setVisible(true);
    }

    private JPanel createJeuEntry(JeuEntry jeu) {
        JPanel entryPanel = new JPanel();
        entryPanel.setLayout(new BoxLayout(entryPanel, BoxLayout.X_AXIS));
        entryPanel.setOpaque(false);
        entryPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nomLabel = new JLabel(jeu.nom);
        nomLabel.setFont(new Font("Arial", Font.BOLD, 18));
        nomLabel.setForeground(Color.WHITE);
        nomLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        entryPanel.add(nomLabel);

        JButton bouton = new JButton("Jouer");
        bouton.setPreferredSize(new Dimension(120, 40));
        bouton.setMaximumSize(new Dimension(120, 40));
        bouton.setFont(new Font("Arial", Font.BOLD, 14));
        bouton.setBackground(new Color(80, 80, 80, 200));
        bouton.setForeground(Color.WHITE);
        bouton.setFocusPainted(false);
        bouton.setBorder(BorderFactory.createLineBorder(new Color(120, 120, 120, 200), 2));
        
        bouton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                bouton.setBackground(new Color(100, 100, 100, 200));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                bouton.setBackground(new Color(80, 80, 80, 200));
            }
        });

        bouton.addActionListener(e -> ouvrirJeu(jeu.classeJeu));
        entryPanel.add(bouton);

        return entryPanel;
    }

    private void ouvrirJeu(String jeu) {
        // On ne ferme plus le menu principal
        switch(jeu) {
            case "JeuPlusOuMoins":
                new JeuPlusOuMoins().setVisible(true);
                break;
            case "JeuMotus":
                new JeuMotus(this).setVisible(true);
                break;
            case "JeuBlackJack":
                new BlackJackAvecMises();
                break;
            case "JeuSnake":
                new JeuSnake().setVisible(true);
                break;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FenetrePrincipale::new);
    }
}