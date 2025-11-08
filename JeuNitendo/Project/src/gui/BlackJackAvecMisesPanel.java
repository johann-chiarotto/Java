package gui;

import models.BlackJackAvecMisesModel;
import models.BlackJackAvecMisesModel.Carte;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

public class BlackJackAvecMisesPanel {
    private BlackJackAvecMisesModel model;
    
    // Composants Swing
    private JFrame frame;
    private JPanel panelMain, panelCartesJoueur, panelCartesCroupier, panelActions, panelInfos;
    private JLabel labelSolde, labelMise, labelMessage, labelTotalJoueur, labelTotalCroupier;
    private JButton btnTirer, btnRester, btnNouvellePartie, btnQuitter;
    
    public BlackJackAvecMisesPanel(BlackJackAvecMisesModel model) {
        this.model = model;
        creerInterface();
    }
    
    public void creerInterface() {
        frame = new JFrame("Blackjack avec Mises");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(700, 800);
        frame.setLayout(null);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        // Tiers haut avec l'image BJluigi.png
        JLabel hautLabel = new JLabel(new ImageIcon("assets/BJluigi.png"));
        hautLabel.setBounds(0, 0, 700, 266);
        frame.add(hautLabel);

        // Panel principal
        panelMain = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Image tapis = new ImageIcon("assets/BJtapis.png").getImage();
                g.drawImage(tapis, 0, 0, getWidth(), getHeight(), this);
            }
        };
        panelMain.setBounds(0, 266, 700, 470);
        panelMain.setLayout(new BorderLayout());
        
        // Panel d'informations
        panelInfos = new JPanel(new GridLayout(1, 3));
        panelInfos.setOpaque(false);
        
        labelSolde = new JLabel("Solde: " + model.getSolde() + " euros", SwingConstants.CENTER);
        labelSolde.setForeground(Color.WHITE);
        labelSolde.setFont(new Font("Arial", Font.BOLD, 13));
        
        labelMise = new JLabel("Mise: " + model.getMise() + " euros", SwingConstants.CENTER);
        labelMise.setForeground(Color.WHITE);
        labelMise.setFont(new Font("Arial", Font.BOLD, 13));
        
        labelMessage = new JLabel("Bienvenue au Blackjack!", SwingConstants.CENTER);
        labelMessage.setForeground(Color.YELLOW);
        labelMessage.setFont(new Font("Arial", Font.BOLD, 14));
        
        panelInfos.add(labelSolde);
        panelInfos.add(labelMessage);
        panelInfos.add(labelMise);
        
        // Panel des cartes du croupier
        panelCartesCroupier = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        panelCartesCroupier.setOpaque(false);
        panelCartesCroupier.setBorder(BorderFactory.createEmptyBorder());
        
        labelTotalCroupier = new JLabel("Total: ?", SwingConstants.CENTER);
        labelTotalCroupier.setForeground(Color.WHITE);
        labelTotalCroupier.setFont(new Font("Arial", Font.BOLD, 11));
        panelCartesCroupier.add(labelTotalCroupier);
        
        // Panel des cartes du joueur
        panelCartesJoueur = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        panelCartesJoueur.setOpaque(false);
        panelCartesJoueur.setBorder(BorderFactory.createEmptyBorder());
        
        labelTotalJoueur = new JLabel("Total: 0", SwingConstants.CENTER);
        labelTotalJoueur.setForeground(Color.WHITE);
        labelTotalJoueur.setFont(new Font("Arial", Font.BOLD, 11));
        panelCartesJoueur.add(labelTotalJoueur);
        
        // Panel des actions
        panelActions = new JPanel(new GridLayout(1, 4, 10, 0));
        panelActions.setBounds(0, 725, 700, 50);
        panelActions.setOpaque(false);
        panelActions.setBackground(new Color(0, 100, 0));
        
        // Initialisation des boutons
        btnTirer = new JButton("Tirer");
        btnRester = new JButton("Rester");
        btnNouvellePartie = new JButton("Nouvelle partie");
        btnQuitter = new JButton("Quitter");
        
        // Personnalisation des boutons
        styleBouton(btnTirer);
        styleBouton(btnRester);
        styleBouton(btnNouvellePartie);
        styleBouton(btnQuitter);
        
        // Désactiver les boutons de jeu au début
        btnTirer.setEnabled(false);
        btnRester.setEnabled(false);
        
        panelActions.add(btnNouvellePartie);
        panelActions.add(btnTirer);
        panelActions.add(btnRester);
        panelActions.add(btnQuitter);
        
        // Ajout des composants au panel principal
        JPanel gameContent = new JPanel(new BorderLayout());
        gameContent.setOpaque(false);
        gameContent.add(panelInfos, BorderLayout.NORTH);
        
        JPanel cardsPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        cardsPanel.setOpaque(false);
        cardsPanel.add(panelCartesCroupier);
        cardsPanel.add(panelCartesJoueur);
        
        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        gameContent.add(scrollPane, BorderLayout.CENTER);
        panelMain.add(gameContent, BorderLayout.CENTER);
        
        // Ajout des composants à la frame
        frame.add(panelMain);
        frame.add(panelActions);
    }
    
    private void styleBouton(JButton bouton) {
        bouton.setBackground(new Color(220, 220, 220));
        bouton.setFont(new Font("Arial", Font.BOLD, 14));
        bouton.setFocusPainted(false);
        bouton.setBorder(BorderFactory.createRaisedBevelBorder());
        bouton.setPreferredSize(new Dimension(120, 20));
    }
    
    public int demanderMise() {
        String miseStr = JOptionPane.showInputDialog(frame, 
            "Entrez votre mise (Solde: " + model.getSolde() + " euros)", 
            "Mise", JOptionPane.QUESTION_MESSAGE);
        
        try {
            int mise = Integer.parseInt(miseStr);
            if (mise <= 0) {
                JOptionPane.showMessageDialog(frame, "La mise doit être positive.", "Erreur", JOptionPane.ERROR_MESSAGE);
                return -1;
            } else if (mise > model.getSolde()) {
                JOptionPane.showMessageDialog(frame, "Vous ne pouvez pas miser plus que votre solde.", "Erreur", JOptionPane.ERROR_MESSAGE);
                return -1;
            }
            return mise;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Veuillez entrer un nombre valide.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return -1;
        }
    }
    
    public void initialiserNouvellePartie() {
        panelCartesJoueur.removeAll();
        panelCartesCroupier.removeAll();
        
        panelCartesJoueur.add(labelTotalJoueur);
        panelCartesCroupier.add(labelTotalCroupier);
        
        btnTirer.setEnabled(true);
        btnRester.setEnabled(true);
        btnNouvellePartie.setEnabled(false);
    }
    
    public void mettreAJourInterface(boolean montrerMainCroupier) {
        labelSolde.setText("Solde: " + model.getSolde() + " euros");
        labelMise.setText("Mise: " + model.getMise() + " euros");
        labelTotalJoueur.setText("Total: " + model.getTotalJoueur());
        
        if (montrerMainCroupier) {
            labelTotalCroupier.setText("Total: " + model.getTotalCroupier());
        } else {
            labelTotalCroupier.setText("Total: ?");
        }
        
        // Mettre à jour l'affichage des cartes du joueur
        panelCartesJoueur.removeAll();
        for (Carte carte : model.getMainJoueur()) {
            JLabel labelCarte = creerLabelCarteImage(carte);
            panelCartesJoueur.add(labelCarte);
        }
        panelCartesJoueur.add(labelTotalJoueur);
        
        // Mettre à jour l'affichage des cartes du croupier
        panelCartesCroupier.removeAll();
        for (int i = 0; i < model.getMainCroupier().size(); i++) {
            if (montrerMainCroupier || i == 0) {
                JLabel labelCarte = creerLabelCarteImage(model.getMainCroupier().get(i));
                panelCartesCroupier.add(labelCarte);
            } else {
                JLabel labelCarteCachee = creerLabelCarteCachee();
                panelCartesCroupier.add(labelCarteCachee);
            }
        }
        panelCartesCroupier.add(labelTotalCroupier);
        
        panelCartesJoueur.revalidate();
        panelCartesJoueur.repaint();
        panelCartesCroupier.revalidate();
        panelCartesCroupier.repaint();
    }
    
    private JLabel creerLabelCarteImage(Carte carte) {
        String nomFichier = carte.getRang().toLowerCase() + "-" + carte.getCouleur() + ".png";
        String cheminImage = "assets/Cartes/" + nomFichier;
        
        if (!new File(cheminImage).exists()) {
            System.err.println("Fichier image non trouvé: " + cheminImage);
            return creerLabelCarteTexte(carte);
        }
        
        ImageIcon icon = new ImageIcon(cheminImage);
        Image image = icon.getImage();
        Image newimg = image.getScaledInstance(96, 144, Image.SCALE_SMOOTH);
        icon = new ImageIcon(newimg);
        
        JLabel label = new JLabel(icon);
        label.setPreferredSize(new Dimension(96, 144));
        return label;
    }

    private JLabel creerLabelCarteTexte(Carte carte) {
        JLabel label = new JLabel(carte.toString(), SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(64, 96));
        label.setOpaque(true);
        label.setBackground(Color.WHITE);
        label.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        label.setFont(new Font("Arial", Font.BOLD, 20));
        
        if (carte.getCouleur().equals("coeur") || carte.getCouleur().equals("carreau")) {
            label.setForeground(Color.RED);
        } else {
            label.setForeground(Color.BLACK);
        }
        
        return label;
    }
    
    private JLabel creerLabelCarteCachee() {
        String cheminDos = "assets/Cartes/dos-carte.png";
        
        if (!new File(cheminDos).exists()) {
            System.err.println("Fichier dos de carte non trouvé: " + cheminDos);
            JLabel label = new JLabel("", SwingConstants.CENTER);
            label.setPreferredSize(new Dimension(120, 180));
            label.setOpaque(true);
            label.setBackground(new Color(0, 0, 139));
            label.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
            return label;
        }
        
        ImageIcon icon = new ImageIcon(cheminDos);
        Image image = icon.getImage();
        Image newimg = image.getScaledInstance(96, 144, Image.SCALE_SMOOTH);
        icon = new ImageIcon(newimg);
        
        JLabel label = new JLabel(icon);
        label.setPreferredSize(new Dimension(96, 144));
        return label;
    }
    
    public void finDePartie() {
        btnTirer.setEnabled(false);
        btnRester.setEnabled(false);
        btnNouvellePartie.setEnabled(true);
        
        if (model.getSolde() <= 0) {
            setMessage("Vous n'avez plus d'argent!");
            btnNouvellePartie.setEnabled(false);
        }
        
        // Forcer la mise à jour de l'interface
        mettreAJourInterface(true);
    }
    
    // Getters
    public JFrame getFrame() { return frame; }
    public JButton getBtnTirer() { return btnTirer; }
    public JButton getBtnRester() { return btnRester; }
    public JButton getBtnNouvellePartie() { return btnNouvellePartie; }
    public JButton getBtnQuitter() { return btnQuitter; }
    
    public void setMessage(String message) {
        labelMessage.setText(message);
    }
    
    public void show() {
        frame.setVisible(true);
    }
}