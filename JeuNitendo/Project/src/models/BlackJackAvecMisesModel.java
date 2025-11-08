package models;

import gui.BlackJackAvecMisesPanel;
import javax.swing.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BlackJackAvecMisesModel {
    private static final String[] RANGS = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "valet", "dame", "roi", "as"};
    private static final String[] COULEURS = {"coeur", "carreau", "trefle", "pique"};
    private static final int[] VALEURS = {2, 3, 4, 5, 6, 7, 8, 9, 10, 10, 10, 10, 11};
    
    private List<Carte> jeu;
    private List<Carte> mainJoueur;
    private List<Carte> mainCroupier;
    private boolean partieTerminee;
    private int solde;
    private int mise;
    
    public BlackJackAvecMisesModel() {
        jeu = new ArrayList<>();
        mainJoueur = new ArrayList<>();
        mainCroupier = new ArrayList<>();
        partieTerminee = false;
        solde = 1000;
        mise = 0;
        
        initialiserJeu();
        Collections.shuffle(jeu);
    }
    
    public void initialiserJeu() {
        jeu.clear();
        for (String couleur : COULEURS) {
            for (int i = 0; i < RANGS.length; i++) {
                jeu.add(new Carte(RANGS[i], couleur, VALEURS[i]));
            }
        }
    }
    
    public void preparerNouvellePartie(int mise) {
        this.mise = mise;
        mainJoueur.clear();
        mainCroupier.clear();
        partieTerminee = false;
        
        if (jeu.size() < 15) {
            initialiserJeu();
            Collections.shuffle(jeu);
        }
        
        // Distribuer les cartes initiales
        mainJoueur.add(jeu.remove(0));
        mainJoueur.add(jeu.remove(0));
        mainCroupier.add(jeu.remove(0));
        mainCroupier.add(jeu.remove(0));
    }
    
    public void tirerCarteJoueur() {
        mainJoueur.add(jeu.remove(0));
    }
    
    public void tourCroupier(BlackJackAvecMisesPanel view) {
        // Montrer la main complète du croupier
        view.mettreAJourInterface(true);
        
        // Utiliser un Timer pour simuler le tour du croupier avec des délais
        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (calculerTotal(mainCroupier) < 17) {
                    // Le croupier tire une carte
                    mainCroupier.add(jeu.remove(0));
                    view.mettreAJourInterface(true);
                    
                    // Vérifier si le croupier a dépassé 21
                    if (calculerTotal(mainCroupier) > 21) {
                        solde += mise;
                        partieTerminee = true;
                        ((Timer)e.getSource()).stop();
                        view.finDePartie();
                    }
                } else {
                    ((Timer)e.getSource()).stop();
                    determinerGagnant();
                    view.finDePartie();
                }
            }
        });
        timer.setInitialDelay(0);
        timer.start();
    }
    
    private void determinerGagnant() {
        int totalJoueur = calculerTotal(mainJoueur);
        int totalCroupier = calculerTotal(mainCroupier);
        
        if (totalJoueur == 21 && mainJoueur.size() == 2 && mise >= 1000) {
            solde += mise;
        } else if (totalJoueur > totalCroupier) {
            solde += mise;
        } else if (totalJoueur < totalCroupier) {
            solde -= mise;
        }
        
        partieTerminee = true;
    }
    
    public int calculerTotal(List<Carte> main) {
        int total = 0;
        int nombreAs = 0;
        
        for (Carte carte : main) {
            total += carte.getValeur();
            if (carte.getRang().equalsIgnoreCase("as")) {
                nombreAs++;
            }
        }
        
        while (total > 21 && nombreAs > 0) {
            total -= 10;
            nombreAs--;
        }
        
        return total;
    }
    
    public void perdreMise() {
        solde -= mise;
        partieTerminee = true;
    }
    
    // Getters
    public List<Carte> getMainJoueur() { return mainJoueur; }
    public List<Carte> getMainCroupier() { return mainCroupier; }
    public int getSolde() { return solde; }
    public int getMise() { return mise; }
    public int getTotalJoueur() { return calculerTotal(mainJoueur); }
    public int getTotalCroupier() { return calculerTotal(mainCroupier); }
    public boolean isPartieTerminee() { return partieTerminee; }
    
    public static class Carte {
        private String rang;
        private String couleur;
        private int valeur;
        
        public Carte(String rang, String couleur, int valeur) {
            this.rang = rang;
            this.couleur = couleur;
            this.valeur = valeur;
        }
        
        public String getRang() { return rang; }
        public String getCouleur() { return couleur; }
        public int getValeur() { return valeur; }
        
        @Override
        public String toString() {
            return "<html>" + rang + "<br>" + couleur + "</html>";
        }
    }
}