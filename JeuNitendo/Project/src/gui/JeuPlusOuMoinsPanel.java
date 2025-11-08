package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class JeuPlusOuMoinsPanel extends JPanel {
    private static final int MAX_TENTATIVES = 10;
    private static final int MIN = 1;
    private static final int MAX = 1000;
    private static final int SCORE_INITIAL = 1000;
    private static final int PENALITE_TENTATIVE = 100;
    
    private int nombreSecret;
    private int tentatives;
    private int score;
    private List<String> historique = new ArrayList<>();
    
    private JLabel titreLabel;
    private JLabel instructionLabel;
    private JLabel tentativesLabel;
    private JLabel scoreLabel;
    private JLabel resultatLabel;
    private JTextField saisieField;
    private JButton validerButton;
    private JButton nouveauJeuButton;
    private JTextArea historiqueArea;
    private Image backgroundImage;
    
    private JLabel toadLabel;
    private JLabel bulleLabel;

    public JeuPlusOuMoinsPanel() {
        try {
            backgroundImage = ImageIO.read(new File("assets/background_PlusOuMoins.png"));
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de l'image de fond");
            backgroundImage = null;
        }
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initialiserJeu();
        creerInterface();
    }

     @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Dessiner l'image de fond si elle est chargée
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
    
    private void initialiserJeu() {
        nombreSecret = new Random().nextInt(MAX - MIN + 1) + MIN;
        tentatives = 0;
        score = SCORE_INITIAL;
        historique.clear();
    }
    
        private void creerInterface() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false); // Transparent
        
        JPanel topPanel = creerTopPanel();
        JPanel centerPanel = creerCenterPanel();
        JPanel bottomPanel = creerBottomPanel();
        JPanel historiquePanel = creerHistoriquePanel();
        JPanel personnagePanel = creerPersonnagePanel();
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(personnagePanel, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);
        add(historiquePanel, BorderLayout.EAST);
    }
    
    private JPanel creerPersonnagePanel() {
            JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        panel.setOpaque(false);
        
        try {
            ImageIcon toadIcon = new ImageIcon(ImageIO.read(new File("assets/toad.png"))
                                    .getScaledInstance(120, 150, Image.SCALE_SMOOTH));
            toadLabel = new JLabel(toadIcon);
        } catch (IOException e) {
            toadLabel = new JLabel("Toad");
            toadLabel.setForeground(Color.WHITE);
            System.err.println("Image de Toad non trouvée");
        }
        
        bulleLabel = new JLabel(" ");
        bulleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 14));
        bulleLabel.setForeground(Color.BLACK);
        bulleLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 2),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        bulleLabel.setBackground(new Color(255, 255, 225));
        bulleLabel.setOpaque(true);
        bulleLabel.setVisible(false);
        
        panel.add(Box.createVerticalGlue());
        panel.add(toadLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(bulleLabel);
        panel.add(Box.createVerticalGlue());
        
        return panel;
    }
    
        private JPanel creerHistoriquePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(120, 120, 120)), 
            "Historique des propositions",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            Color.WHITE
        ));
        panel.setPreferredSize(new Dimension(250, 0));
        
        historiqueArea = new JTextArea();
        historiqueArea.setEditable(false);
        historiqueArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        historiqueArea.setForeground(Color.WHITE);
        historiqueArea.setBackground(new Color(0, 0, 0, 150));
        historiqueArea.setCaretColor(Color.WHITE);
        historiqueArea.setMargin(new Insets(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(historiqueArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
}
    
    private void ajouterHistorique(int proposition, String resultat) {
        String entree = String.format("%2d. %4d = %s\n", tentatives, proposition, resultat);
        historique.add(entree);
        historiqueArea.append(entree);
        historiqueArea.setCaretPosition(historiqueArea.getDocument().getLength());
    }
    
    private JPanel creerTopPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        
        titreLabel = new JLabel("Jeu du Plus ou Moins", JLabel.CENTER);
        titreLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titreLabel.setForeground(Color.WHITE);
        
        instructionLabel = new JLabel(String.format("Devinez le nombre entre %d et %d", MIN, MAX), JLabel.CENTER);
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        instructionLabel.setForeground(Color.WHITE);
        
        tentativesLabel = new JLabel(getTexteTentatives(), JLabel.CENTER);
        tentativesLabel.setForeground(Color.WHITE);
        
        scoreLabel = new JLabel("Score: " + score, JLabel.CENTER);
        scoreLabel.setForeground(Color.WHITE);
        
        panel.add(titreLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(instructionLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(tentativesLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(scoreLabel);
        
        return panel;
    }
    
    private JPanel creerCenterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setOpaque(false);

        JLabel propositionLabel = new JLabel("Votre proposition:");
        propositionLabel.setForeground(Color.WHITE);

        saisieField = new JTextField(10);
        saisieField.setFont(new Font("Arial", Font.PLAIN, 18));
        saisieField.setForeground(Color.WHITE);
        saisieField.setBackground(new Color(40, 40, 40));
        saisieField.setCaretColor(Color.WHITE);
        saisieField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(120, 120, 120), 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        validerButton = new JButton("Valider");
        validerButton.setBackground(new Color(100, 100, 100));
        validerButton.setOpaque(true);
        validerButton.setBorderPainted(true);
        validerButton.setForeground(Color.WHITE);
        validerButton.setFocusPainted(false);
        validerButton.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 2));
        validerButton.setFont(new Font("Arial", Font.BOLD, 14));
        validerButton.setPreferredSize(new Dimension(100, 30));

        validerButton.addActionListener(this::gererValidation);

        panel.add(propositionLabel);
        panel.add(saisieField);
        panel.add(validerButton);

        return panel;
    }
    
    private JPanel creerBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel boutonsPanel = new JPanel();
        boutonsPanel.setLayout(new BoxLayout(boutonsPanel, BoxLayout.X_AXIS));
        boutonsPanel.setOpaque(false);
        boutonsPanel.setPreferredSize(new Dimension(400, 60));

        nouveauJeuButton = new JButton("Nouveau Jeu");
        nouveauJeuButton.setBackground(new Color(80, 80, 80));
        nouveauJeuButton.setForeground(Color.WHITE);
        nouveauJeuButton.setFocusPainted(false);
        nouveauJeuButton.setBorder(BorderFactory.createLineBorder(new Color(120, 120, 120), 2));
        nouveauJeuButton.setFont(new Font("Arial", Font.BOLD, 14));
        nouveauJeuButton.setPreferredSize(new Dimension(150, 30));
        nouveauJeuButton.addActionListener(e -> recommencerJeu());

        JButton quitterButton = new JButton("Quitter");
        quitterButton.setBackground(new Color(80, 80, 80));
        quitterButton.setForeground(Color.WHITE);
        quitterButton.setFocusPainted(false);
        quitterButton.setBorder(BorderFactory.createLineBorder(new Color(120, 120, 120), 2));
        quitterButton.setFont(new Font("Arial", Font.BOLD, 14));
        quitterButton.setPreferredSize(new Dimension(150, 30));
        quitterButton.addActionListener(e -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.dispose();
            }
        });

        boutonsPanel.add(nouveauJeuButton);
        boutonsPanel.add(Box.createRigidArea(new Dimension(20, 0)));
        boutonsPanel.add(quitterButton);

        panel.add(boutonsPanel, BorderLayout.CENTER);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.setPreferredSize(new Dimension(0, 80));

        return panel;
    }

    private void gererValidation(ActionEvent e) {
        try {
            int proposition = Integer.parseInt(saisieField.getText());
            
            if (!estNombreValide(proposition)) {
                afficherErreur("Veuillez entrer un nombre entre " + MIN + " et " + MAX);
                return;
            }
            
            traiterProposition(proposition);
            
        } catch (NumberFormatException ex) {
            afficherErreur("Veuillez entrer un nombre valide");
        }
    }
    
    private boolean estNombreValide(int nombre) {
        return nombre >= MIN && nombre <= MAX;
    }
    
    private void traiterProposition(int proposition) {
        tentatives++;
        score = Math.max(0, score - PENALITE_TENTATIVE);
        
        if (proposition == nombreSecret) {
            ajouterHistorique(proposition, "TROUVE!");
            afficherVictoire();
            bulleLabel.setText("GAGNE !");
            bulleLabel.setVisible(true);
        } else if (tentatives >= MAX_TENTATIVES) {
            ajouterHistorique(proposition, "PERDU");
            afficherDefaite();
            bulleLabel.setText("Perdu... C'etait " + nombreSecret);
            bulleLabel.setVisible(true);
        } else {
            String indication = proposition < nombreSecret ? "PLUS" : "MOINS";
            ajouterHistorique(proposition, indication);
            bulleLabel.setText("C'est " + indication + " !");
            bulleLabel.setVisible(true);
        }
        
        majInterface();
    }
    
    private void afficherVictoire() {
        desactiverChamps();
    }
    
    private void afficherDefaite() {
        desactiverChamps();
    }
    
    private void afficherErreur(String message) {
        UIManager.put("OptionPane.background", Color.BLACK);
        UIManager.put("Panel.background", Color.BLACK);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
    
    private void recommencerJeu() {
        initialiserJeu();
        majInterface();
        saisieField.setText("");
        saisieField.setEnabled(true);
        validerButton.setEnabled(true);
        historiqueArea.setText("");
        bulleLabel.setText(" ");
        bulleLabel.setVisible(false);
    }
    
    private void majInterface() {
        tentativesLabel.setText(getTexteTentatives());
        scoreLabel.setText("Score: " + score);
        revalidate();
        repaint();
    }
    
    private String getTexteTentatives() {
        return String.format("Tentatives: %d/%d", tentatives, MAX_TENTATIVES);
    }
    
    private void desactiverChamps() {
        saisieField.setEnabled(false);
        validerButton.setEnabled(false);
    }
}