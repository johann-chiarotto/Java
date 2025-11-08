package gui;

import models.BlackJackAvecMisesModel;
import javax.swing.*;

public class BlackJackAvecMises {
    private BlackJackAvecMisesModel model;
    private BlackJackAvecMisesPanel view;

    public BlackJackAvecMises() {
        model = new BlackJackAvecMisesModel();
        view = new BlackJackAvecMisesPanel(model);
        
        // Configurer les écouteurs d'événements
        setupActionListeners();
        
        // Afficher la fenêtre
        view.show();
    }

    private void setupActionListeners() {
        view.getBtnTirer().addActionListener(e -> actionTirer());
        view.getBtnRester().addActionListener(e -> actionRester());
        view.getBtnNouvellePartie().addActionListener(e -> preparerNouvellePartie());
        view.getBtnQuitter().addActionListener(e -> view.getFrame().dispose());
    }

    private void actionTirer() {
        model.tirerCarteJoueur();
        view.mettreAJourInterface(false);
        
        if (model.getTotalJoueur() > 21) {
            view.setMessage("Vous perdez votre mise.");
            model.perdreMise();
            view.finDePartie();
        }
    }

    private void actionRester() {
        view.getBtnTirer().setEnabled(false);
        view.getBtnRester().setEnabled(false);
        view.setMessage("Tour du croupier...");
        model.tourCroupier(view);
    }

    private void preparerNouvellePartie() {
        if (model.getSolde() <= 0) {
            JOptionPane.showMessageDialog(view.getFrame(), "Vous n'avez plus d'argent!", "Fin de jeu", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int mise = view.demanderMise();
        if (mise <= 0) return;
        
        model.preparerNouvellePartie(mise);
        view.initialiserNouvellePartie();
        view.mettreAJourInterface(false);
        view.setMessage("A vous de jouer!");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new BlackJackAvecMises();
        });
    }
}