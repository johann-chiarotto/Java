package controllers;

import models.JeuPlusOuMoinsModel;

public class JeuPlusOuMoinsController {
    private final JeuPlusOuMoinsModel model;

    public JeuPlusOuMoinsController(JeuPlusOuMoinsModel model) {
        this.model = model;
    }

    public String verifierProposition(int proposition) {
        if (!model.estNombreValide(proposition)) {
            return "INVALIDE";
        }

        model.incrementerTentative();

        if (proposition == model.getNombreSecret()) {
            return "GAGNE";
        } else if (model.getTentatives() >= model.getMaxTentatives()) {
            return "PERDU";
        }
        return proposition < model.getNombreSecret() ? "PLUS" : "MOINS";
    }

    public void recommencerPartie() {
        model.initialiserNouvellePartie();
    }
}