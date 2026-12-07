package net.essadiki.expedition.state;

import net.essadiki.expedition.model.Expedition;
import net.essadiki.expedition.model.Troncon;

public class EtatPreparation implements EtatExpedition {

    @Override
    public void ajouterTroncon(Expedition e, Troncon t) {
        e.ajouterTronconInterne(t);
    }

    @Override
    public void expedier(Expedition e) {
        if (!e.itineraireValide()) {
            throw new IllegalStateException(
                    "Itineraire invalide"
            );
        }

        e.changerEtat(new EtatEnTransit());
    }

    @Override
    public void confirmerLivraison(Expedition e) {
        throw new IllegalStateException(
                "Expedition encore en preparation"
        );
    }

    @Override
    public String toString() {
        return "Preparation";
    }
}