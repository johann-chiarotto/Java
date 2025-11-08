package models;

import java.util.Random;

public class JeuPlusOuMoinsModel {
    private int nombreSecret;
    private int tentatives;
    private int score;
    private final int MAX_TENTATIVES = 10;
    private final int MIN = 1;
    private final int MAX = 1000;

    public JeuPlusOuMoinsModel() {
        initialiserNouvellePartie();
    }

    public void initialiserNouvellePartie() {
        Random random = new Random();
        this.nombreSecret = random.nextInt(MAX - MIN + 1) + MIN;
        this.tentatives = 0;
        this.score = 1000;
    }

    public int getNombreSecret() { return nombreSecret; }
    public int getTentatives() { return tentatives; }
    public int getScore() { return score; }
    public int getMaxTentatives() { return MAX_TENTATIVES; }
    public int getMin() { return MIN; }
    public int getMax() { return MAX; }

    public void incrementerTentative() { 
        tentatives++; 
        score = Math.max(0, score - 100);
    }

    public boolean estNombreValide(int nombre) {
        return nombre >= MIN && nombre <= MAX;
    }
}